package br.com.segredinhos.access;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.sql.Timestamp;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccessService {
    public enum Status { SUCCESS, INVALID, BLOCKED, UNCONFIGURED }
    public record Result(Status status, long version) { }
    private record State(String hash, long version, int failures, Instant window, Instant blockedUntil) { }

    private final JdbcTemplate jdbc;
    private final PasswordEncoder encoder;
    private final Clock clock;
    private final Duration attemptWindow;
    private final int maxFailures;
    private final String dummyHash;

    public AccessService(JdbcTemplate jdbc, PasswordEncoder encoder, Clock clock,
            @Value("${app.access.attempt-window}") Duration attemptWindow,
            @Value("${app.access.max-failures}") int maxFailures) {
        this.jdbc = jdbc;
        this.encoder = encoder;
        this.clock = clock;
        this.attemptWindow = attemptWindow;
        this.maxFailures = maxFailures;
        this.dummyHash = encoder.encode(UUID.randomUUID().toString());
    }

    @Transactional
    public Result authenticate(String pin) { return checkLocked(pin, null); }

    @Transactional
    public Result changePin(String currentPin, String nextPin) {
        if (!PinPolicy.isValid(nextPin)) throw new IllegalArgumentException("O novo PIN deve ter 8 dígitos e não pode ser uma sequência simples.");
        return checkLocked(currentPin, nextPin);
    }

    private Result checkLocked(String pin, String nextPin) {
        State state = lockState();
        Instant now = clock.instant();
        if (state.blockedUntil() != null && state.blockedUntil().isAfter(now)) return new Result(Status.BLOCKED, state.version());
        if (state.hash() == null) {
            encoder.matches(pin, dummyHash);
            return new Result(Status.UNCONFIGURED, state.version());
        }
        if (!encoder.matches(pin, state.hash())) {
            boolean fresh = state.window() == null || !now.isBefore(state.window().plus(attemptWindow));
            int failures = fresh ? 1 : state.failures() + 1;
            Instant window = fresh ? now : state.window();
            Instant blocked = failures >= maxFailures ? now.plus(attemptWindow) : null;
            jdbc.update("UPDATE access_state SET failures=?, window_started_at=?, blocked_until=? WHERE id=1",
                    failures, Timestamp.from(window), blocked == null ? null : Timestamp.from(blocked));
            // Retornar, em vez de lançar exceção, mantém os contadores após commit.
            return new Result(failures >= maxFailures ? Status.BLOCKED : Status.INVALID, state.version());
        }
        if (nextPin != null) {
            setPin(nextPin);
            return new Result(Status.SUCCESS, state.version() + 1);
        }
        jdbc.update("UPDATE access_state SET failures=0, window_started_at=NULL, blocked_until=NULL WHERE id=1");
        return new Result(Status.SUCCESS, state.version());
    }

    public long version() { return jdbc.queryForObject("SELECT credential_version FROM access_state WHERE id=1", Long.class); }

    @Transactional
    public void administer(String pin, boolean reset) {
        if (!PinPolicy.isValid(pin)) throw new IllegalArgumentException("O PIN deve ter 8 dígitos e não pode ser uma sequência simples.");
        State state = lockState();
        if (!reset && state.hash() != null) throw new IllegalStateException("O acesso já foi inicializado. Use o procedimento de recuperação aprovado.");
        if (reset && state.hash() == null) throw new IllegalStateException("Inicialize o acesso antes de usar a recuperação.");
        setPin(pin);
    }

    private void setPin(String pin) {
        jdbc.update("UPDATE access_state SET pin_hash=?, credential_version=credential_version+1, failures=0, window_started_at=NULL, blocked_until=NULL WHERE id=1", encoder.encode(pin));
        jdbc.update("DELETE FROM spring_session");
    }

    private State lockState() {
        return jdbc.queryForObject("SELECT * FROM access_state WHERE id=1 FOR UPDATE", (rs, row) -> {
            Timestamp window = rs.getTimestamp("window_started_at");
            Timestamp blocked = rs.getTimestamp("blocked_until");
            return new State(rs.getString("pin_hash"), rs.getLong("credential_version"), rs.getInt("failures"),
                    window == null ? null : window.toInstant(), blocked == null ? null : blocked.toInstant());
        });
    }
}
