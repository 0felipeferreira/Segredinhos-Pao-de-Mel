package br.com.segredinhos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.WebApplicationType;

@SpringBootApplication
public class SegredinhosApplication {
    public static void main(String[] args) {
        var application = new SpringApplication(SegredinhosApplication.class);
        boolean administrative = java.util.Arrays.stream(args).anyMatch(arg -> arg.startsWith("--access-admin="));
        if (administrative) application.setWebApplicationType(WebApplicationType.NONE);
        var context = application.run(args);
        if (administrative) context.close();
    }
}
