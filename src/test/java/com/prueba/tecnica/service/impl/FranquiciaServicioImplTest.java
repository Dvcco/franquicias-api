package com.prueba.tecnica.service.impl;

import com.prueba.tecnica.exception.ConflictoException;
import com.prueba.tecnica.exception.RecursoNoEncontradoException;
import com.prueba.tecnica.model.Franquicia;
import com.prueba.tecnica.model.Producto;
import com.prueba.tecnica.model.Sucursal;
import com.prueba.tecnica.repository.FranquiciaRepositorio;
import org.junit.jupiter.api.BeforeEach;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FranquiciaServicioImplTest {

    private static final String FRANQUICIA_ID = "f1";

    @Mock
    private FranquiciaRepositorio repositorio;

    @InjectMocks
    private FranquiciaServicioImpl servicio;

    private Franquicia franquicia;

    @BeforeEach
    void setUp() {
        franquicia = new Franquicia("Burger Co");
        franquicia.setId(FRANQUICIA_ID);
    }

    private void dadoQueExisteLaFranquicia() {
        when(repositorio.findById(FRANQUICIA_ID)).thenReturn(Mono.just(franquicia));
    }

    private void dadoQueGuardarDevuelveElArgumento() {
        when(repositorio.save(any(Franquicia.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));
    }

    @Test
    void crearFranquicia_recortaNombreYGuarda() {
        dadoQueGuardarDevuelveElArgumento();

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
    void agregarSucursal_agregaLaSucursalALaFranquicia() {
        dadoQueExisteLaFranquicia();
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
        franquicia.agregarSucursal("Centro");
        dadoQueExisteLaFranquicia();

        StepVerifier.create(servicio.agregarSucursal(FRANQUICIA_ID, "centro"))
                .expectError(ConflictoException.class)
                .verify();
        verify(repositorio, never()).save(any());
    }

    @Test
    void agregarProducto_aSucursalInexistente_devuelveNoEncontrado() {
        dadoQueExisteLaFranquicia();

        StepVerifier.create(servicio.agregarProducto(FRANQUICIA_ID, "nope", "Papas", 10))
                .expectError(RecursoNoEncontradoException.class)
                .verify();
    }

    @Test
    void agregarProducto_actualizarStock_renombrar_yEliminar() {
        Sucursal sucursal = franquicia.agregarSucursal("Centro");
        dadoQueExisteLaFranquicia();
        dadoQueGuardarDevuelveElArgumento();

        Producto producto = servicio.agregarProducto(FRANQUICIA_ID, sucursal.getId(), "Papas", 10).block();
        assertThat(producto).isNotNull();

        StepVerifier.create(servicio.actualizarStockProducto(FRANQUICIA_ID, sucursal.getId(), producto.getId(), 25))
                .assertNext(p -> assertThat(p.getStock()).isEqualTo(25))
                .verifyComplete();

        StepVerifier.create(servicio.actualizarNombreProducto(FRANQUICIA_ID, sucursal.getId(), producto.getId(),
                        "Papas XL"))
                .assertNext(p -> assertThat(p.getNombre()).isEqualTo("Papas XL"))
                .verifyComplete();

        StepVerifier.create(servicio.eliminarProducto(FRANQUICIA_ID, sucursal.getId(), producto.getId()))
                .verifyComplete();
        assertThat(sucursal.getProductos()).isEmpty();
    }

    @Test
    void actualizarNombreSucursal_renombraLaSucursal() {
        Sucursal sucursal = franquicia.agregarSucursal("Centro");
        dadoQueExisteLaFranquicia();
        dadoQueGuardarDevuelveElArgumento();

        StepVerifier.create(servicio.actualizarNombreSucursal(FRANQUICIA_ID, sucursal.getId(), "Norte"))
                .assertNext(s -> assertThat(s.getNombre()).isEqualTo("Norte"))
                .verifyComplete();
    }

    @Test
    void actualizarNombreFranquicia_renombraLaFranquicia() {
        dadoQueExisteLaFranquicia();
        dadoQueGuardarDevuelveElArgumento();

        StepVerifier.create(servicio.actualizarNombreFranquicia(FRANQUICIA_ID, "Pizza Co"))
                .assertNext(f -> assertThat(f.getNombre()).isEqualTo("Pizza Co"))
                .verifyComplete();
    }

    @Test
    void buscarProductoMayorStock_devuelveElMayorPorSucursalYOmiteSucursalesVacias() {
        Sucursal centro = franquicia.agregarSucursal("Centro");
        centro.agregarProducto("Papas", 10);
        centro.agregarProducto("Gaseosa", 40);
        Sucursal norte = franquicia.agregarSucursal("Norte");
        norte.agregarProducto("Helado", 7);
        franquicia.agregarSucursal("Sin productos");
        dadoQueExisteLaFranquicia();

        StepVerifier.create(servicio.buscarProductoMayorStockPorSucursal(FRANQUICIA_ID).collectList())
                .assertNext(resultado -> {
                    assertThat(resultado).hasSize(2);
                    assertThat(resultado.get(0).getSucursalNombre()).isEqualTo("Centro");
                    assertThat(resultado.get(0).getProductoNombre()).isEqualTo("Gaseosa");
                    assertThat(resultado.get(0).getStock()).isEqualTo(40);
                    assertThat(resultado.get(1).getSucursalNombre()).isEqualTo("Norte");
                    assertThat(resultado.get(1).getProductoNombre()).isEqualTo("Helado");
                })
                .verifyComplete();
    }

    @Test
    void modificar_reintentaAnteConflictoDeConcurrencia() {
        dadoQueExisteLaFranquicia();
        AtomicInteger intentos = new AtomicInteger();
        when(repositorio.save(any(Franquicia.class))).thenAnswer(inv -> Mono.defer(() ->
                intentos.incrementAndGet() == 1
                        ? Mono.error(new OptimisticLockingFailureException("conflicto"))
                        : Mono.just(inv.<Franquicia>getArgument(0))));

        StepVerifier.create(servicio.actualizarNombreFranquicia(FRANQUICIA_ID, "Pizza Co"))
                .assertNext(f -> assertThat(f.getNombre()).isEqualTo("Pizza Co"))
                .verifyComplete();
        verify(repositorio, times(2)).findById(FRANQUICIA_ID);
    }
}
