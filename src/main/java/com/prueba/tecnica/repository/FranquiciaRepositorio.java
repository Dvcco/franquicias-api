package com.prueba.tecnica.repository;

import com.prueba.tecnica.model.Franquicia;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

public interface FranquiciaRepositorio extends ReactiveMongoRepository<Franquicia, String> {

    Mono<Boolean> existsByNombreIgnoreCase(String nombre);

    Mono<Boolean> existsByNombreIgnoreCaseAndIdNot(String nombre, String id);
}
