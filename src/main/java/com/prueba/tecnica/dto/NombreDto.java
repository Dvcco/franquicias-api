package com.prueba.tecnica.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.prueba.tecnica.dto.deserializador.TextoEstrictoDeserializador;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NombreDto {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
    @JsonDeserialize(using = TextoEstrictoDeserializador.class)
    private String nombre;
}
