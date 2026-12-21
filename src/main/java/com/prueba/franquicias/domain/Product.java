package com.prueba.franquicias.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Producto ofertado en una sucursal. Se almacena embebido dentro de la sucursal.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    private String id;
    private String name;
    private int stock;
}
