package com.prueba.franquicias.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.prueba.franquicias.exception.ConflictException;
import com.prueba.franquicias.exception.ResourceNotFoundException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Raiz del agregado: una franquicia con sus sucursales y productos embebidos.
 * Al ser un unico documento, cada modificacion es atomica en MongoDB y el campo
 * {@code version} protege contra actualizaciones concurrentes (bloqueo optimista).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "franchises")
public class Franchise {

    @Id
    private String id;

    @Indexed(unique = true)
    private String name;

    private List<Branch> branches = new ArrayList<>();

    @Version
    @JsonIgnore
    private Long version;

    public Franchise(String name) {
        this.name = name;
    }

    public Branch addBranch(String branchName) {
        assertBranchNameAvailable(branchName, null);
        Branch branch = new Branch(UUID.randomUUID().toString(), branchName);
        branches.add(branch);
        return branch;
    }

    public Branch findBranch(String branchId) {
        return branches.stream()
                .filter(b -> b.getId().equals(branchId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Sucursal " + branchId + " no encontrada en la franquicia " + id));
    }

    public Branch renameBranch(String branchId, String newName) {
        Branch branch = findBranch(branchId);
        assertBranchNameAvailable(newName, branchId);
        branch.setName(newName);
        return branch;
    }

    private void assertBranchNameAvailable(String branchName, String excludedBranchId) {
        boolean taken = branches.stream()
                .filter(b -> !b.getId().equals(excludedBranchId))
                .anyMatch(b -> b.getName().equalsIgnoreCase(branchName));
        if (taken) {
            throw new ConflictException("Ya existe una sucursal llamada '" + branchName + "' en la franquicia");
        }
    }
}
