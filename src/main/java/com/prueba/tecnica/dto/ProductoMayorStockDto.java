package com.prueba.tecnica.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Value;

/** Producto con mas stock de una sucursal, indicando a que sucursal pertenece. */
@Value
@Builder
@AllArgsConstructor
public class ProductoMayorStockDto {

    String sucursalId;
    String sucursalNombre;
    String productoId;
    String productoNombre;
    int stock;
}
