package com.prueba.franquicias.repository;

import com.prueba.franquicias.domain.Franchise;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface FranchiseRepository extends ReactiveMongoRepository<Franchise, String> {
}
