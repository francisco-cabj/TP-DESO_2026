package com.example.demo.repository;

import com.example.demo.model.Cuestionario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CuestionarioRepository extends JpaRepository<Cuestionario, Long> {

    @Query("""
        SELECT c FROM Cuestionario c
        WHERE UPPER(c.evaluacion.puesto.codigo) = UPPER(:codigoPuesto)
          AND c.candidato.eliminado = false
        ORDER BY c.candidato.apellido ASC, c.candidato.nombre ASC
    """)
    List<Cuestionario> findByCodigoPuesto(@Param("codigoPuesto") String codigoPuesto);

    @Query("""
        SELECT c FROM Cuestionario c
        WHERE UPPER(c.evaluacion.puesto.codigo) = UPPER(:codigoPuesto)
          AND c.evaluacion.id = :idEvaluacion
          AND c.candidato.eliminado = false
        ORDER BY c.candidato.apellido ASC, c.candidato.nombre ASC
    """)
    List<Cuestionario> findByCodigoPuestoAndEvaluacion(
            @Param("codigoPuesto") String codigoPuesto,
            @Param("idEvaluacion") Long idEvaluacion
    );

    List<Cuestionario> findByCandidatoNroCandidatoIn(List<Long> nrosCandidatos);

    boolean existsByClaveIngresoAndEstadoIn(String claveIngreso, List<String> estados);
}
