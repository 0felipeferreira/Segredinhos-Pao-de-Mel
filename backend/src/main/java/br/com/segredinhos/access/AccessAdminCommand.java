package br.com.segredinhos.access;

import java.util.Arrays;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "access-admin")
public class AccessAdminCommand implements ApplicationRunner {
    private final AccessService access;
    public AccessAdminCommand(AccessService access) { this.access = access; }

    @Override
    public void run(ApplicationArguments args) {
        var mode = args.getOptionValues("access-admin").getFirst();
        if (!mode.equals("initialize") && !mode.equals("reset")) throw new IllegalArgumentException("Modo administrativo inválido.");
        var console = System.console();
        if (console == null) throw new IllegalStateException("Abra um terminal interativo e execute o JAR diretamente. O PIN não pode ser passado por argumento ou arquivo.");
        char[] first = console.readPassword("Novo PIN (8 dígitos): ");
        char[] second = console.readPassword("Confirme o PIN: ");
        try {
            if (first == null || second == null || !Arrays.equals(first, second)) throw new IllegalArgumentException("Os valores não coincidem.");
            access.administer(new String(first), mode.equals("reset"));
            console.printf("Acesso atualizado. Todas as sessões anteriores foram revogadas.%n");
        } finally {
            if (first != null) Arrays.fill(first, '\0');
            if (second != null) Arrays.fill(second, '\0');
        }
    }
}
