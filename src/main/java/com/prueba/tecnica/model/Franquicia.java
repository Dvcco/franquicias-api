package com.prueba.tecnica.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.prueba.tecnica.exception.ConflictoException;
import com.prueba.tecnica.exception.RecursoNoEncontradoException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Raiz del agregado: una franquicia con sus sucursales y productos embebidos.
 * Al ser un unico documento, cada modificacion es atomica en MongoDB y el campo
 * {@code version} protege contra actualizaciones concurrentes (bloqueo optimista).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "franquicias")
public class Franquicia {

    @Id
    private String id;

    @Indexed(unique = true)
    private String nombre;

    private List<Sucursal> sucursales = new ArrayList<>();

    @Version
    @JsonIgnore
    private Long version;

    public Franquicia(String nombre) {
        this.nombre = nombre;
    }

    public Sucursal agregarSucursal(String nombreSucursal) {
        validarNombreSucursalDisponible(nombreSucursal, null);
        Sucursal sucursal = new Sucursal(UUID.randomUUID().toString(), nombreSucursal);
        sucursales.add(sucursal);
        return sucursal;
    }

    public Sucursal buscarSucursal(String sucursalId) {
        return sucursales.stream()
                .filter(s -> s.getId().equals(sucursalId))
                .findFirst()
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Sucursal " + sucursalId + " no encontrada en la franquicia " + id));
    }

    public Sucursal renombrarSucursal(String sucursalId, String nuevoNombre) {
        Sucursal sucursal = buscarSucursal(sucursalId);
        validarNombreSucursalDisponible(nuevoNombre, sucursalId);
        sucursal.setNombre(nuevoNombre);
        return sucursal;
    }

    private void validarNombreSucursalDisponible(String nombreSucursal, String sucursalIdExcluida) {
        boolean ocupado = sucursales.stream()
                .filter(s -> !s.getId().equals(sucursalIdExcluida))
                .anyMatch(s -> s.getNombre().equalsIgnoreCase(nombreSucursal));
        if (ocupado) {
            throw new ConflictoException("Ya existe una sucursal llamada '" + nombreSucursal + "' en la franquicia");
        }
    }
}
