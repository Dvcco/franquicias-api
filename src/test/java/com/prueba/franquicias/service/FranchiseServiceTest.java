package com.prueba.franquicias.service;

import com.prueba.franquicias.domain.Branch;
import com.prueba.franquicias.domain.Franchise;
import com.prueba.franquicias.domain.Product;
import com.prueba.franquicias.exception.ConflictException;
import com.prueba.franquicias.exception.ResourceNotFoundException;
import com.prueba.franquicias.repository.FranchiseRepository;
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
class FranchiseServiceTest {

    private static final String FRANCHISE_ID = "f1";

    @Mock
    private FranchiseRepository repository;

    @InjectMocks
    private FranchiseService service;

    private Franchise franchise;

    @BeforeEach
    void setUp() {
        franchise = new Franchise("Burger Co");
        franchise.setId(FRANCHISE_ID);
    }

    private void givenFranchiseExists() {
        when(repository.findById(FRANCHISE_ID)).thenReturn(Mono.just(franchise));
    }

    private void givenSaveReturnsArgument() {
        when(repository.save(any(Franchise.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));
    }

    @Test
    void createFranchise_trimsNameAndSaves() {
        givenSaveReturnsArgument();

        StepVerifier.create(service.createFranchise("  Burger Co  "))
                .assertNext(saved -> assertThat(saved.getName()).isEqualTo("Burger Co"))
                .verifyComplete();
    }

    @Test
    void findById_whenMissing_returnsNotFound() {
        when(repository.findById("x")).thenReturn(Mono.empty());

        StepVerifier.create(service.findById("x"))
                .expectError(ResourceNotFoundException.class)
                .verify();
    }

    @Test
    void addBranch_addsBranchToFranchise() {
        givenFranchiseExists();
        givenSaveReturnsArgument();

        StepVerifier.create(service.addBranch(FRANCHISE_ID, "Centro"))
                .assertNext(branch -> {
                    assertThat(branch.getId()).isNotBlank();
                    assertThat(branch.getName()).isEqualTo("Centro");
                })
                .verifyComplete();
        assertThat(franchise.getBranches()).hasSize(1);
    }

    @Test
    void addBranch_withDuplicateName_returnsConflictAndDoesNotSave() {
        franchise.addBranch("Centro");
        givenFranchiseExists();

        StepVerifier.create(service.addBranch(FRANCHISE_ID, "centro"))
                .expectError(ConflictException.class)
                .verify();
        verify(repository, never()).save(any());
    }

    @Test
    void addProduct_toUnknownBranch_returnsNotFound() {
        givenFranchiseExists();

        StepVerifier.create(service.addProduct(FRANCHISE_ID, "nope", "Papas", 10))
                .expectError(ResourceNotFoundException.class)
                .verify();
    }

    @Test
    void addProduct_updateStock_rename_and_delete() {
        Branch branch = franchise.addBranch("Centro");
        givenFranchiseExists();
        givenSaveReturnsArgument();

        Product product = service.addProduct(FRANCHISE_ID, branch.getId(), "Papas", 10).block();
        assertThat(product).isNotNull();

        StepVerifier.create(service.updateProductStock(FRANCHISE_ID, branch.getId(), product.getId(), 25))
                .assertNext(p -> assertThat(p.getStock()).isEqualTo(25))
                .verifyComplete();

        StepVerifier.create(service.updateProductName(FRANCHISE_ID, branch.getId(), product.getId(), "Papas XL"))
                .assertNext(p -> assertThat(p.getName()).isEqualTo("Papas XL"))
                .verifyComplete();

        StepVerifier.create(service.deleteProduct(FRANCHISE_ID, branch.getId(), product.getId()))
                .verifyComplete();
        assertThat(branch.getProducts()).isEmpty();
    }

    @Test
    void updateBranchName_renamesBranch() {
        Branch branch = franchise.addBranch("Centro");
        givenFranchiseExists();
        givenSaveReturnsArgument();

        StepVerifier.create(service.updateBranchName(FRANCHISE_ID, branch.getId(), "Norte"))
                .assertNext(b -> assertThat(b.getName()).isEqualTo("Norte"))
                .verifyComplete();
    }

    @Test
    void updateFranchiseName_renamesFranchise() {
        givenFranchiseExists();
        givenSaveReturnsArgument();

        StepVerifier.create(service.updateFranchiseName(FRANCHISE_ID, "Pizza Co"))
                .assertNext(f -> assertThat(f.getName()).isEqualTo("Pizza Co"))
                .verifyComplete();
    }

    @Test
    void findTopStockProductPerBranch_returnsMaxPerBranchAndSkipsEmptyBranches() {
        Branch centro = franchise.addBranch("Centro");
        centro.addProduct("Papas", 10);
        centro.addProduct("Gaseosa", 40);
        Branch norte = franchise.addBranch("Norte");
        norte.addProduct("Helado", 7);
        franchise.addBranch("Sin productos");
        givenFranchiseExists();

        StepVerifier.create(service.findTopStockProductPerBranch(FRANCHISE_ID).collectList())
                .assertNext(result -> {
                    assertThat(result).hasSize(2);
                    assertThat(result.get(0).getBranchName()).isEqualTo("Centro");
                    assertThat(result.get(0).getProductName()).isEqualTo("Gaseosa");
                    assertThat(result.get(0).getStock()).isEqualTo(40);
                    assertThat(result.get(1).getBranchName()).isEqualTo("Norte");
                    assertThat(result.get(1).getProductName()).isEqualTo("Helado");
                })
                .verifyComplete();
    }

    @Test
    void modify_retriesOnOptimisticLockingFailure() {
        givenFranchiseExists();
        AtomicInteger attempts = new AtomicInteger();
        when(repository.save(any(Franchise.class))).thenAnswer(inv -> Mono.defer(() ->
                attempts.incrementAndGet() == 1
                        ? Mono.error(new OptimisticLockingFailureException("conflict"))
                        : Mono.just(inv.<Franchise>getArgument(0))));

        StepVerifier.create(service.updateFranchiseName(FRANCHISE_ID, "Pizza Co"))
                .assertNext(f -> assertThat(f.getName()).isEqualTo("Pizza Co"))
                .verifyComplete();
        verify(repository, times(2)).findById(FRANCHISE_ID);
    }
}
