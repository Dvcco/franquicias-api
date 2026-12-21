package com.prueba.tecnica.service.impl;

import com.prueba.tecnica.exception.ConflictoException;
import com.prueba.tecnica.model.Franquicia;
import com.prueba.tecnica.model.Sucursal;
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
class SucursalServicioImplTest {

    private static final String FRANQUICIA_ID = "f1";

    @Mock
    private FranquiciaRepositorio repositorio;

    private SucursalServicioImpl servicio;

    private Franquicia franquicia;

    @BeforeEach
    void setUp() {
        servicio = new SucursalServicioImpl(new ModificadorFranquicia(repositorio));
        franquicia = new Franquicia("Burger Co");
        franquicia.setId(FRANQUICIA_ID);
        when(repositorio.findById(FRANQUICIA_ID)).thenReturn(Mono.just(franquicia));
    }

    private void dadoQueGuardarDevuelveElArgumento() {
        when(repositorio.save(any(Franquicia.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));
    }

    @Test
    void agregarSucursal_agregaLaSucursalALaFranquicia() {
        dadoQueGuardarDevuelveElArgumento();

        StepVerifier.create(servicio.agregarSucursal(FRANQUICIA_ID, "Centro"))
                .assertNext(sucursal -> {
                    assertThat(sucursal.getId()).isNotBlank();
                    assertThat(sucursal.getNombre()).isEqualTo("Centro");
                })
                .verifyComplete();
        assertThat(franquicia.getSucursales()).hasSize(1);
    }

    @Test
    void agregarSucursal_conNombreDuplicado_devuelveConflictoYNoGuarda() {
        franquicia.getSucursales().add(new Sucursal("s1", "Centro"));

        StepVerifier.create(servicio.agregarSucursal(FRANQUICIA_ID, "centro"))
                .expectError(ConflictoException.class)
                .verify();
        verify(repositorio, never()).save(any());
    }

    @Test
    void actualizarNombreSucursal_renombraLaSucursal() {
        Sucursal sucursal = new Sucursal("s1", "Centro");
        franquicia.getSucursales().add(sucursal);
        dadoQueGuardarDevuelveElArgumento();

        StepVerifier.create(servicio.actualizarNombreSucursal(FRANQUICIA_ID, sucursal.getId(), "Norte"))
                .assertNext(s -> assertThat(s.getNombre()).isEqualTo("Norte"))
                .verifyComplete();
    }

    @Test
    void actualizarNombreSucursal_conNombreDeOtraSucursal_devuelveConflicto() {
        franquicia.getSucursales().add(new Sucursal("s1", "Centro"));
        franquicia.getSucursales().add(new Sucursal("s2", "Norte"));

        StepVerifier.create(servicio.actualizarNombreSucursal(FRANQUICIA_ID, "s2", "CENTRO"))
                .expectError(ConflictoException.class)
                .verify();
        verify(repositorio, never()).save(any());
    }

    @Test
    void actualizarNombreSucursal_conSuMismoNombre_esPermitido() {
        franquicia.getSucursales().add(new Sucursal("s1", "Centro"));
        dadoQueGuardarDevuelveElArgumento();

        StepVerifier.create(servicio.actualizarNombreSucursal(FRANQUICIA_ID, "s1", "centro"))
                .assertNext(s -> assertThat(s.getNombre()).isEqualTo("centro"))
                .verifyComplete();
    }
}
