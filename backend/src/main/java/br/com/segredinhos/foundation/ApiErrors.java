package br.com.segredinhos.foundation;

import java.util.Map;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiErrors {
    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    ResponseEntity<?> invalidInput(Exception ignored) {
        return ResponseEntity.badRequest().body(Map.of("message", "Confira os dados informados. O PIN deve conter 8 dígitos."));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<?> invalidPolicy(IllegalArgumentException ignored) {
        return ResponseEntity.badRequest().body(Map.of("message", "Use um PIN de 8 dígitos que não seja uma sequência simples."));
    }

    @ExceptionHandler(DataAccessException.class)
    ResponseEntity<?> unavailable(DataAccessException ignored) {
        return ResponseEntity.status(503).body(Map.of("message", "Não foi possível concluir a operação. Tente novamente."));
    }
}
