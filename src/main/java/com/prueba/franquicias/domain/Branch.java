package com.prueba.franquicias.domain;

import com.prueba.franquicias.exception.ConflictException;
import com.prueba.franquicias.exception.ResourceNotFoundException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Sucursal de una franquicia. Se almacena embebida dentro del documento de la franquicia.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Branch {

    private String id;
    private String name;
    private List<Product> products = new ArrayList<>();

    public Branch(String id, String name) {
        this(id, name, new ArrayList<>());
    }

    public Product addProduct(String productName, int stock) {
        assertProductNameAvailable(productName, null);
        Product product = new Product(UUID.randomUUID().toString(), productName, stock);
        products.add(product);
        return product;
    }

    public Product findProduct(String productId) {
        return products.stream()
                .filter(p -> p.getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Producto " + productId + " no encontrado en la sucursal " + id));
    }

    public void removeProduct(String productId) {
        products.remove(findProduct(productId));
    }

    public Product renameProduct(String productId, String newName) {
        Product product = findProduct(productId);
        assertProductNameAvailable(newName, productId);
        product.setName(newName);
        return product;
    }

    public Product updateProductStock(String productId, int stock) {
        Product product = findProduct(productId);
        product.setStock(stock);
        return product;
    }

    /** Producto con mayor stock de la sucursal (vacio si no tiene productos). */
    public Optional<Product> topStockProduct() {
        return products.stream().max(Comparator.comparingInt(Product::getStock));
    }

    private void assertProductNameAvailable(String productName, String excludedProductId) {
        boolean taken = products.stream()
                .filter(p -> !p.getId().equals(excludedProductId))
                .anyMatch(p -> p.getName().equalsIgnoreCase(productName));
        if (taken) {
            throw new ConflictException("Ya existe un producto llamado '" + productName + "' en la sucursal");
        }
    }
}
