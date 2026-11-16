package br.com.segredinhos.access;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Value;

@Configuration
public class AccessConfiguration {
    @Bean
    Clock clock() { return Clock.systemUTC(); }

    @Bean
    ZoneId businessZone(@Value("${app.business-zone}") String zone) { return ZoneId.of(zone); }

    @Bean
    PasswordEncoder passwordEncoder() {
        // Argon2id: salt 16 bytes, hash 32 bytes, 19 MiB, duas iterações, paralelismo 1.
        return new Argon2PasswordEncoder(16, 32, 1, 19456, 2);
    }
}
