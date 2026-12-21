package com.prueba.tecnica.controller;

import com.prueba.tecnica.model.Franquicia;
import com.prueba.tecnica.service.FranquiciaServicio;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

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
    void crearFranquicia_conNombreNumerico_devuelve400() {
        cliente.post().uri(BASE)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"nombre\":123}")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.detalles[0]").isEqualTo("nombre: tipo de dato invalido");
        verifyNoInteractions(servicio);
    }

    @Test
    void crearFranquicia_conCampoDesconocido_devuelve400() {
        cliente.post().uri(BASE)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"nombre\":\"Burger Co\",\"id\":\"f1\"}")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.detalles[0]").isEqualTo("id: campo no permitido");
        verifyNoInteractions(servicio);
    }

    @Test
    void crearFranquicia_conJsonMalFormado_devuelve400() {
        cliente.post().uri(BASE)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{nombre:")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.mensaje").isEqualTo("El cuerpo de la peticion es invalido o esta mal formado");
        verifyNoInteractions(servicio);
    }
}
