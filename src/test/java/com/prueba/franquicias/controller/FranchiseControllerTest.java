package com.prueba.franquicias.controller;

import com.prueba.franquicias.domain.Branch;
import com.prueba.franquicias.domain.Franchise;
import com.prueba.franquicias.domain.Product;
import com.prueba.franquicias.dto.TopStockProductResponse;
import com.prueba.franquicias.exception.ResourceNotFoundException;
import com.prueba.franquicias.service.FranchiseService;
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

@WebFluxTest(FranchiseController.class)
class FranchiseControllerTest {

    private static final String BASE = "/api/v1/franchises";

    @Autowired
    private WebTestClient client;

    @MockBean
    private FranchiseService service;

    @Test
    void createFranchise_returns201() {
        Franchise franchise = new Franchise("Burger Co");
        franchise.setId("f1");
        when(service.createFranchise("Burger Co")).thenReturn(Mono.just(franchise));

        client.post().uri(BASE)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"name\":\"Burger Co\"}")
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo("f1")
                .jsonPath("$.name").isEqualTo("Burger Co")
                .jsonPath("$.version").doesNotExist();
    }

    @Test
    void createFranchise_withBlankName_returns400() {
        client.post().uri(BASE)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"name\":\"  \"}")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.details[0]").isEqualTo("name: El nombre es obligatorio");
        verifyNoInteractions(service);
    }

    @Test
    void addBranch_toUnknownFranchise_returns404() {
        when(service.addBranch(eq("nope"), anyString()))
                .thenReturn(Mono.error(new ResourceNotFoundException("Franquicia nope no encontrada")));

        client.post().uri(BASE + "/nope/branches")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"name\":\"Centro\"}")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").isEqualTo("Franquicia nope no encontrada");
    }

    @Test
    void addBranch_returns201() {
        when(service.addBranch("f1", "Centro")).thenReturn(Mono.just(new Branch("b1", "Centro")));

        client.post().uri(BASE + "/f1/branches")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"name\":\"Centro\"}")
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo("b1")
                .jsonPath("$.products").isEmpty();
    }

    @Test
    void addProduct_withNegativeStock_returns400() {
        client.post().uri(BASE + "/f1/branches/b1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"name\":\"Papas\",\"stock\":-1}")
                .exchange()
                .expectStatus().isBadRequest();
        verifyNoInteractions(service);
    }

    @Test
    void updateStock_returns200() {
        when(service.updateProductStock("f1", "b1", "p1", 30))
                .thenReturn(Mono.just(new Product("p1", "Papas", 30)));

        client.patch().uri(BASE + "/f1/branches/b1/products/p1/stock")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"stock\":30}")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.stock").isEqualTo(30);
    }

    @Test
    void deleteProduct_returns204() {
        when(service.deleteProduct("f1", "b1", "p1")).thenReturn(Mono.empty());

        client.delete().uri(BASE + "/f1/branches/b1/products/p1")
                .exchange()
                .expectStatus().isNoContent();
    }

    @Test
    void topStock_returnsListWithBranch() {
        when(service.findTopStockProductPerBranch("f1")).thenReturn(Flux.just(
                new TopStockProductResponse("b1", "Centro", "p1", "Gaseosa", 40)));

        client.get().uri(BASE + "/f1/products/top-stock")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].branchName").isEqualTo("Centro")
                .jsonPath("$[0].productName").isEqualTo("Gaseosa")
                .jsonPath("$[0].stock").isEqualTo(40);
    }
}
