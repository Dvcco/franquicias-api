package com.prueba.tecnica.service.impl;

import com.prueba.tecnica.dto.ProductoMayorStockDto;
import com.prueba.tecnica.exception.ConflictoException;
import com.prueba.tecnica.exception.RecursoNoEncontradoException;
import com.prueba.tecnica.model.Franquicia;
import com.prueba.tecnica.model.Producto;
import com.prueba.tecnica.model.Sucursal;
import com.prueba.tecnica.service.ProductoServicio;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Comparator;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductoServicioImpl implements ProductoServicio {

    private final ModificadorFranquicia modificador;

    @Override
    public Mono<Producto> agregarProducto(String franquiciaId, String sucursalId, String nombreProducto, Integer stock) {
        String nombre = nombreProducto.trim();
        String productoId = UUID.randomUUID().toString();
        return modificador.modificar(franquiciaId, franquicia -> {
                    Sucursal sucursal = modificador.buscarSucursal(franquicia, sucursalId);
                    validarNombreProductoDisponible(sucursal, nombre, null);
                    sucursal.getProductos().add(new Producto(productoId, nombre, stock));
                })
                .map(franquicia -> buscarProducto(franquicia, sucursalId, productoId));
    }

    @Override
    public Mono<Void> eliminarProducto(String franquiciaId, String sucursalId, String productoId) {
        return modificador.modificar(franquiciaId, franquicia -> {
                    Sucursal sucursal = modificador.buscarSucursal(franquicia, sucursalId);
                    sucursal.getProductos().remove(buscarProducto(sucursal, productoId));
                })
                .then();
    }

    @Override
    public Mono<Producto> actualizarStockProducto(String franquiciaId, String sucursalId, String productoId,
                                                  Integer stock) {
        return modificador.modificar(franquiciaId, franquicia ->
                        buscarProducto(franquicia, sucursalId, productoId).setStock(stock))
                .map(franquicia -> buscarProducto(franquicia, sucursalId, productoId));
    }

    @Override
    public Mono<Producto> actualizarNombreProducto(String franquiciaId, String sucursalId, String productoId,
                                                   String nuevoNombre) {
        String nombre = nuevoNombre.trim();
        return modificador.modificar(franquiciaId, franquicia -> {
                    Sucursal sucursal = modificador.buscarSucursal(franquicia, sucursalId);
                    Producto producto = buscarProducto(sucursal, productoId);
                    validarNombreProductoDisponible(sucursal, nombre, productoId);
                    producto.setNombre(nombre);
                })
                .map(franquicia -> buscarProducto(franquicia, sucursalId, productoId));
    }

    @Override
    public Flux<ProductoMayorStockDto> buscarProductoMayorStockPorSucursal(String franquiciaId) {
        return modificador.buscar(franquiciaId)
                .flatMapIterable(Franquicia::getSucursales)
                .flatMap(sucursal -> Mono.justOrEmpty(productoConMayorStock(sucursal))
                        .map(producto -> aProductoMayorStockDto(sucursal, producto)));
    }

    private Producto buscarProducto(Franquicia franquicia, String sucursalId, String productoId) {
        return buscarProducto(modificador.buscarSucursal(franquicia, sucursalId), productoId);
    }

    private Producto buscarProducto(Sucursal sucursal, String productoId) {
        return sucursal.getProductos().stream()
                .filter(p -> p.getId().equals(productoId))
                .findFirst()
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Producto " + productoId + " no encontrado en la sucursal " + sucursal.getId()));
    }

    private void validarNombreProductoDisponible(Sucursal sucursal, String nombre, String productoIdExcluido) {
        boolean ocupado = sucursal.getProductos().stream()
                .filter(p -> !p.getId().equals(productoIdExcluido))
                .anyMatch(p -> p.getNombre().equalsIgnoreCase(nombre));
        if (ocupado) {
            throw new ConflictoException("Ya existe un producto llamado '" + nombre + "' en la sucursal");
        }
    }

    private Optional<Producto> productoConMayorStock(Sucursal sucursal) {
        return sucursal.getProductos().stream().max(Comparator.comparingInt(Producto::getStock));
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
