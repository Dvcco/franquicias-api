package com.prueba.tecnica.service.impl;

import com.prueba.tecnica.model.Franquicia;
import com.prueba.tecnica.repository.FranquiciaRepositorio;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.OptimisticLockingFailureException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ModificadorFranquiciaTest {

    private static final String FRANQUICIA_ID = "f1";

    @Mock
    private FranquiciaRepositorio repositorio;

    @InjectMocks
    private ModificadorFranquicia modificador;

    @Test
    void modificar_reintentaAnteConflictoDeConcurrencia() {
        Franquicia franquicia = new Franquicia("Burger Co");
        franquicia.setId(FRANQUICIA_ID);
        when(repositorio.findById(FRANQUICIA_ID)).thenReturn(Mono.just(franquicia));
        AtomicInteger intentos = new AtomicInteger();
        when(repositorio.save(any(Franquicia.class))).thenAnswer(inv -> Mono.defer(() ->
                intentos.incrementAndGet() == 1
                        ? Mono.error(new OptimisticLockingFailureException("conflicto"))
                        : Mono.just(inv.<Franquicia>getArgument(0))));

        StepVerifier.create(modificador.modificar(FRANQUICIA_ID, f -> f.setNombre("Pizza Co")))
                .assertNext(f -> assertThat(f.getNombre()).isEqualTo("Pizza Co"))
                .verifyComplete();
        verify(repositorio, times(2)).findById(FRANQUICIA_ID);
    }
}
