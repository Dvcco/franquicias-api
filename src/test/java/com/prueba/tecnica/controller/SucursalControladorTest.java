package com.prueba.tecnica.controller;

import com.prueba.tecnica.exception.RecursoNoEncontradoException;
import com.prueba.tecnica.model.Sucursal;
import com.prueba.tecnica.service.SucursalServicio;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@WebFluxTest(SucursalControlador.class)
class SucursalControladorTest {

    private static final String BASE = "/api/v1/franquicias";

    @Autowired
    private WebTestClient cliente;

    @MockBean
    private SucursalServicio servicio;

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
    void actualizarNombreSucursal_devuelve200() {
        when(servicio.actualizarNombreSucursal("f1", "s1", "Norte"))
                .thenReturn(Mono.just(new Sucursal("s1", "Norte")));

        cliente.patch().uri(BASE + "/f1/sucursales/s1/nombre")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"nombre\":\"Norte\"}")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.nombre").isEqualTo("Norte");
    }
}
