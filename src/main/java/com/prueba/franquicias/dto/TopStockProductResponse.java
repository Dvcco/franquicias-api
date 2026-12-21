package com.prueba.franquicias.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Value;

/** Producto con mas stock de una sucursal, indicando a que sucursal pertenece. */
@Value
@Builder
@AllArgsConstructor
public class TopStockProductResponse {

    String branchId;
    String branchName;
    String productId;
    String productName;
    int stock;
}
