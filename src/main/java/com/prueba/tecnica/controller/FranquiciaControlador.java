package com.prueba.tecnica.controller;

import com.prueba.tecnica.dto.NombreDto;
import com.prueba.tecnica.dto.ProductoDto;
import com.prueba.tecnica.dto.ProductoMayorStockDto;
import com.prueba.tecnica.dto.StockDto;
import com.prueba.tecnica.model.Franquicia;
import com.prueba.tecnica.model.Producto;
import com.prueba.tecnica.model.Sucursal;
import com.prueba.tecnica.service.FranquiciaServicio;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@Tag(name = "Franquicias", description = "Gestion de franquicias, sucursales y productos")
public class FranquiciaControlador {

    private static final String RUTA_SUCURSAL = "/{franquiciaId}/sucursales/{sucursalId}";
    private static final String RUTA_PRODUCTO = RUTA_SUCURSAL + "/productos/{productoId}";

    private final FranquiciaServicio servicio;

    // ---------- Franquicias ----------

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

    // ---------- Sucursales ----------

    @Operation(summary = "Agregar una sucursal a una franquicia")
    @PostMapping("/{franquiciaId}/sucursales")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Sucursal> agregarSucursal(@PathVariable String franquiciaId,
                                          @Valid @RequestBody NombreDto peticion) {
        return servicio.agregarSucursal(franquiciaId, peticion.getNombre());
    }

    @Operation(summary = "Actualizar el nombre de una sucursal")
    @PatchMapping(RUTA_SUCURSAL + "/nombre")
    public Mono<Sucursal> actualizarNombreSucursal(@PathVariable String franquiciaId,
                                                   @PathVariable String sucursalId,
                                                   @Valid @RequestBody NombreDto peticion) {
        return servicio.actualizarNombreSucursal(franquiciaId, sucursalId, peticion.getNombre());
    }

    // ---------- Productos ----------

    @Operation(summary = "Agregar un producto a una sucursal")
    @PostMapping(RUTA_SUCURSAL + "/productos")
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
    @GetMapping("/{franquiciaId}/productos/mayor-stock")
    public Flux<ProductoMayorStockDto> buscarProductoMayorStockPorSucursal(@PathVariable String franquiciaId) {
        return servicio.buscarProductoMayorStockPorSucursal(franquiciaId);
    }
}
