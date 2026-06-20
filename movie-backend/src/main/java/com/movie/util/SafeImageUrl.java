package com.movie.util;

import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 图片外链代理的 URL 安全校验：HTTPS + 域名白名单 + 禁止私网解析（降低 SSRF 风险）。
 */
public final class SafeImageUrl {

    private static final Pattern IPV4 = Pattern.compile(
            "^(\\d{1,3}\\.){3}\\d{1,3}$"
    );

    private static final Set<String> ALLOWED_ROOT_DOMAINS = Set.of(
            "themoviedb.org",
            "tmdb.org",
            "doubanio.com",
            "douban.com",
            "wikimedia.org",
            "imdb.com",
            "media-amazon.com"
    );

    private SafeImageUrl() {
    }

    public static void validate(URI uri) {
        if (uri == null) {
            throw new IllegalArgumentException("url不能为空");
        }
        if (!"https".equalsIgnoreCase(uri.getScheme())) {
            throw new IllegalArgumentException("仅支持 https 图片地址");
        }
        if (uri.getUserInfo() != null) {
            throw new IllegalArgumentException("不允许在图片 URL 中携带用户信息");
        }
        String host = uri.getHost();
        if (host == null || host.isBlank()) {
            throw new IllegalArgumentException("图片地址缺少域名");
        }
        host = host.toLowerCase(Locale.ROOT).trim();
        if (isIpLiteral(host)) {
            throw new IllegalArgumentException("不允许使用 IP 直连地址");
        }
        int port = uri.getPort();
        if (port != -1 && port != 443) {
            throw new IllegalArgumentException("仅允许使用默认 443 端口");
        }
        if (!isAllowedHost(host)) {
            throw new IllegalArgumentException("该图片域名不在允许列表中");
        }
        assertNotPrivateHost(host);
    }

    private static boolean isIpLiteral(String host) {
        if (IPV4.matcher(host).matches()) {
            return true;
        }
        // IPv6 字面量（含 [] 的情况在 URI 解析后通常不带括号）
        return host.contains(":");
    }

    private static boolean isAllowedHost(String host) {
        for (String root : ALLOWED_ROOT_DOMAINS) {
            if (host.equals(root) || host.endsWith("." + root)) {
                return true;
            }
        }
        return false;
    }

    private static void assertNotPrivateHost(String host) {
        InetAddress[] addresses;
        try {
            addresses = InetAddress.getAllByName(host);
        } catch (UnknownHostException e) {
            throw new IllegalArgumentException("域名无法解析");
        }
        for (InetAddress a : addresses) {
            if (isDisallowedAddress(a)) {
                throw new IllegalArgumentException("目标地址不在允许的公网范围");
            }
        }
    }

    private static boolean isDisallowedAddress(InetAddress a) {
        if (a.isAnyLocalAddress() || a.isLoopbackAddress() || a.isLinkLocalAddress() || a.isSiteLocalAddress()) {
            return true;
        }
        byte[] b = a.getAddress();
        if (b.length == 4) {
            int first = b[0] & 0xff;
            // 0.0.0.0/8
            if (first == 0) return true;
            // 10.0.0.0/8
            if (first == 10) return true;
            // 100.64.0.0/10 (CGNAT)
            if (first == 100 && (b[1] & 0xff) >= 64 && (b[1] & 0xff) <= 127) return true;
            // 127.0.0.0/8
            if (first == 127) return true;
            // 169.254.0.0/16
            if (first == 169 && (b[1] & 0xff) == 254) return true;
            // 172.16.0.0/12
            if (first == 172 && (b[1] & 0xff) >= 16 && (b[1] & 0xff) <= 31) return true;
            // 192.168.0.0/16
            if (first == 192 && (b[1] & 0xff) == 168) return true;
            // 198.18.0.0/15 (benchmark)
            if (first == 198 && ((b[1] & 0xff) == 18 || (b[1] & 0xff) == 19)) return true;
            // 192.0.0.0/24, 192.0.2.0/24, 198.51.100.0/24, 203.0.113.0/24
            if (first == 192 && (b[1] & 0xff) == 0 && (b[2] & 0xff) == 0) return true;
            if (first == 192 && (b[1] & 0xff) == 0 && (b[2] & 0xff) == 2) return true;
            if (first == 198 && (b[1] & 0xff) == 51 && (b[2] & 0xff) == 100) return true;
            if (first == 203 && (b[1] & 0xff) == 0 && (b[2] & 0xff) == 113) return true;
            // 224.0.0.0/4 + 240.0.0.0/4
            if (first >= 224) return true;
            return false;
        }
        if (b.length == 16) {
            int first = b[0] & 0xff;
            // Unique Local IPv6 Unicast fc00::/7
            if (first == 0xfc || first == 0xfd) return true;
            // ::ffff:x.x.x.x（IPv4-mapped）
            boolean maybeIPv4Mapped = true;
            for (int i = 0; i < 10; i++) {
                if (b[i] != 0) {
                    maybeIPv4Mapped = false;
                    break;
                }
            }
            if (maybeIPv4Mapped && (b[10] & 0xff) == 0xff && (b[11] & 0xff) == 0xff) {
                try {
                    return isDisallowedAddress(InetAddress.getByAddress(new byte[]{b[12], b[13], b[14], b[15]}));
                } catch (UnknownHostException ignored) {
                    return true;
                }
            }
            // 其他 IPv6 私网/本地常见段：ff00::/8 多播等
            if (first == 0xff) return true;
            if (first == 0xfe && ((b[1] & 0xff) & 0xc0) == 0x80) return true; // link-local fe80::/10
        }
        return false;
    }
}
