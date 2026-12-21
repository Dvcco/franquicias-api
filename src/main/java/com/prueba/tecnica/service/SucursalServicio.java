package com.prueba.tecnica.service;

import com.prueba.tecnica.model.Sucursal;
import reactor.core.publisher.Mono;

public interface SucursalServicio {

    Mono<Sucursal> agregarSucursal(String franquiciaId, String nombreSucursal);

    Mono<Sucursal> actualizarNombreSucursal(String franquiciaId, String sucursalId, String nuevoNombre);
}
