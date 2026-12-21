package com.prueba.tecnica.model;

import com.prueba.tecnica.exception.ConflictoException;
import com.prueba.tecnica.exception.RecursoNoEncontradoException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Sucursal de una franquicia. Se almacena embebida dentro del documento de la franquicia.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Sucursal {

    private String id;
    private String nombre;
    private List<Producto> productos = new ArrayList<>();

    public Sucursal(String id, String nombre) {
        this(id, nombre, new ArrayList<>());
    }

    public Producto agregarProducto(String nombreProducto, int stock) {
        validarNombreProductoDisponible(nombreProducto, null);
        Producto producto = new Producto(UUID.randomUUID().toString(), nombreProducto, stock);
        productos.add(producto);
        return producto;
    }

    public Producto buscarProducto(String productoId) {
        return productos.stream()
                .filter(p -> p.getId().equals(productoId))
                .findFirst()
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Producto " + productoId + " no encontrado en la sucursal " + id));
    }

    public void eliminarProducto(String productoId) {
        productos.remove(buscarProducto(productoId));
    }

    public Producto renombrarProducto(String productoId, String nuevoNombre) {
        Producto producto = buscarProducto(productoId);
        validarNombreProductoDisponible(nuevoNombre, productoId);
        producto.setNombre(nuevoNombre);
        return producto;
    }

    public Producto actualizarStockProducto(String productoId, int stock) {
        Producto producto = buscarProducto(productoId);
        producto.setStock(stock);
        return producto;
    }

    /** Producto con mayor stock de la sucursal (vacio si no tiene productos). */
    public Optional<Producto> productoConMayorStock() {
        return productos.stream().max(Comparator.comparingInt(Producto::getStock));
    }

    private void validarNombreProductoDisponible(String nombreProducto, String productoIdExcluido) {
        boolean ocupado = productos.stream()
                .filter(p -> !p.getId().equals(productoIdExcluido))
                .anyMatch(p -> p.getNombre().equalsIgnoreCase(nombreProducto));
        if (ocupado) {
            throw new ConflictoException("Ya existe un producto llamado '" + nombreProducto + "' en la sucursal");
        }
    }
}
