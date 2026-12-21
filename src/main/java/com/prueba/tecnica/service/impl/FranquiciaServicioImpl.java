package com.prueba.tecnica.service.impl;

import com.prueba.tecnica.exception.ConflictoException;
import com.prueba.tecnica.model.Franquicia;
import com.prueba.tecnica.repository.FranquiciaRepositorio;
import com.prueba.tecnica.service.FranquiciaServicio;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class FranquiciaServicioImpl implements FranquiciaServicio {

    private final FranquiciaRepositorio repositorio;
    private final ModificadorFranquicia modificador;

    @Override
    public Mono<Franquicia> crearFranquicia(String nombre) {
        String nombreLimpio = nombre.trim();
        return validarNombreFranquiciaDisponible(repositorio.existsByNombreIgnoreCase(nombreLimpio), nombreLimpio)
                .then(Mono.defer(() -> repositorio.save(new Franquicia(nombreLimpio))));
    }

    @Override
    public Flux<Franquicia> listarFranquicias() {
        return repositorio.findAll();
    }

    @Override
    public Mono<Franquicia> buscarFranquicia(String franquiciaId) {
        return modificador.buscar(franquiciaId);
    }

    @Override
    public Mono<Franquicia> actualizarNombreFranquicia(String franquiciaId, String nuevoNombre) {
        String nombreLimpio = nuevoNombre.trim();
        return validarNombreFranquiciaDisponible(
                        repositorio.existsByNombreIgnoreCaseAndIdNot(nombreLimpio, franquiciaId), nombreLimpio)
                .then(Mono.defer(() -> modificador.modificar(franquiciaId,
                        franquicia -> franquicia.setNombre(nombreLimpio))));
    }

    private Mono<Void> validarNombreFranquiciaDisponible(Mono<Boolean> existe, String nombre) {
        return existe.flatMap(ocupado -> ocupado
                ? Mono.error(new ConflictoException("Ya existe una franquicia llamada '" + nombre + "'"))
                : Mono.empty());
    }
}
