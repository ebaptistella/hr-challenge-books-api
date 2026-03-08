package com.github.ebaptistella.books.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Audit filter: logs method, URI, status and duration for /api/** requests.
 * Log format: AUDIT | GET /api/books | 200 | 45ms
 */
@Component
@Order(1)
public class AuditFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(AuditFilter.class);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (!(request instanceof HttpServletRequest req) || !(response instanceof HttpServletResponse res)) {
            chain.doFilter(request, response);
            return;
        }
        if (!req.getRequestURI().startsWith("/api/")) {
            chain.doFilter(request, response);
            return;
        }
        long start = System.currentTimeMillis();
        StatusCapturingResponseWrapper wrapper = new StatusCapturingResponseWrapper(res);
        chain.doFilter(request, wrapper);
        int status = wrapper.getCapturedStatus();
        long ms = System.currentTimeMillis() - start;
        log.info("AUDIT | {} {} | {} | {}ms", req.getMethod(), req.getRequestURI(), status, ms);
    }

    private static class StatusCapturingResponseWrapper extends HttpServletResponseWrapper {
        private int capturedStatus = 200;

        public StatusCapturingResponseWrapper(HttpServletResponse response) {
            super(response);
        }

        @Override
        public void setStatus(int sc) {
            this.capturedStatus = sc;
            super.setStatus(sc);
        }

        @Override
        public void sendError(int sc) throws IOException {
            this.capturedStatus = sc;
            super.sendError(sc);
        }

        @Override
        public void sendError(int sc, String msg) throws IOException {
            this.capturedStatus = sc;
            super.sendError(sc, msg);
        }

        public int getCapturedStatus() {
            return capturedStatus;
        }
    }
}
