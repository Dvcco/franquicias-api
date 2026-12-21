package com.prueba.tecnica.service;

import com.prueba.tecnica.dto.ProductoMayorStockDto;
import com.prueba.tecnica.model.Producto;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductoServicio {

    Mono<Producto> agregarProducto(String franquiciaId, String sucursalId, String nombreProducto, Integer stock);

    Mono<Void> eliminarProducto(String franquiciaId, String sucursalId, String productoId);

    Mono<Producto> actualizarStockProducto(String franquiciaId, String sucursalId, String productoId, Integer stock);

    Mono<Producto> actualizarNombreProducto(String franquiciaId, String sucursalId, String productoId,
                                            String nuevoNombre);

    Flux<ProductoMayorStockDto> buscarProductoMayorStockPorSucursal(String franquiciaId);
}
