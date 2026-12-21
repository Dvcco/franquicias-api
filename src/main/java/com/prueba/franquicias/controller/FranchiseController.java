package com.prueba.franquicias.controller;

import com.prueba.franquicias.domain.Branch;
import com.prueba.franquicias.domain.Franchise;
import com.prueba.franquicias.domain.Product;
import com.prueba.franquicias.dto.NameRequest;
import com.prueba.franquicias.dto.ProductRequest;
import com.prueba.franquicias.dto.StockRequest;
import com.prueba.franquicias.dto.TopStockProductResponse;
import com.prueba.franquicias.service.FranchiseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/v1/franchises")
@RequiredArgsConstructor
@Tag(name = "Franquicias", description = "Gestion de franquicias, sucursales y productos")
public class FranchiseController {

    private static final String BRANCH_PATH = "/{franchiseId}/branches/{branchId}";
    private static final String PRODUCT_PATH = BRANCH_PATH + "/products/{productId}";

    private final FranchiseService service;

    // ---------- Franquicias ----------

    @Operation(summary = "Crear una franquicia")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Franchise> createFranchise(@Valid @RequestBody NameRequest request) {
        return service.createFranchise(request.getName());
    }

    @Operation(summary = "Listar franquicias")
    @GetMapping
    public Flux<Franchise> findAll() {
        return service.findAll();
    }

    @Operation(summary = "Consultar una franquicia")
    @GetMapping("/{franchiseId}")
    public Mono<Franchise> findById(@PathVariable String franchiseId) {
        return service.findById(franchiseId);
    }

    @Operation(summary = "Actualizar el nombre de una franquicia")
    @PatchMapping("/{franchiseId}/name")
    public Mono<Franchise> updateFranchiseName(@PathVariable String franchiseId,
                                               @Valid @RequestBody NameRequest request) {
        return service.updateFranchiseName(franchiseId, request.getName());
    }

    // ---------- Sucursales ----------

    @Operation(summary = "Agregar una sucursal a una franquicia")
    @PostMapping("/{franchiseId}/branches")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Branch> addBranch(@PathVariable String franchiseId,
                                  @Valid @RequestBody NameRequest request) {
        return service.addBranch(franchiseId, request.getName());
    }

    @Operation(summary = "Actualizar el nombre de una sucursal")
    @PatchMapping(BRANCH_PATH + "/name")
    public Mono<Branch> updateBranchName(@PathVariable String franchiseId,
                                         @PathVariable String branchId,
                                         @Valid @RequestBody NameRequest request) {
        return service.updateBranchName(franchiseId, branchId, request.getName());
    }

    // ---------- Productos ----------

    @Operation(summary = "Agregar un producto a una sucursal")
    @PostMapping(BRANCH_PATH + "/products")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Product> addProduct(@PathVariable String franchiseId,
                                    @PathVariable String branchId,
                                    @Valid @RequestBody ProductRequest request) {
        return service.addProduct(franchiseId, branchId, request.getName(), request.getStock());
    }

    @Operation(summary = "Eliminar un producto de una sucursal")
    @DeleteMapping(PRODUCT_PATH)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> deleteProduct(@PathVariable String franchiseId,
                                    @PathVariable String branchId,
                                    @PathVariable String productId) {
        return service.deleteProduct(franchiseId, branchId, productId);
    }

    @Operation(summary = "Modificar el stock de un producto")
    @PatchMapping(PRODUCT_PATH + "/stock")
    public Mono<Product> updateProductStock(@PathVariable String franchiseId,
                                            @PathVariable String branchId,
                                            @PathVariable String productId,
                                            @Valid @RequestBody StockRequest request) {
        return service.updateProductStock(franchiseId, branchId, productId, request.getStock());
    }

    @Operation(summary = "Actualizar el nombre de un producto")
    @PatchMapping(PRODUCT_PATH + "/name")
    public Mono<Product> updateProductName(@PathVariable String franchiseId,
                                           @PathVariable String branchId,
                                           @PathVariable String productId,
                                           @Valid @RequestBody NameRequest request) {
        return service.updateProductName(franchiseId, branchId, productId, request.getName());
    }

    @Operation(summary = "Producto con mas stock por sucursal de una franquicia")
    @GetMapping("/{franchiseId}/products/top-stock")
    public Flux<TopStockProductResponse> findTopStockProductPerBranch(@PathVariable String franchiseId) {
        return service.findTopStockProductPerBranch(franchiseId);
    }
}
