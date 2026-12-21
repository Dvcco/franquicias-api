package com.prueba.tecnica.controller;

import com.prueba.tecnica.dto.NombreDto;
import com.prueba.tecnica.dto.ProductoDto;
import com.prueba.tecnica.dto.ProductoMayorStockDto;
import com.prueba.tecnica.dto.StockDto;
import com.prueba.tecnica.model.Producto;
import com.prueba.tecnica.service.ProductoServicio;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/v1/franquicias/{franquiciaId}")
@RequiredArgsConstructor
@Tag(name = "Productos", description = "Gestion de productos de una sucursal")
public class ProductoControlador {

    private static final String RUTA_PRODUCTOS = "/sucursales/{sucursalId}/productos";
    private static final String RUTA_PRODUCTO = RUTA_PRODUCTOS + "/{productoId}";

    private final ProductoServicio servicio;

    @Operation(summary = "Agregar un producto a una sucursal")
    @PostMapping(RUTA_PRODUCTOS)
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Producto> agregarProducto(@PathVariable String franquiciaId,
                                          @PathVariable String sucursalId,
                                          @Valid @RequestBody ProductoDto peticion) {
        return servicio.agregarProducto(franquiciaId, sucursalId, peticion.getNombre(), peticion.getStock());
    }

    @Operation(summary = "Eliminar un producto de una sucursal")
    @DeleteMapping(RUTA_PRODUCTO)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> eliminarProducto(@PathVariable String franquiciaId,
                                       @PathVariable String sucursalId,
                                       @PathVariable String productoId) {
        return servicio.eliminarProducto(franquiciaId, sucursalId, productoId);
    }

    @Operation(summary = "Modificar el stock de un producto")
    @PatchMapping(RUTA_PRODUCTO + "/stock")
    public Mono<Producto> actualizarStockProducto(@PathVariable String franquiciaId,
                                                  @PathVariable String sucursalId,
                                                  @PathVariable String productoId,
                                                  @Valid @RequestBody StockDto peticion) {
        return servicio.actualizarStockProducto(franquiciaId, sucursalId, productoId, peticion.getStock());
    }

    @Operation(summary = "Actualizar el nombre de un producto")
    @PatchMapping(RUTA_PRODUCTO + "/nombre")
    public Mono<Producto> actualizarNombreProducto(@PathVariable String franquiciaId,
                                                   @PathVariable String sucursalId,
                                                   @PathVariable String productoId,
                                                   @Valid @RequestBody NombreDto peticion) {
        return servicio.actualizarNombreProducto(franquiciaId, sucursalId, productoId, peticion.getNombre());
    }

    @Operation(summary = "Producto con mas stock por sucursal de una franquicia")
    @GetMapping("/productos/mayor-stock")
    public Flux<ProductoMayorStockDto> buscarProductoMayorStockPorSucursal(@PathVariable String franquiciaId) {
        return servicio.buscarProductoMayorStockPorSucursal(franquiciaId);
    }
}
