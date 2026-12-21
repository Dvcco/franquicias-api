package com.prueba.tecnica.service.impl;

import com.prueba.tecnica.exception.RecursoNoEncontradoException;
import com.prueba.tecnica.model.Franquicia;
import com.prueba.tecnica.model.Sucursal;
import com.prueba.tecnica.repository.FranquiciaRepositorio;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.util.function.Consumer;


@Component
@RequiredArgsConstructor
public class ModificadorFranquicia {

    static final int MAX_REINTENTOS = 3;

    private final FranquiciaRepositorio repositorio;

    public Mono<Franquicia> buscar(String franquiciaId) {
        return repositorio.findById(franquiciaId)
                .switchIfEmpty(Mono.error(() ->
                        new RecursoNoEncontradoException("Franquicia " + franquiciaId + " no encontrada")));
    }

    public Mono<Franquicia> modificar(String franquiciaId, Consumer<Franquicia> modificacion) {
        return Mono.defer(() -> buscar(franquiciaId)
                        .flatMap(franquicia -> {
                            modificacion.accept(franquicia);
                            return repositorio.save(franquicia);
                        }))
                .retryWhen(Retry.max(MAX_REINTENTOS)
                        .filter(OptimisticLockingFailureException.class::isInstance)
                        .onRetryExhaustedThrow((spec, senal) -> senal.failure()));
    }

    public Sucursal buscarSucursal(Franquicia franquicia, String sucursalId) {
        return franquicia.getSucursales().stream()
                .filter(s -> s.getId().equals(sucursalId))
                .findFirst()
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Sucursal " + sucursalId + " no encontrada en la franquicia " + franquicia.getId()));
    }
}
