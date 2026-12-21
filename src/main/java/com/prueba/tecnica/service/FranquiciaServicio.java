package com.prueba.tecnica.service;

import com.prueba.tecnica.model.Franquicia;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface FranquiciaServicio {

    Mono<Franquicia> crearFranquicia(String nombre);

    Flux<Franquicia> listarFranquicias();

    Mono<Franquicia> buscarFranquicia(String franquiciaId);

    Mono<Franquicia> actualizarNombreFranquicia(String franquiciaId, String nuevoNombre);
}
