package com.example.demo.dao;

import com.example.demo.model.ConjuntoOpciones;
import java.util.List;
import java.util.Optional;

/**
 * Acceso a datos de la "opción de respuesta" del diagrama. En los CU 024 y 029 esa
 * opción de respuesta es el conjunto con nombre, por eso opera sobre {@link ConjuntoOpciones}.
 */
public interface OpcionRespuestaDAO {
    void crearOpcionRespuesta(ConjuntoOpciones conjunto);
    void modificarOpcionRespuesta(ConjuntoOpciones conjunto);
    /** Baja lógica. */
    void eliminarOpcionRespuesta(Long id);
    Optional<ConjuntoOpciones> obtenerPorId(Long id);
    /** Conjuntos activos cuyo nombre contiene el texto (null o vacío = todos), con sus items. */
    List<ConjuntoOpciones> buscarOpciones(String nombre);
    /** Indica si existe un conjunto activo con ese nombre, sin distinguir mayúsculas. */
    boolean existePorNombre(String nombre);
}
