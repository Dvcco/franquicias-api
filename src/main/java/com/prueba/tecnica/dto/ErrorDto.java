package com.prueba.tecnica.dto;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.List;

@Value
@Builder
public class ErrorDto {

    Instant fecha;
    Integer estado;
    String error;
    String mensaje;
    String ruta;
    List<String> detalles;
}
