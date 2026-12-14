package com.example.demo.repository;

import com.example.demo.model.ConjuntoOpciones;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConjuntoOpcionesRepository extends JpaRepository<ConjuntoOpciones, Long> {

    boolean existsByNombreIgnoreCaseAndActivoTrue(String nombre);

    @EntityGraph(attributePaths = "items")
    @Query("""
           SELECT DISTINCT c FROM ConjuntoOpciones c
           WHERE c.activo = true
             AND LOWER(c.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))
           ORDER BY c.nombre ASC
           """)
    List<ConjuntoOpciones> buscarOpciones(@Param("nombre") String nombre);
}
