package com.medisync;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Emits one access-log line per request and reports the elapsed time back to
 * the client as {@code X-Response-Time-Ms}.
 *
 * <p>Runs just after {@link RequestIdFilter} so the correlation id is available
 * in the MDC.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class ResponseTimeFilter extends OncePerRequestFilter {

    public static final String HEADER = "X-Response-Time-Ms";

    private static final Logger log = LoggerFactory.getLogger(ResponseTimeFilter.class);

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain) throws ServletException, IOException {
        long start = System.nanoTime();
        try {
            chain.doFilter(request, response);
        } finally {
            long elapsedMs = (System.nanoTime() - start) / 1_000_000;
            response.setHeader(HEADER, Long.toString(elapsedMs));
            log.info("{} {} -> {} in {}ms requestId={}",
                request.getMethod(),
                request.getRequestURI(),
                response.getStatus(),
                elapsedMs,
                MDC.get(RequestIdFilter.MDC_KEY));
        }
    }
}
