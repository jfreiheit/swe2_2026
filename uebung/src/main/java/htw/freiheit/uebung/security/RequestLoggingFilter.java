package htw.freiheit.uebung.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Glied der SecurityFilterChain, das den Request immer weitergibt und auf dem Rückweg protokolliert.
 */
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger LOG = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        long start = System.currentTimeMillis();          // Phase 1: vor dem nächsten Glied
        try {
            filterChain.doFilter(request, response);       // weitergeben
        } finally {
            long dauer = System.currentTimeMillis() - start; // Phase 2: auf dem Rückweg
            LOG.info("{} {} -> {} ({} ms)", request.getMethod(), request.getRequestURI(),
                    response.getStatus(), dauer);
        }
    }
}
