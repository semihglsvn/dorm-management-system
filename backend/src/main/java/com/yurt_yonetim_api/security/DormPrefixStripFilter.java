package com.yurt_yonetim_api.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class DormPrefixStripFilter extends OncePerRequestFilter {

    private static final String PREFIX = "/dorm-management-system";

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String uri = request.getRequestURI();
        if (uri != null && uri.startsWith(PREFIX)) {
            String strippedUri = uri.substring(PREFIX.length());
            if (strippedUri.isEmpty()) {
                strippedUri = "/";
            }
            final String targetUri = strippedUri;
            HttpServletRequest wrapped = new HttpServletRequestWrapper(request) {
                @Override
                public String getRequestURI() {
                    return targetUri;
                }

                @Override
                public StringBuffer getRequestURL() {
                    StringBuffer url = new StringBuffer();
                    String scheme = getScheme();
                    int port = getServerPort();
                    url.append(scheme).append("://").append(getServerName());
                    if (("http".equals(scheme) && port != 80) || ("https".equals(scheme) && port != 443)) {
                        url.append(":").append(port);
                    }
                    url.append(targetUri);
                    return url;
                }

                @Override
                public String getServletPath() {
                    return targetUri;
                }
            };
            filterChain.doFilter(wrapped, response);
            return;
        }
        filterChain.doFilter(request, response);
    }
}