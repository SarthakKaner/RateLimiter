package com.sarthak.ratelimiter.interceptor;

import com.sarthak.ratelimiter.model.dto.RateLimitResult;
import com.sarthak.ratelimiter.service.RateLimiterService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class RateLimitInterceptor implements HandlerInterceptor {

    private final RateLimiterService rateLimiterService;

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        String userId = request.getHeader("X-USER-ID");
        String ip = request.getRemoteAddr();
        String path = request.getRequestURI();

        RateLimitResult result =
                rateLimiterService.isAllowed(userId, ip, path);

        // Set headers only if rule applied
        if (result.limit() > 0) {
            response.setHeader("X-RateLimit-Limit",
                    String.valueOf(result.limit()));

            response.setHeader("X-RateLimit-Remaining",
                    String.valueOf(result.remaining()));

            response.setHeader("X-RateLimit-Reset",
                    String.valueOf(result.resetEpochSeconds()));
        }

        if (!result.allowed()) {
            response.setStatus(429);
            response.getWriter().write("Too many requests");
            return false;
        }

        return true;
    }
}