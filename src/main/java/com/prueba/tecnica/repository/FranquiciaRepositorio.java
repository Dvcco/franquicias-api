package com.prueba.tecnica.repository;

import com.prueba.tecnica.model.Franquicia;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface FranquiciaRepositorio extends ReactiveMongoRepository<Franquicia, String> {
}
