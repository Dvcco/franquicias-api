package com.prueba.tecnica.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "franquicias")
public class Franquicia {

    @Id
    private String id;

    @Indexed(unique = true)
    private String nombre;

    private List<Sucursal> sucursales = new ArrayList<>();

    @Version
    @JsonIgnore
    private Long version;

    public Franquicia(String nombre) {
        this.nombre = nombre;
    }
}
