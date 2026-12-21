package com.prueba.franquicias.service;

import com.prueba.franquicias.domain.Branch;
import com.prueba.franquicias.domain.Franchise;
import com.prueba.franquicias.domain.Product;
import com.prueba.franquicias.dto.TopStockProductResponse;
import com.prueba.franquicias.exception.ResourceNotFoundException;
import com.prueba.franquicias.repository.FranchiseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class FranchiseService {

    /** Reintentos ante escrituras concurrentes sobre la misma franquicia. */
    static final int MAX_RETRIES = 3;

    private final FranchiseRepository repository;

    // ---------- Franquicias ----------

    public Mono<Franchise> createFranchise(String name) {
        return repository.save(new Franchise(name.trim()));
    }

    public Flux<Franchise> findAll() {
        return repository.findAll();
    }

    public Mono<Franchise> findById(String franchiseId) {
        return repository.findById(franchiseId)
                .switchIfEmpty(Mono.error(() ->
                        new ResourceNotFoundException("Franquicia " + franchiseId + " no encontrada")));
    }

    public Mono<Franchise> updateFranchiseName(String franchiseId, String newName) {
        return modify(franchiseId, franchise -> {
            franchise.setName(newName.trim());
            return franchise;
        });
    }

    // ---------- Sucursales ----------

    public Mono<Branch> addBranch(String franchiseId, String branchName) {
        return modify(franchiseId, franchise -> franchise.addBranch(branchName.trim()));
    }

    public Mono<Branch> updateBranchName(String franchiseId, String branchId, String newName) {
        return modify(franchiseId, franchise -> franchise.renameBranch(branchId, newName.trim()));
    }

    // ---------- Productos ----------

    public Mono<Product> addProduct(String franchiseId, String branchId, String productName, int stock) {
        return modify(franchiseId, franchise ->
                franchise.findBranch(branchId).addProduct(productName.trim(), stock));
    }

    public Mono<Void> deleteProduct(String franchiseId, String branchId, String productId) {
        return modify(franchiseId, franchise -> {
            franchise.findBranch(branchId).removeProduct(productId);
            return franchise;
        }).then();
    }

    public Mono<Product> updateProductStock(String franchiseId, String branchId, String productId, int stock) {
        return modify(franchiseId, franchise ->
                franchise.findBranch(branchId).updateProductStock(productId, stock));
    }

    public Mono<Product> updateProductName(String franchiseId, String branchId, String productId, String newName) {
        return modify(franchiseId, franchise ->
                franchise.findBranch(branchId).renameProduct(productId, newName.trim()));
    }

    /**
     * Para una franquicia, devuelve el producto con mas stock de cada sucursal.
     * Las sucursales sin productos no aparecen en el resultado.
     */
    public Flux<TopStockProductResponse> findTopStockProductPerBranch(String franchiseId) {
        return findById(franchiseId)
                .flatMapIterable(Franchise::getBranches)
                .flatMap(branch -> Mono.justOrEmpty(branch.topStockProduct())
                        .map(product -> toTopStockResponse(branch, product)));
    }

    // ---------- Soporte ----------

    /**
     * Lee la franquicia, aplica la modificacion y la guarda. Si otra peticion modifico
     * el documento entre la lectura y la escritura (bloqueo optimista), se reintenta todo el ciclo.
     */
    private <T> Mono<T> modify(String franchiseId, Function<Franchise, T> mutation) {
        return Mono.defer(() -> findById(franchiseId)
                        .flatMap(franchise -> {
                            T result = mutation.apply(franchise);
                            return repository.save(franchise).thenReturn(result);
                        }))
                .retryWhen(Retry.max(MAX_RETRIES)
                        .filter(OptimisticLockingFailureException.class::isInstance)
                        .onRetryExhaustedThrow((spec, signal) -> signal.failure()));
    }

    private static TopStockProductResponse toTopStockResponse(Branch branch, Product product) {
        return TopStockProductResponse.builder()
                .branchId(branch.getId())
                .branchName(branch.getName())
                .productId(product.getId())
                .productName(product.getName())
                .stock(product.getStock())
                .build();
    }
}
