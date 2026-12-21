package com.prueba.tecnica.service.impl;

import com.prueba.tecnica.exception.ConflictoException;
import com.prueba.tecnica.exception.RecursoNoEncontradoException;
import com.prueba.tecnica.model.Franquicia;
import com.prueba.tecnica.repository.FranquiciaRepositorio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FranquiciaServicioImplTest {

    private static final String FRANQUICIA_ID = "f1";

    @Mock
    private FranquiciaRepositorio repositorio;

    private FranquiciaServicioImpl servicio;

    private Franquicia franquicia;

    @BeforeEach
    void setUp() {
        servicio = new FranquiciaServicioImpl(repositorio, new ModificadorFranquicia(repositorio));
        franquicia = new Franquicia("Burger Co");
        franquicia.setId(FRANQUICIA_ID);
    }

    @Test
    void crearFranquicia_recortaNombreYGuarda() {
        when(repositorio.existsByNombreIgnoreCase("Burger Co")).thenReturn(Mono.just(false));
        when(repositorio.save(any(Franquicia.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        StepVerifier.create(servicio.crearFranquicia("  Burger Co  "))
                .assertNext(guardada -> assertThat(guardada.getNombre()).isEqualTo("Burger Co"))
                .verifyComplete();
    }

    @Test
    void buscarFranquicia_inexistente_devuelveNoEncontrado() {
        when(repositorio.findById("x")).thenReturn(Mono.empty());

        StepVerifier.create(servicio.buscarFranquicia("x"))
                .expectError(RecursoNoEncontradoException.class)
                .verify();
    }

    @Test
    void actualizarNombreFranquicia_renombraLaFranquicia() {
        when(repositorio.existsByNombreIgnoreCaseAndIdNot("Pizza Co", FRANQUICIA_ID)).thenReturn(Mono.just(false));
        when(repositorio.findById(FRANQUICIA_ID)).thenReturn(Mono.just(franquicia));
        when(repositorio.save(any(Franquicia.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        StepVerifier.create(servicio.actualizarNombreFranquicia(FRANQUICIA_ID, "Pizza Co"))
                .assertNext(f -> assertThat(f.getNombre()).isEqualTo("Pizza Co"))
                .verifyComplete();
    }

    @Test
    void crearFranquicia_conNombreExistente_devuelveConflictoYNoGuarda() {
        when(repositorio.existsByNombreIgnoreCase("burger co")).thenReturn(Mono.just(true));

        StepVerifier.create(servicio.crearFranquicia(" burger co "))
                .expectError(ConflictoException.class)
                .verify();
        verify(repositorio, never()).save(any());
    }

    @Test
    void actualizarNombreFranquicia_conNombreDeOtra_devuelveConflictoYNoGuarda() {
        when(repositorio.existsByNombreIgnoreCaseAndIdNot("Pizza Co", FRANQUICIA_ID)).thenReturn(Mono.just(true));

        StepVerifier.create(servicio.actualizarNombreFranquicia(FRANQUICIA_ID, "Pizza Co"))
                .expectError(ConflictoException.class)
                .verify();
        verify(repositorio, never()).findById(FRANQUICIA_ID);
        verify(repositorio, never()).save(any());
    }
}
