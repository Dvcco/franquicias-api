package com.prueba.tecnica.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
@AllArgsConstructor
public class ProductoMayorStockDto {

    String sucursalId;
    String sucursalNombre;
    String productoId;
    String productoNombre;
    Integer stock;
}
