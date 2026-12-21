package com.prueba.tecnica.service;

import com.prueba.tecnica.dto.ProductoMayorStockDto;
import com.prueba.tecnica.model.Franquicia;
import com.prueba.tecnica.model.Producto;
import com.prueba.tecnica.model.Sucursal;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Casos de uso para la gestion de franquicias, sucursales y productos.
 */
public interface FranquiciaServicio {

    Mono<Franquicia> crearFranquicia(String nombre);

    Flux<Franquicia> listarFranquicias();

    Mono<Franquicia> buscarFranquicia(String franquiciaId);

    Mono<Franquicia> actualizarNombreFranquicia(String franquiciaId, String nuevoNombre);

    Mono<Sucursal> agregarSucursal(String franquiciaId, String nombreSucursal);

    Mono<Sucursal> actualizarNombreSucursal(String franquiciaId, String sucursalId, String nuevoNombre);

    Mono<Producto> agregarProducto(String franquiciaId, String sucursalId, String nombreProducto, int stock);

    Mono<Void> eliminarProducto(String franquiciaId, String sucursalId, String productoId);

    Mono<Producto> actualizarStockProducto(String franquiciaId, String sucursalId, String productoId, int stock);

    Mono<Producto> actualizarNombreProducto(String franquiciaId, String sucursalId, String productoId,
                                            String nuevoNombre);

    /**
     * Para una franquicia, devuelve el producto con mas stock de cada sucursal.
     * Las sucursales sin productos no aparecen en el resultado.
     */
    Flux<ProductoMayorStockDto> buscarProductoMayorStockPorSucursal(String franquiciaId);
}
