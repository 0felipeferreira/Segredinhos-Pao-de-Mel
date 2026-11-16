package br.com.segredinhos.access;

import java.time.Clock;
import java.time.Duration;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.session.web.http.DefaultCookieSerializer;

@Configuration
@ConditionalOnWebApplication
public class SecurityConfiguration {
    @Bean
    org.springframework.security.authentication.AuthenticationManager authenticationManager() {
        // O único fluxo de credencial é o PIN verificado por AccessService. Sem login/senha padrão.
        return authentication -> { throw new org.springframework.security.authentication.BadCredentialsException("Fluxo não disponível."); };
    }

    @Bean
    HttpSessionSecurityContextRepository securityContexts() { return new HttpSessionSecurityContextRepository(); }

    @Bean
    HttpSessionCsrfTokenRepository csrfTokens() { return new HttpSessionCsrfTokenRepository(); }

    @Bean
    DefaultCookieSerializer cookieSerializer(@Value("${app.access.secure-cookie}") boolean secure) {
        var serializer = new DefaultCookieSerializer();
        serializer.setCookieName("SEGREDINHOS_SESSION");
        serializer.setUseHttpOnlyCookie(true);
        serializer.setUseSecureCookie(secure);
        serializer.setSameSite("Lax");
        serializer.setCookiePath("/");
        return serializer;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, HttpSessionSecurityContextRepository contexts,
            HttpSessionCsrfTokenRepository csrf, AccessService access, Clock clock,
            @Value("${app.access.absolute-timeout}") Duration absoluteTimeout) throws Exception {
        http
            .securityContext(config -> config.securityContextRepository(contexts))
            .csrf(config -> config.csrfTokenRepository(csrf))
            .requestCache(config -> config.disable())
            .authorizeHttpRequests(config -> config
                .requestMatchers("/api/auth/csrf", "/api/auth/login", "/error").permitAll()
                .anyRequest().authenticated())
            .exceptionHandling(config -> config
                .authenticationEntryPoint((request, response, error) -> writeError(response, 401, "Acesse com seu PIN para continuar."))
                .accessDeniedHandler((request, response, error) -> writeError(response, 403, "Requisição não autorizada. Atualize a página e tente novamente.")))
            .logout(config -> config
                .logoutUrl("/api/auth/logout")
                .deleteCookies("SEGREDINHOS_SESSION")
                .logoutSuccessHandler((request, response, authentication) -> response.setStatus(204)))
            .addFilterBefore(new SessionGuardFilter(access, clock, absoluteTimeout), AuthorizationFilter.class);
        return http.build();
    }

    static void writeError(HttpServletResponse response, int status, String message) throws java.io.IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control", "no-store");
        response.getWriter().write("{\"message\":\"" + message + "\"}");
    }
}
