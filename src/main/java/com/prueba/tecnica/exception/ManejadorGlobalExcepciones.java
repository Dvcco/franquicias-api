package com.prueba.tecnica.exception;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import com.prueba.tecnica.dto.ErrorDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.ServerWebInputException;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class ManejadorGlobalExcepciones {

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ErrorDto> manejarNoEncontrado(RecursoNoEncontradoException ex, ServerWebExchange exchange) {
        return construir(HttpStatus.NOT_FOUND, ex.getMessage(), exchange, Collections.emptyList());
    }

    @ExceptionHandler(ConflictoException.class)
    public ResponseEntity<ErrorDto> manejarConflicto(ConflictoException ex, ServerWebExchange exchange) {
        return construir(HttpStatus.CONFLICT, ex.getMessage(), exchange, Collections.emptyList());
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<ErrorDto> manejarDuplicado(DuplicateKeyException ex, ServerWebExchange exchange) {
        return construir(HttpStatus.CONFLICT, "Ya existe una franquicia con ese nombre",
                exchange, Collections.emptyList());
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ErrorDto> manejarConcurrencia(OptimisticLockingFailureException ex,
                                                        ServerWebExchange exchange) {
        return construir(HttpStatus.CONFLICT, "El recurso fue modificado concurrentemente, intente de nuevo",
                exchange, Collections.emptyList());
    }

    @ExceptionHandler(WebExchangeBindException.class)
    public ResponseEntity<ErrorDto> manejarValidacion(WebExchangeBindException ex, ServerWebExchange exchange) {
        List<String> detalles = ex.getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.toList());
        return construir(HttpStatus.BAD_REQUEST, "La peticion no es valida", exchange, detalles);
    }

    @ExceptionHandler(ServerWebInputException.class)
    public ResponseEntity<ErrorDto> manejarEntradaInvalida(ServerWebInputException ex, ServerWebExchange exchange) {
        return construir(HttpStatus.BAD_REQUEST, "El cuerpo de la peticion es invalido o esta mal formado",
                exchange, detallesDeEntrada(ex));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDto> manejarInesperado(Exception ex, ServerWebExchange exchange) {
        log.error("Error inesperado procesando {}", exchange.getRequest().getPath(), ex);
        return construir(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor",
                exchange, Collections.emptyList());
    }

    private static List<String> detallesDeEntrada(Throwable ex) {
        Throwable causa = ex;
        while (causa != null && !(causa instanceof JsonMappingException)) {
            causa = causa.getCause();
        }
        if (causa == null || causa instanceof JsonParseException) {
            return Collections.emptyList();
        }
        JsonMappingException error = (JsonMappingException) causa;
        String campo = error.getPath().stream()
                .map(referencia -> referencia.getFieldName() != null
                        ? referencia.getFieldName()
                        : "[" + referencia.getIndex() + "]")
                .collect(Collectors.joining("."));
        if (campo.isEmpty()) {
            return Collections.emptyList();
        }
        String motivo = error instanceof UnrecognizedPropertyException
                ? "campo no permitido"
                : "tipo de dato invalido";
        return Collections.singletonList(campo + ": " + motivo);
    }

    private static ResponseEntity<ErrorDto> construir(HttpStatus estado, String mensaje,
                                                      ServerWebExchange exchange, List<String> detalles) {
        ErrorDto cuerpo = ErrorDto.builder()
                .fecha(Instant.now())
                .estado(estado.value())
                .error(estado.getReasonPhrase())
                .mensaje(mensaje)
                .ruta(exchange.getRequest().getPath().value())
                .detalles(detalles)
                .build();
        return ResponseEntity.status(estado).body(cuerpo);
    }
}
