package br.com.segredinhos.purchases;

import java.util.Map;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.server.ResponseStatusException;

@Order(0)
@RestControllerAdvice(assignableTypes={PurchaseController.class,StockController.class})
public class PurchaseErrors {
    @ExceptionHandler({MethodArgumentNotValidException.class,HttpMessageNotReadableException.class,MethodArgumentTypeMismatchException.class,MissingRequestHeaderException.class})
    ResponseEntity<?> invalid(Exception ignored) { return ResponseEntity.badRequest().body(Map.of("message","Confira datas, identificadores e valores. Pacotes devem ser inteiros positivos; preço positivo com até 12 dígitos inteiros e 2 decimais. A identificação da operação é obrigatória.")); }
    @ExceptionHandler({DataIntegrityViolationException.class,CannotAcquireLockException.class})
    ResponseEntity<?> conflict(Exception ignored) { return ResponseEntity.status(409).body(Map.of("message","A operação conflita com dados ou alterações existentes. Atualize a compra e confira o resultado antes de reenviar.")); }
    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<?> status(ResponseStatusException e) { return ResponseEntity.status(e.getStatusCode()).body(Map.of("message",e.getReason())); }
}
