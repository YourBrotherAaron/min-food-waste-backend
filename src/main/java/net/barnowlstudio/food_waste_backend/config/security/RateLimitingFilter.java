package net.barnowlstudio.food_waste_backend.config.security;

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
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitingFilter extends OncePerRequestFilter {

    private final Map<String, Bucket> authBuckets = new ConcurrentHashMap<>();
    private final Map<String, Bucket> recipeBuckets = new ConcurrentHashMap<>();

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

        String path = request.getRequestURI();
        String method = request.getMethod();
        Bucket bucket = null;

        if ("POST".equals(method) && path.equals("/api/auth/login")) {
            String ip = getClientIp(request);
            bucket = authBuckets.computeIfAbsent(ip, k -> newBucket(3, 300));

        } else if ("POST".equals(method) && path.equals("/api/auth/register")) {
            String ip = getClientIp(request);
            bucket = authBuckets.computeIfAbsent(ip + ":register", k -> newBucket(3, 300));

        } else if ("POST".equals(method) && path.equals("/api/auth/forgot-password")) {
            String ip = getClientIp(request);
            bucket = authBuckets.computeIfAbsent(ip + ":forgot-password", k -> newBucket(3, 300));

        } else if ("PATCH".equals(method) && path.equals("/api/users/me/update")) {
            // Changing the email address sends an email
            String userId = getAuthenticatedUserId();
            if (userId != null) {
                bucket = authBuckets.computeIfAbsent(userId + path, k -> newBucket(10, 3600));
            }

        } else if ("GET".equals(method) && path.equals("/api/recipes/search")) {
            String userId = getAuthenticatedUserId();
            if (userId != null) {
                bucket = recipeBuckets.computeIfAbsent(userId + path, k -> newBucket(20, 60));
            }

        } else if ("GET".equals(method) && path.equals("/api/recipes/load-recipes")) {
            String userId = getAuthenticatedUserId();
            if (userId != null) {
                bucket = recipeBuckets.computeIfAbsent(userId + path, k -> newBucket(10, 60));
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

    private Bucket newBucket(int capacity, int refillSeconds) {
        return Bucket.builder()
                .addLimit(Bandwidth.builder()
                        .capacity(capacity)
                        .refillGreedy(capacity, Duration.ofSeconds(refillSeconds))
                        .build())
                .build();
    }

    private String getClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        return (forwarded != null) ? forwarded.split(",")[0].trim() : request.getRemoteAddr();
    }

    private String getAuthenticatedUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            return auth.getName();
        }
        return null;
    }
}
