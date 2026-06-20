package com.movie.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * 将地图逆地理返回的地名字符串与系统里的 cinema.region 列表对齐。
 */
public final class RegionLocateMatcher {

    private RegionLocateMatcher() {}

    public static String match(Collection<String> regions, Collection<String> hints) {
        if (regions == null || regions.isEmpty() || hints == null) {
            return null;
        }
        LinkedHashSet<String> hset = new LinkedHashSet<>();
        for (String h : hints) {
            if (h == null) {
                continue;
            }
            String t = h.trim();
            if (t.isEmpty() || "中国".equals(t) || "中华人民共和国".equals(t)) {
                continue;
            }
            hset.add(t);
        }
        if (hset.isEmpty()) {
            return null;
        }
        List<String> rs = new ArrayList<>(new LinkedHashSet<>(regions));
        rs.sort((a, b) -> Integer.compare(b.length(), a.length()));

        for (String r : rs) {
            for (String h : hset) {
                if (h.equals(r)) {
                    return r;
                }
            }
        }
        for (String r : rs) {
            for (String h : hset) {
                if (h.endsWith(r) || r.endsWith(h)) {
                    return r;
                }
            }
        }
        for (String r : rs) {
            String rc = normalizeAdmin(r);
            if (rc.isEmpty()) {
                continue;
            }
            for (String h : hset) {
                String hc = normalizeAdmin(h);
                if (!hc.isEmpty() && rc.equals(hc)) {
                    return r;
                }
            }
        }
        for (String r : rs) {
            for (String h : hset) {
                if (h.contains(r) || r.contains(h)) {
                    return r;
                }
            }
        }
        return null;
    }

    private static String normalizeAdmin(String s) {
        String t = s.trim();
        String[] suffixes = {
                "特别行政区",
                "维吾尔自治区", "壮族自治区", "回族自治区", "自治区",
                "土家族苗族自治州", "苗族侗族自治州", "布依族苗族自治州",
                "哈尼族彝族自治州", "朝鲜族自治州",
                "彝族自治州", "藏族自治州", "蒙古自治州", "哈萨克自治州",
                "柯尔克孜自治州", "傣族自治州", "傈僳族自治州", "白族自治州", "羌族自治州",
                "自治州", "地区", "盟", "市辖区", "市", "省", "县", "区"
        };
        boolean changed = true;
        while (changed && t.length() > 1) {
            changed = false;
            for (String suf : suffixes) {
                if (t.endsWith(suf)) {
                    t = t.substring(0, t.length() - suf.length());
                    changed = true;
                    break;
                }
            }
        }
        return t;
    }
}
