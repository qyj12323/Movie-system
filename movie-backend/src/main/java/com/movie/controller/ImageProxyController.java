package com.movie.controller;

import com.movie.util.SafeImageUrl;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URI;

@RestController
@RequestMapping("/proxy")
public class ImageProxyController {

    private static final String UA =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";

    private static final int MAX_BODY_BYTES = 4 * 1024 * 1024;

    private static final MediaType IMAGE_WEBP = MediaType.parseMediaType("image/webp");
    private static final MediaType IMAGE_AVIF = MediaType.parseMediaType("image/avif");

    private final RestTemplate imageProxyRestTemplate;

    public ImageProxyController(@Qualifier("imageProxyRestTemplate") RestTemplate imageProxyRestTemplate) {
        this.imageProxyRestTemplate = imageProxyRestTemplate;
    }

    @GetMapping("/image")
    public ResponseEntity<byte[]> proxyImage(@RequestParam String url) {
        if (url == null || url.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        if (url.length() > 2048) {
            return ResponseEntity.badRequest().build();
        }

        final URI uri;
        try {
            uri = URI.create(url.trim());
            SafeImageUrl.validate(uri);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        try {
            HttpHeaders headers = buildHeadersForTarget(uri.toString());
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            ResponseEntity<Resource> response = imageProxyRestTemplate.exchange(
                    uri,
                    HttpMethod.GET,
                    entity,
                    Resource.class
            );
            Resource resource = response.getBody();
            if (resource == null || !resource.isReadable()) {
                return ResponseEntity.status(HttpStatus.BAD_GATEWAY).build();
            }
            if (!isAllowedImageContentType(response.getHeaders().getContentType())) {
                return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).build();
            }

            final byte[] body;
            try (InputStream in = resource.getInputStream()) {
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) != -1) {
                    if (bos.size() + n > MAX_BODY_BYTES) {
                        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).build();
                    }
                    bos.write(buf, 0, n);
                }
                body = bos.toByteArray();
            }

            HttpHeaders respHeaders = new HttpHeaders();
            MediaType contentType = response.getHeaders().getContentType();
            respHeaders.setContentType(contentType != null ? contentType : MediaType.IMAGE_JPEG);
            respHeaders.setCacheControl(CacheControl.maxAge(java.time.Duration.ofDays(7)));
            return new ResponseEntity<>(body, respHeaders, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    private static boolean isAllowedImageContentType(MediaType mediaType) {
        if (mediaType == null) return false;
        if (MediaType.IMAGE_JPEG.includes(mediaType)) return true;
        if (MediaType.IMAGE_PNG.includes(mediaType)) return true;
        if (MediaType.IMAGE_GIF.includes(mediaType)) return true;
        if (IMAGE_WEBP.includes(mediaType)) return true;
        if (IMAGE_AVIF.includes(mediaType)) return true;
        return false;
    }

    /** 不同图床对 Referer 有要求；TMDB 用官网来源，豆瓣用豆瓣域名。 */
    static HttpHeaders buildHeadersForTarget(String url) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("User-Agent", UA);
        headers.set("Accept", "image/avif,image/webp,image/apng,image/*,*/*;q=0.8");
        String u = url.toLowerCase();
        if (u.contains("themoviedb.org") || u.contains("tmdb.org")) {
            headers.set("Referer", "https://www.themoviedb.org/");
        } else if (u.contains("upload.wikimedia.org") || u.contains("wikimedia.org")) {
            headers.set("Referer", "https://en.wikipedia.org/");
        } else if (u.contains("doubanio.com") || u.contains("douban.com")) {
            headers.set("Referer", "https://www.douban.com/");
        } else if (u.contains("media-amazon.com") || u.contains("imdb.com")) {
            headers.set("Referer", "https://www.imdb.com/");
        } else {
            headers.set("Referer", "https://www.google.com/");
        }
        return headers;
    }
}
