package br.com.segredinhos.access;

import java.io.IOException;
import java.time.Clock;
import java.time.Duration;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;

class SessionGuardFilter extends OncePerRequestFilter {
    static final String STARTED_AT = "ACCESS_STARTED_AT";
    static final String VERSION = "ACCESS_VERSION";
    private final AccessService access;
    private final Clock clock;
    private final Duration timeout;

    SessionGuardFilter(AccessService access, Clock clock, Duration timeout) {
        this.access = access;
        this.clock = clock;
        this.timeout = timeout;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            var session = request.getSession(false);
            boolean valid = false;
            try {
                valid = session != null
                    && session.getAttribute(STARTED_AT) instanceof Long started
                    && session.getAttribute(VERSION) instanceof Long version
                    && clock.millis() - started < timeout.toMillis()
                    && version.longValue() == access.version();
            } catch (org.springframework.dao.DataAccessException unavailable) {
                SecurityConfiguration.writeError(response, 503, "Não foi possível verificar o acesso. Tente novamente.");
                return;
            }
            if (!valid) {
                if (session != null) session.invalidate();
                SecurityContextHolder.clearContext();
                SecurityConfiguration.writeError(response, 401, "A sessão expirou. Acesse novamente com seu PIN.");
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
