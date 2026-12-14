package com.example.demo.repository;

import com.example.demo.model.RespuestaCuestionario;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RespuestaCuestionarioRepository extends JpaRepository<RespuestaCuestionario, Long> {

    @EntityGraph(attributePaths = {
            "pregunta",
            "pregunta.factor",
            "pregunta.factor.competencia",
            "pregunta.opciones",
            "opcion"
    })
    @Query("""
           SELECT r FROM RespuestaCuestionario r
           WHERE r.cuestionario.id = :cuestionarioId
           ORDER BY r.numero
           """)
    List<RespuestaCuestionario> findByCuestionarioId(@Param("cuestionarioId") Long cuestionarioId);
}
