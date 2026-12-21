package com.prueba.tecnica.service.impl;

import com.prueba.tecnica.exception.ConflictoException;
import com.prueba.tecnica.model.Franquicia;
import com.prueba.tecnica.model.Sucursal;
import com.prueba.tecnica.service.SucursalServicio;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SucursalServicioImpl implements SucursalServicio {

    private final ModificadorFranquicia modificador;

    @Override
    public Mono<Sucursal> agregarSucursal(String franquiciaId, String nombreSucursal) {
        String nombre = nombreSucursal.trim();
        String sucursalId = UUID.randomUUID().toString();
        return modificador.modificar(franquiciaId, franquicia -> {
                    validarNombreSucursalDisponible(franquicia, nombre, null);
                    franquicia.getSucursales().add(new Sucursal(sucursalId, nombre));
                })
                .map(franquicia -> modificador.buscarSucursal(franquicia, sucursalId));
    }

    @Override
    public Mono<Sucursal> actualizarNombreSucursal(String franquiciaId, String sucursalId, String nuevoNombre) {
        String nombre = nuevoNombre.trim();
        return modificador.modificar(franquiciaId, franquicia -> {
                    Sucursal sucursal = modificador.buscarSucursal(franquicia, sucursalId);
                    validarNombreSucursalDisponible(franquicia, nombre, sucursalId);
                    sucursal.setNombre(nombre);
                })
                .map(franquicia -> modificador.buscarSucursal(franquicia, sucursalId));
    }

    private void validarNombreSucursalDisponible(Franquicia franquicia, String nombre, String sucursalIdExcluida) {
        boolean ocupado = franquicia.getSucursales().stream()
                .filter(s -> !s.getId().equals(sucursalIdExcluida))
                .anyMatch(s -> s.getNombre().equalsIgnoreCase(nombre));
        if (ocupado) {
            throw new ConflictoException("Ya existe una sucursal llamada '" + nombre + "' en la franquicia");
        }
    }
}
