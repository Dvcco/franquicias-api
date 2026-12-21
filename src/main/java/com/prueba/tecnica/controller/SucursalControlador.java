package com.prueba.tecnica.controller;

import com.prueba.tecnica.dto.NombreDto;
import com.prueba.tecnica.model.Sucursal;
import com.prueba.tecnica.service.SucursalServicio;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/v1/franquicias/{franquiciaId}/sucursales")
@RequiredArgsConstructor
@Tag(name = "Sucursales", description = "Gestion de sucursales de una franquicia")
public class SucursalControlador {

    private final SucursalServicio servicio;

    @Operation(summary = "Agregar una sucursal a una franquicia")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Sucursal> agregarSucursal(@PathVariable String franquiciaId,
                                          @Valid @RequestBody NombreDto peticion) {
        return servicio.agregarSucursal(franquiciaId, peticion.getNombre());
    }

    @Operation(summary = "Actualizar el nombre de una sucursal")
    @PatchMapping("/{sucursalId}/nombre")
    public Mono<Sucursal> actualizarNombreSucursal(@PathVariable String franquiciaId,
                                                   @PathVariable String sucursalId,
                                                   @Valid @RequestBody NombreDto peticion) {
        return servicio.actualizarNombreSucursal(franquiciaId, sucursalId, peticion.getNombre());
    }
}
