package com.prueba.tecnica.dto;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.List;

/** Formato uniforme de las respuestas de error. */
@Value
@Builder
public class ErrorDto {

    Instant fecha;
    int estado;
    String error;
    String mensaje;
    String ruta;
    List<String> detalles;
}
