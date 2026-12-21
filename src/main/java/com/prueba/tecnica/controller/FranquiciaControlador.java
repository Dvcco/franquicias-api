package com.prueba.tecnica.controller;

import com.prueba.tecnica.dto.NombreDto;
import com.prueba.tecnica.model.Franquicia;
import com.prueba.tecnica.service.FranquiciaServicio;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/v1/franquicias")
@RequiredArgsConstructor
@Tag(name = "Franquicias", description = "Gestion de franquicias")
public class FranquiciaControlador {

    private final FranquiciaServicio servicio;

    @Operation(summary = "Crear una franquicia")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Franquicia> crearFranquicia(@Valid @RequestBody NombreDto peticion) {
        return servicio.crearFranquicia(peticion.getNombre());
    }

    @Operation(summary = "Listar franquicias")
    @GetMapping
    public Flux<Franquicia> listarFranquicias() {
        return servicio.listarFranquicias();
    }

    @Operation(summary = "Consultar una franquicia")
    @GetMapping("/{franquiciaId}")
    public Mono<Franquicia> buscarFranquicia(@PathVariable String franquiciaId) {
        return servicio.buscarFranquicia(franquiciaId);
    }

    @Operation(summary = "Actualizar el nombre de una franquicia")
    @PatchMapping("/{franquiciaId}/nombre")
    public Mono<Franquicia> actualizarNombreFranquicia(@PathVariable String franquiciaId,
                                                       @Valid @RequestBody NombreDto peticion) {
        return servicio.actualizarNombreFranquicia(franquiciaId, peticion.getNombre());
    }
}
