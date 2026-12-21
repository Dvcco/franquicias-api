package com.prueba.tecnica.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Producto ofertado en una sucursal. Se almacena embebido dentro de la sucursal.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Producto {

    private String id;
    private String nombre;
    private int stock;
}
