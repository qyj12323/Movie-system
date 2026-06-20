package com.movie.service;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.movie.dto.LocateRegionResponse;
import com.movie.dto.RegionCentroid;
import com.movie.util.ChinaGeoTransform;
import com.movie.util.GeoUtils;
import com.movie.util.RegionLocateMatcher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class RegionLocateService {

    private final ObjectMapper objectMapper;
    private final CinemaService cinemaService;

    @Value("${geo.tencent-map-key:}")
    private String tencentMapKey;

    @Value("${geo.reverse-enabled:true}")
    private boolean reverseEnabled;
    private static final long LOCATE_CACHE_TTL_MS = 10 * 60 * 1000L;
    private static final double FAST_PICK_MARGIN_KM = 35.0;
    private static final int GEO_CONNECT_TIMEOUT_MS = 1200;
    private static final int GEO_READ_TIMEOUT_MS = 1800;
    private static final long GEO_PARALLEL_BUDGET_MS = 2200L;
    private static final ExecutorService GEO_EXECUTOR = Executors.newFixedThreadPool(3, new ThreadFactory() {
        private int idx = 1;
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "geo-locate-" + (idx++));
            t.setDaemon(true);
            return t;
        }
    });
    private final Map<String, CacheEntry> locateCache = new ConcurrentHashMap<>();
    private volatile RestTemplate geoRestTemplate;

    public LocateRegionResponse locate(double lat, double lng) {
        List<String> regions = cinemaService.listRegions();
        if (regions.isEmpty()) {
            return new LocateRegionResponse(null, "none");
        }

        /** 腾讯逆地理与库内影院坐标按 GCJ‑02；浏览器上报为 WGS84 */
        double[] map = ChinaGeoTransform.wgs84ToGcj02(lat, lng);
        double mapLat = map[0];
        double mapLng = map[1];

        String cacheKey = cacheKeyOf(mapLat, mapLng);
        LocateRegionResponse cached = getCached(cacheKey);
        if (cached != null) {
            return cached;
        }

        NearestPair nearest = nearestCentroidPair(mapLat, mapLng, regions);
        if (nearest.bestRegion != null && (nearest.secondKm == Double.MAX_VALUE || nearest.secondKm - nearest.bestKm > FAST_PICK_MARGIN_KM)) {
            LocateRegionResponse fast = new LocateRegionResponse(nearest.bestRegion, "centroid_fast");
            putCache(cacheKey, fast);
            return fast;
        }

        if (!reverseEnabled) {
            LocateRegionResponse out = centroidOnly(mapLat, mapLng, regions);
            putCache(cacheKey, out);
            return out;
        }

        HintBundle hb = collectHints(lat, lng, mapLat, mapLng);
        String byName = RegionLocateMatcher.match(regions, hb.hints());
        if (StrUtil.isNotBlank(byName)) {
            LocateRegionResponse out = new LocateRegionResponse(byName, hb.method());
            putCache(cacheKey, out);
            return out;
        }

        LocateRegionResponse out = centroidOnly(mapLat, mapLng, regions);
        putCache(cacheKey, out);
        return out;
    }

    private record HintBundle(List<String> hints, String method) {}
    private record CacheEntry(LocateRegionResponse value, long expireAtMs) {}
    private record NearestPair(String bestRegion, double bestKm, double secondKm) {}

    /** @param wgsLat wgsLng 供 OSM/BigDataCloud；@param mapLat mapLng GCJ 供腾讯 */
    private HintBundle collectHints(double wgsLat, double wgsLng, double mapLat, double mapLng) {
        List<CompletableFuture<HintBundle>> tasks = new ArrayList<>();
        if (StrUtil.isNotBlank(tencentMapKey)) {
            tasks.add(CompletableFuture.supplyAsync(() -> new HintBundle(fetchTencentHints(mapLat, mapLng), "reverse_tencent"), GEO_EXECUTOR));
        }
        tasks.add(CompletableFuture.supplyAsync(() -> new HintBundle(fetchNominatimHints(wgsLat, wgsLng), "reverse_osm"), GEO_EXECUTOR));
        tasks.add(CompletableFuture.supplyAsync(() -> new HintBundle(fetchBigDataCloudHints(wgsLat, wgsLng), "reverse_bigdata"), GEO_EXECUTOR));

        CompletableFuture<Void> all = CompletableFuture.allOf(tasks.toArray(new CompletableFuture[0]));
        try {
            all.get(GEO_PARALLEL_BUDGET_MS, TimeUnit.MILLISECONDS);
        } catch (Exception ignored) {
            // 到预算时间就停止等待
        }

        HintBundle tencent = null;
        HintBundle osm = null;
        HintBundle bigdata = null;

        for (CompletableFuture<HintBundle> task : tasks) {
            try {
                if (!task.isDone()) continue;
                HintBundle hb = task.getNow(null);
                if (hb == null || hb.hints() == null || hb.hints().isEmpty()) continue;
                if ("reverse_tencent".equals(hb.method())) tencent = hb;
                else if ("reverse_osm".equals(hb.method())) osm = hb;
                else if ("reverse_bigdata".equals(hb.method())) bigdata = hb;
            } catch (Exception ignored) {
                // 单个数据源超时/失败，不影响其他源
            }
        }
        tasks.forEach(f -> f.cancel(true));

        if (tencent != null) return tencent;
        if (osm != null) return osm;
        if (bigdata != null) return bigdata;
        return new HintBundle(List.of(), "");
    }

    private LocateRegionResponse centroidOnly(double lat, double lng, List<String> regions) {
        String c = nearestCentroidPair(lat, lng, regions).bestRegion;
        return new LocateRegionResponse(c, c != null ? "centroid" : "none");
    }

    private NearestPair nearestCentroidPair(double lat, double lng, List<String> regions) {
        Set<String> allowed = new HashSet<>(regions);
        String best = null;
        double bestKm = Double.MAX_VALUE;
        double secondKm = Double.MAX_VALUE;
        for (RegionCentroid c : cinemaService.listRegionCentroids()) {
            if (!allowed.contains(c.getRegion()) || c.getLat() == null || c.getLng() == null) {
                continue;
            }
            double d = GeoUtils.haversineKm(lat, lng, c.getLat(), c.getLng());
            if (d < bestKm) {
                secondKm = bestKm;
                bestKm = d;
                best = c.getRegion();
            } else if (d < secondKm) {
                secondKm = d;
            }
        }
        return new NearestPair(best, bestKm, secondKm);
    }

    private String cacheKeyOf(double lat, double lng) {
        // 按约 2km 网格缓存，同一区域重复定位直接命中
        long latCell = Math.round(lat * 50);
        long lngCell = Math.round(lng * 50);
        return latCell + ":" + lngCell;
    }

    private LocateRegionResponse getCached(String key) {
        CacheEntry entry = locateCache.get(key);
        if (entry == null) return null;
        if (System.currentTimeMillis() > entry.expireAtMs) {
            locateCache.remove(key);
            return null;
        }
        return entry.value;
    }

    private void putCache(String key, LocateRegionResponse value) {
        if (value == null || StrUtil.isBlank(value.getRegion())) return;
        locateCache.put(key, new CacheEntry(value, System.currentTimeMillis() + LOCATE_CACHE_TTL_MS));
        if (locateCache.size() > 4096) {
            locateCache.clear();
        }
    }

    private List<String> fetchTencentHints(double lat, double lng) {
        try {
            String url = UriComponentsBuilder.fromUriString("https://apis.map.qq.com/ws/geocoder/v1/")
                    .queryParam("location", String.format(Locale.US, "%.7f,%.7f", lat, lng))
                    .queryParam("key", tencentMapKey)
                    .toUriString();
            String raw = geoTemplate().getForObject(URI.create(url), String.class);
            if (raw == null) {
                return List.of();
            }
            JsonNode root = objectMapper.readTree(raw);
            if (root.path("status").asInt(-1) != 0) {
                return List.of();
            }
            JsonNode ac = root.path("result").path("address_component");
            List<String> out = new ArrayList<>();
            addText(out, ac, "nation");
            addText(out, ac, "province");
            addText(out, ac, "city");
            addText(out, ac, "district");
            addText(out, ac, "street");
            JsonNode ad = root.path("result").path("ad_info");
            addText(out, ad, "province");
            addText(out, ad, "city");
            addText(out, ad, "district");
            return out;
        } catch (Exception e) {
            log.warn("Tencent reverse geocode failed: {}", e.getMessage());
            return List.of();
        }
    }

    private List<String> fetchNominatimHints(double lat, double lng) {
        try {
            String url = String.format(Locale.US,
                    "https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat=%.7f&lon=%.7f&accept-language=zh-CN",
                    lat, lng);
            HttpHeaders headers = new HttpHeaders();
            headers.set(HttpHeaders.USER_AGENT, "MovieSystem/1.0 (internal; contact admin)");
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            ResponseEntity<String> resp = geoTemplate().exchange(URI.create(url), HttpMethod.GET, entity, String.class);
            String raw = resp.getBody();
            if (raw == null) {
                return List.of();
            }
            JsonNode root = objectMapper.readTree(raw);
            JsonNode address = root.path("address");
            List<String> out = new ArrayList<>();
            address.fields().forEachRemaining(e -> {
                JsonNode v = e.getValue();
                if (v != null && v.isTextual()) {
                    out.add(v.asText());
                }
            });
            String dn = root.path("display_name").asText("");
            if (StrUtil.isNotBlank(dn)) {
                for (String part : dn.split(",")) {
                    String t = part.trim();
                    if (StrUtil.isNotBlank(t)) {
                        out.add(t);
                    }
                }
            }
            return out;
        } catch (Exception e) {
            log.warn("Nominatim reverse geocode failed: {}", e.getMessage());
            return List.of();
        }
    }

    private List<String> fetchBigDataCloudHints(double lat, double lng) {
        try {
            String url = String.format(Locale.US,
                    "https://api.bigdatacloud.net/data/reverse-geocode-client?latitude=%.7f&longitude=%.7f&localityLanguage=zh",
                    lat, lng);
            String raw = geoTemplate().getForObject(URI.create(url), String.class);
            if (raw == null) {
                return List.of();
            }
            JsonNode root = objectMapper.readTree(raw);
            List<String> out = new ArrayList<>();
            addText(out, root, "locality");
            addText(out, root, "city");
            addText(out, root, "principalSubdivision");
            addText(out, root, "countryName");
            return out;
        } catch (Exception e) {
            log.warn("BigDataCloud reverse geocode failed: {}", e.getMessage());
            return List.of();
        }
    }

    private static void addText(List<String> out, JsonNode node, String field) {
        if (node == null || node.isMissingNode()) {
            return;
        }
        JsonNode v = node.get(field);
        if (v != null && v.isTextual()) {
            String t = v.asText().trim();
            if (StrUtil.isNotBlank(t)) {
                out.add(t);
            }
        }
    }

    private RestTemplate geoTemplate() {
        RestTemplate cached = geoRestTemplate;
        if (cached != null) {
            return cached;
        }
        synchronized (this) {
            if (geoRestTemplate == null) {
                SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
                factory.setConnectTimeout(GEO_CONNECT_TIMEOUT_MS);
                factory.setReadTimeout(GEO_READ_TIMEOUT_MS);
                geoRestTemplate = new RestTemplate(factory);
            }
            return geoRestTemplate;
        }
    }
}
