package com.prueba.tecnica.service.impl;

import com.prueba.tecnica.dto.ProductoMayorStockDto;
import com.prueba.tecnica.exception.RecursoNoEncontradoException;
import com.prueba.tecnica.model.Franquicia;
import com.prueba.tecnica.model.Producto;
import com.prueba.tecnica.model.Sucursal;
import com.prueba.tecnica.repository.FranquiciaRepositorio;
import com.prueba.tecnica.service.FranquiciaServicio;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class FranquiciaServicioImpl implements FranquiciaServicio {

    /** Reintentos ante escrituras concurrentes sobre la misma franquicia. */
    static final int MAX_REINTENTOS = 3;

    private final FranquiciaRepositorio repositorio;

    // ---------- Franquicias ----------

    @Override
    public Mono<Franquicia> crearFranquicia(String nombre) {
        return repositorio.save(new Franquicia(nombre.trim()));
    }

    @Override
    public Flux<Franquicia> listarFranquicias() {
        return repositorio.findAll();
    }

    @Override
    public Mono<Franquicia> buscarFranquicia(String franquiciaId) {
        return repositorio.findById(franquiciaId)
                .switchIfEmpty(Mono.error(() ->
                        new RecursoNoEncontradoException("Franquicia " + franquiciaId + " no encontrada")));
    }

    @Override
    public Mono<Franquicia> actualizarNombreFranquicia(String franquiciaId, String nuevoNombre) {
        return modificar(franquiciaId, franquicia -> {
            franquicia.setNombre(nuevoNombre.trim());
            return franquicia;
        });
    }

    // ---------- Sucursales ----------

    @Override
    public Mono<Sucursal> agregarSucursal(String franquiciaId, String nombreSucursal) {
        return modificar(franquiciaId, franquicia -> franquicia.agregarSucursal(nombreSucursal.trim()));
    }

    @Override
    public Mono<Sucursal> actualizarNombreSucursal(String franquiciaId, String sucursalId, String nuevoNombre) {
        return modificar(franquiciaId, franquicia -> franquicia.renombrarSucursal(sucursalId, nuevoNombre.trim()));
    }

    // ---------- Productos ----------

    @Override
    public Mono<Producto> agregarProducto(String franquiciaId, String sucursalId, String nombreProducto, int stock) {
        return modificar(franquiciaId, franquicia ->
                franquicia.buscarSucursal(sucursalId).agregarProducto(nombreProducto.trim(), stock));
    }

    @Override
    public Mono<Void> eliminarProducto(String franquiciaId, String sucursalId, String productoId) {
        return modificar(franquiciaId, franquicia -> {
            franquicia.buscarSucursal(sucursalId).eliminarProducto(productoId);
            return franquicia;
        }).then();
    }

    @Override
    public Mono<Producto> actualizarStockProducto(String franquiciaId, String sucursalId, String productoId,
                                                  int stock) {
        return modificar(franquiciaId, franquicia ->
                franquicia.buscarSucursal(sucursalId).actualizarStockProducto(productoId, stock));
    }

    @Override
    public Mono<Producto> actualizarNombreProducto(String franquiciaId, String sucursalId, String productoId,
                                                   String nuevoNombre) {
        return modificar(franquiciaId, franquicia ->
                franquicia.buscarSucursal(sucursalId).renombrarProducto(productoId, nuevoNombre.trim()));
    }

    @Override
    public Flux<ProductoMayorStockDto> buscarProductoMayorStockPorSucursal(String franquiciaId) {
        return buscarFranquicia(franquiciaId)
                .flatMapIterable(Franquicia::getSucursales)
                .flatMap(sucursal -> Mono.justOrEmpty(sucursal.productoConMayorStock())
                        .map(producto -> aProductoMayorStockDto(sucursal, producto)));
    }

    // ---------- Soporte ----------

    /**
     * Lee la franquicia, aplica la modificacion y la guarda. Si otra peticion modifico
     * el documento entre la lectura y la escritura (bloqueo optimista), se reintenta todo el ciclo.
     */
    private <T> Mono<T> modificar(String franquiciaId, Function<Franquicia, T> modificacion) {
        return Mono.defer(() -> buscarFranquicia(franquiciaId)
                        .flatMap(franquicia -> {
                            T resultado = modificacion.apply(franquicia);
                            return repositorio.save(franquicia).thenReturn(resultado);
                        }))
                .retryWhen(Retry.max(MAX_REINTENTOS)
                        .filter(OptimisticLockingFailureException.class::isInstance)
                        .onRetryExhaustedThrow((spec, senal) -> senal.failure()));
    }

    private static ProductoMayorStockDto aProductoMayorStockDto(Sucursal sucursal, Producto producto) {
        return ProductoMayorStockDto.builder()
                .sucursalId(sucursal.getId())
                .sucursalNombre(sucursal.getNombre())
                .productoId(producto.getId())
                .productoNombre(producto.getNombre())
                .stock(producto.getStock())
                .build();
    }
}
