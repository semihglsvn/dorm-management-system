package com.yurt_yonetim_api.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class AuthRateLimitFilter extends OncePerRequestFilter {

    private static final int MAX_ATTEMPTS = 8;
    private static final long WINDOW_SECONDS = 60;
    private static final int CLEANUP_EVERY_N_REQUESTS = 200;

    private final Map<String, Deque<Long>> attemptsByKey = new ConcurrentHashMap<>();
    private final AtomicInteger requestCounter = new AtomicInteger(0);

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String path = getNormalizedPath(request);
        return !path.endsWith("/api/auth/login") && !path.endsWith("/api/auth/forgot-password");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        long now = Instant.now().getEpochSecond();
        if (requestCounter.incrementAndGet() % CLEANUP_EVERY_N_REQUESTS == 0) {
            evictExpiredKeys(now);
        }

        String clientIp = extractClientIp(request);
        String bucketKey = clientIp + ":" + getNormalizedPath(request);
        long windowStart = now - WINDOW_SECONDS;

        long retryAfterSeconds = 0;
        boolean allowed;

        Deque<Long> timestamps = attemptsByKey.computeIfAbsent(bucketKey, k -> new ArrayDeque<>());
        synchronized (timestamps) {
            while (!timestamps.isEmpty() && timestamps.peekFirst() <= windowStart) {
                timestamps.pollFirst();
            }
            if (timestamps.size() >= MAX_ATTEMPTS) {
                allowed = false;
                Long oldest = timestamps.peekFirst();
                retryAfterSeconds = oldest != null ? Math.max(1L, (oldest + WINDOW_SECONDS) - now) : WINDOW_SECONDS;
            } else {
                timestamps.addLast(now);
                allowed = true;
            }
        }

        if (!allowed) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            response.setHeader("Retry-After", String.valueOf(retryAfterSeconds));
            response.getWriter().write(
                    "{\"error\":\"Too many login attempts. Please try again in " + retryAfterSeconds + " seconds.\"}"
            );
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String getNormalizedPath(HttpServletRequest request) {
        String contextPath = request.getContextPath();
        String uri = request.getRequestURI();
        if (contextPath != null && !contextPath.isEmpty() && uri.startsWith(contextPath)) {
            return uri.substring(contextPath.length());
        }
        return uri;
    }

    private String extractClientIp(HttpServletRequest request) {
        // Behind Cloudflare Tunnel / reverse proxy, CF-Connecting-IP or X-Forwarded-For holds the real client IP
        String cfIp = request.getHeader("CF-Connecting-IP");
        if (cfIp != null && !cfIp.isBlank()) {
            return cfIp.trim();
        }
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            return xff.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private void evictExpiredKeys(long now) {
        long cutoff = now - WINDOW_SECONDS;
        attemptsByKey.forEach((key, deque) -> {
            synchronized (deque) {
                while (!deque.isEmpty() && deque.peekFirst() <= cutoff) {
                    deque.pollFirst();
                }
                if (deque.isEmpty()) {
                    attemptsByKey.remove(key, deque);
                }
            }
        });
    }
}