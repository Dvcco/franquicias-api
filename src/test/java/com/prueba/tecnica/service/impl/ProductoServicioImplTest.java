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
class ProductoServicioImplTest {

    private static final String FRANQUICIA_ID = "f1";

    @Mock
    private FranquiciaRepositorio repositorio;

    private ProductoServicioImpl servicio;

    private Franquicia franquicia;

    @BeforeEach
    void setUp() {
        servicio = new ProductoServicioImpl(new ModificadorFranquicia(repositorio));
        franquicia = new Franquicia("Burger Co");
        franquicia.setId(FRANQUICIA_ID);
        when(repositorio.findById(FRANQUICIA_ID)).thenReturn(Mono.just(franquicia));
    }

    @Test
    void agregarProducto_aSucursalInexistente_devuelveNoEncontrado() {
        StepVerifier.create(servicio.agregarProducto(FRANQUICIA_ID, "nope", "Papas", 10))
                .expectError(RecursoNoEncontradoException.class)
                .verify();
    }

    @Test
    void agregarProducto_conNombreDuplicado_devuelveConflictoYNoGuarda() {
        Sucursal sucursal = new Sucursal("s1", "Centro");
        sucursal.getProductos().add(new Producto("p1", "Papas", 10));
        franquicia.getSucursales().add(sucursal);

        StepVerifier.create(servicio.agregarProducto(FRANQUICIA_ID, "s1", " papas ", 5))
                .expectError(ConflictoException.class)
                .verify();
        verify(repositorio, never()).save(any());
    }

    @Test
    void eliminarProducto_inexistente_devuelveNoEncontrado() {
        franquicia.getSucursales().add(new Sucursal("s1", "Centro"));

        StepVerifier.create(servicio.eliminarProducto(FRANQUICIA_ID, "s1", "nope"))
                .expectError(RecursoNoEncontradoException.class)
                .verify();
    }

    @Test
    void agregarProducto_actualizarStock_renombrar_yEliminar() {
        Sucursal sucursal = new Sucursal("s1", "Centro");
        franquicia.getSucursales().add(sucursal);
        when(repositorio.save(any(Franquicia.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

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
    void buscarProductoMayorStock_devuelveElMayorPorSucursalYOmiteSucursalesVacias() {
        Sucursal centro = new Sucursal("s1", "Centro");
        centro.getProductos().add(new Producto("p1", "Papas", 10));
        centro.getProductos().add(new Producto("p2", "Gaseosa", 40));
        Sucursal norte = new Sucursal("s2", "Norte");
        norte.getProductos().add(new Producto("p3", "Helado", 7));
        franquicia.getSucursales().add(centro);
        franquicia.getSucursales().add(norte);
        franquicia.getSucursales().add(new Sucursal("s3", "Sin productos"));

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
}
