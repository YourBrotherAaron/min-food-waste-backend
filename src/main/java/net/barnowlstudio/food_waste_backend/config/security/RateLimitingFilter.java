package net.barnowlstudio.food_waste_backend.config.security;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.time.Duration;
import java.util.HexFormat;

@Component
public class RateLimitingFilter extends OncePerRequestFilter {

    private final Cache<String, Bucket> authBuckets = newBucketCache();
    private final Cache<String, Bucket> recipeBuckets = newBucketCache();

    @Value("${rate-limiting.enabled:true}")
    private boolean enabled;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        if (!enabled) {
            filterChain.doFilter(request, response);
            return;
        }

        // Decoded, unlike getRequestURI: otherwise /api/auth/%6Cogin would skip the login limit
        String path = request.getServletPath();
        String method = request.getMethod();
        // Spring answers HEAD with the GET endpoint, so it costs just as much
        boolean isRead = "GET".equals(method) || "HEAD".equals(method);
        Bucket bucket = null;

        if ("POST".equals(method) && path.equals("/api/auth/login")) {
            String ip = getClientIp(request);
            bucket = authBuckets.get(ip, k -> newBucket(3, 300));

        } else if ("POST".equals(method) && path.equals("/api/auth/register")) {
            String ip = getClientIp(request);
            bucket = authBuckets.get(ip + ":register", k -> newBucket(3, 300));

        } else if ("POST".equals(method) && path.equals("/api/auth/forgot-password")) {
            String ip = getClientIp(request);
            bucket = authBuckets.get(ip + ":forgot-password", k -> newBucket(3, 300));

        } else if ("PATCH".equals(method) && path.equals("/api/users/me/update")) {
            // Changing the email address sends an email
            String userId = getAuthenticatedUserId();
            if (userId != null) {
                bucket = authBuckets.get(userId + path, k -> newBucket(10, 3600));
            }

        } else if ("POST".equals(method) && path.equals("/api/users/me/delete")) {
            // Asks for the password, so it could be used to guess it
            String userId = getAuthenticatedUserId();
            if (userId != null) {
                bucket = authBuckets.get(userId + path, k -> newBucket(5, 3600));
            }

        } else if (isRead && path.equals("/api/recipes/search")) {
            String userId = getAuthenticatedUserId();
            if (userId != null) {
                bucket = recipeBuckets.get(userId + path, k -> newBucket(20, 60));
            }

        } else if (isRead && path.equals("/api/recipes/load-recipes")) {
            String userId = getAuthenticatedUserId();
            if (userId != null) {
                // One list costs about 4 of the 50 Spoonacular points that all users share per day
                bucket = recipeBuckets.get(userId + path, k -> newBucket(5, 3600));
            }
        }

        if (bucket != null && !bucket.tryConsume(1)) {
            response.setStatus(429);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Too many requests - please slow down\"}");
            return;
        }

        filterChain.doFilter(request, response);
    }

    // After an hour without requests every bucket is full again, so forgetting it changes nothing
    private static Cache<String, Bucket> newBucketCache() {
        return Caffeine.newBuilder().expireAfterAccess(Duration.ofHours(1)).build();
    }

    private Bucket newBucket(int capacity, int refillSeconds) {
        return Bucket.builder()
                .addLimit(Bandwidth.builder()
                        .capacity(capacity)
                        .refillGreedy(capacity, Duration.ofSeconds(refillSeconds))
                        .build())
                .build();
    }

    private String getClientIp(HttpServletRequest request) throws IOException {
        // Our nginx always overwrites X-Real-IP. X-Forwarded-For can be made up by the visitor.
        String realIp = request.getHeader("X-Real-IP");
        String ip = (realIp != null) ? realIp : request.getRemoteAddr();
        if (!ip.contains(":")) {
            return ip;
        }

        // An IPv6 visitor can switch between all addresses in their /64 network, so count that as one
        InetAddress address = InetAddress.getByName(ip);
        return (address instanceof Inet6Address)
                ? HexFormat.of().formatHex(address.getAddress(), 0, 8)
                : address.getHostAddress();
    }

    private String getAuthenticatedUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            return auth.getName();
        }
        return null;
    }
}
