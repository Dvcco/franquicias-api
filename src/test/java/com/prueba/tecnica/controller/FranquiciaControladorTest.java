package com.prueba.tecnica.controller;

import com.prueba.tecnica.dto.ProductoMayorStockDto;
import com.prueba.tecnica.exception.RecursoNoEncontradoException;
import com.prueba.tecnica.model.Franquicia;
import com.prueba.tecnica.model.Producto;
import com.prueba.tecnica.model.Sucursal;
import com.prueba.tecnica.service.FranquiciaServicio;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@WebFluxTest(FranquiciaControlador.class)
class FranquiciaControladorTest {

    private static final String BASE = "/api/v1/franquicias";

    @Autowired
    private WebTestClient cliente;

    @MockBean
    private FranquiciaServicio servicio;

    @Test
    void crearFranquicia_devuelve201() {
        Franquicia franquicia = new Franquicia("Burger Co");
        franquicia.setId("f1");
        when(servicio.crearFranquicia("Burger Co")).thenReturn(Mono.just(franquicia));

        cliente.post().uri(BASE)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"nombre\":\"Burger Co\"}")
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo("f1")
                .jsonPath("$.nombre").isEqualTo("Burger Co")
                .jsonPath("$.version").doesNotExist();
    }

    @Test
    void crearFranquicia_conNombreVacio_devuelve400() {
        cliente.post().uri(BASE)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"nombre\":\"  \"}")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.detalles[0]").isEqualTo("nombre: El nombre es obligatorio");
        verifyNoInteractions(servicio);
    }

    @Test
    void agregarSucursal_aFranquiciaInexistente_devuelve404() {
        when(servicio.agregarSucursal(eq("nope"), anyString()))
                .thenReturn(Mono.error(new RecursoNoEncontradoException("Franquicia nope no encontrada")));

        cliente.post().uri(BASE + "/nope/sucursales")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"nombre\":\"Centro\"}")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.mensaje").isEqualTo("Franquicia nope no encontrada");
    }

    @Test
    void agregarSucursal_devuelve201() {
        when(servicio.agregarSucursal("f1", "Centro")).thenReturn(Mono.just(new Sucursal("s1", "Centro")));

        cliente.post().uri(BASE + "/f1/sucursales")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"nombre\":\"Centro\"}")
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo("s1")
                .jsonPath("$.productos").isEmpty();
    }

    @Test
    void agregarProducto_conStockNegativo_devuelve400() {
        cliente.post().uri(BASE + "/f1/sucursales/s1/productos")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"nombre\":\"Papas\",\"stock\":-1}")
                .exchange()
                .expectStatus().isBadRequest();
        verifyNoInteractions(servicio);
    }

    @Test
    void actualizarStock_devuelve200() {
        when(servicio.actualizarStockProducto("f1", "s1", "p1", 30))
                .thenReturn(Mono.just(new Producto("p1", "Papas", 30)));

        cliente.patch().uri(BASE + "/f1/sucursales/s1/productos/p1/stock")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"stock\":30}")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.stock").isEqualTo(30);
    }

    @Test
    void eliminarProducto_devuelve204() {
        when(servicio.eliminarProducto("f1", "s1", "p1")).thenReturn(Mono.empty());

        cliente.delete().uri(BASE + "/f1/sucursales/s1/productos/p1")
                .exchange()
                .expectStatus().isNoContent();
    }

    @Test
    void productoMayorStock_devuelveListadoConSucursal() {
        when(servicio.buscarProductoMayorStockPorSucursal("f1")).thenReturn(Flux.just(
                new ProductoMayorStockDto("s1", "Centro", "p1", "Gaseosa", 40)));

        cliente.get().uri(BASE + "/f1/productos/mayor-stock")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].sucursalNombre").isEqualTo("Centro")
                .jsonPath("$[0].productoNombre").isEqualTo("Gaseosa")
                .jsonPath("$[0].stock").isEqualTo(40);
    }
}
