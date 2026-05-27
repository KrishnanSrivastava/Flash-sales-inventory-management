// server/src/main/java/com/flashsale/security/BotFilter.java

package com.flashsale.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flashsale.service.BotProtectionService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;

@Component
public class BotFilter extends OncePerRequestFilter {

    private final ObjectMapper objectMapper;
    private final BotProtectionService botProtectionService;

    // Use @Lazy so Spring Security doesn't crash trying to load Redis configs too early
    public BotFilter(ObjectMapper objectMapper, @Lazy BotProtectionService botProtectionService) {
        this.objectMapper = objectMapper;
        this.botProtectionService = botProtectionService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        if (path.startsWith("/api/queue") || path.startsWith("/api/order")) {
            
            String ipAddress = getClientIp(request);
            String userAgent = request.getHeader("User-Agent");
            
            if (userAgent == null || userAgent.trim().isEmpty()) {
                rejectRequest(response, "Missing User-Agent");
                return;
            }

            // Execute actual bot logic
            if (botProtectionService.isMalicious(ipAddress, userAgent)) {
                rejectRequest(response, "Malicious activity or rate limit exceeded.");
                return;
            }

            request.setAttribute("clientIp", ipAddress);
            request.setAttribute("userAgent", userAgent);
        }

        filterChain.doFilter(request, response);
    }

    private void rejectRequest(HttpServletResponse response, String reason) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json");
        response.getWriter().write(objectMapper.writeValueAsString(
                Map.of("error", "Access Denied", "reason", reason)
        ));
    }

    private String getClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null || xfHeader.isEmpty()) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0].trim();
    }
}