package br.com.segredinhos.access;

import java.time.Clock;
import java.util.List;
import java.util.Map;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy;
import org.springframework.security.web.csrf.CsrfAuthenticationStrategy;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication
public class AccessController {
    public record PinRequest(@NotNull @Pattern(regexp = "[0-9]{8}") String pin) {
        @Override public String toString() { return "PinRequest[redacted]"; }
    }
    public record ChangeRequest(@NotNull @Pattern(regexp = "[0-9]{8}") String currentPin,
            @NotNull @Pattern(regexp = "[0-9]{8}") String nextPin) {
        @Override public String toString() { return "ChangeRequest[redacted]"; }
    }

    private final AccessService access;
    private final HttpSessionSecurityContextRepository contexts;
    private final HttpSessionCsrfTokenRepository csrf;
    private final Clock clock;

    public AccessController(AccessService access, HttpSessionSecurityContextRepository contexts,
            HttpSessionCsrfTokenRepository csrf, Clock clock) {
        this.access = access;
        this.contexts = contexts;
        this.csrf = csrf;
        this.clock = clock;
    }

    @GetMapping("/api/auth/csrf")
    Map<String, String> csrf(CsrfToken token) {
        return Map.of("token", token.getToken(), "headerName", token.getHeaderName());
    }

    @PostMapping("/api/auth/login")
    ResponseEntity<?> login(@Valid @RequestBody PinRequest body, HttpServletRequest request, HttpServletResponse response) {
        var result = access.authenticate(body.pin());
        if (result.status() != AccessService.Status.SUCCESS) return failure(result.status());
        var authentication = UsernamePasswordAuthenticationToken.authenticated("Esther", null,
                List.of(new SimpleGrantedAuthority("ROLE_OWNER")));
        new ChangeSessionIdAuthenticationStrategy().onAuthentication(authentication, request, response);
        new CsrfAuthenticationStrategy(csrf).onAuthentication(authentication, request, response);
        var session = request.getSession(true);
        session.setAttribute(SessionGuardFilter.STARTED_AT, clock.millis());
        session.setAttribute(SessionGuardFilter.VERSION, result.version());
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        contexts.saveContext(context, request, response);
        return ResponseEntity.ok(Map.of("name", "Esther"));
    }

    @GetMapping("/api/auth/session")
    Map<String, String> session() { return Map.of("name", "Esther"); }

    @PostMapping("/api/auth/change-pin")
    ResponseEntity<?> change(@Valid @RequestBody ChangeRequest body, HttpServletRequest request) {
        var result = access.changePin(body.currentPin(), body.nextPin());
        if (result.status() != AccessService.Status.SUCCESS) return failure(result.status());
        var session = request.getSession(false);
        if (session != null) session.invalidate();
        SecurityContextHolder.clearContext();
        return ResponseEntity.noContent().build();
    }

    private ResponseEntity<?> failure(AccessService.Status status) {
        return switch (status) {
            case BLOCKED -> ResponseEntity.status(429).header("Retry-After", "900")
                .body(Map.of("message", "Muitas tentativas. Aguarde 15 minutos antes de tentar novamente."));
            case UNCONFIGURED -> ResponseEntity.status(503)
                .body(Map.of("message", "O acesso ainda não foi inicializado pelo responsável."));
            default -> ResponseEntity.status(401).body(Map.of("message", "Não foi possível acessar. Confira o PIN."));
        };
    }
}
