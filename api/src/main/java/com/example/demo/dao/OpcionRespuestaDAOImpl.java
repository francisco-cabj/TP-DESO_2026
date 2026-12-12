package com.example.demo.dao;

import com.example.demo.model.ConjuntoOpciones;
import com.example.demo.repository.ConjuntoOpcionesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class OpcionRespuestaDAOImpl implements OpcionRespuestaDAO {

    private final ConjuntoOpcionesRepository conjuntoOpcionesRepository;

    @Override
    public void crearOpcionRespuesta(ConjuntoOpciones conjunto) {
        conjuntoOpcionesRepository.save(conjunto);
    }

    @Override
    public void modificarOpcionRespuesta(ConjuntoOpciones conjunto) {
        conjuntoOpcionesRepository.save(conjunto);
    }

    @Override
    public void eliminarOpcionRespuesta(Long id) {
        conjuntoOpcionesRepository.findById(id).ifPresent(c -> {
            c.setActivo(false);
            conjuntoOpcionesRepository.save(c);
        });
    }

    @Override
    public Optional<ConjuntoOpciones> obtenerPorId(Long id) {
        return conjuntoOpcionesRepository.findById(id);
    }

    @Override
    public List<ConjuntoOpciones> buscarOpciones(String nombre) {
        return conjuntoOpcionesRepository.buscarOpciones(nombre == null ? "" : nombre.trim());
    }

    @Override
    public boolean existePorNombre(String nombre) {
        return conjuntoOpcionesRepository.existsByNombreIgnoreCaseAndActivoTrue(nombre);
    }
}
