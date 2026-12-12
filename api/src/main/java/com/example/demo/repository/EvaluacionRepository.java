package com.example.demo.repository;

import com.example.demo.model.Evaluacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EvaluacionRepository extends JpaRepository<Evaluacion, Long> {
    List<Evaluacion> findByPuestoCodigoIgnoreCaseOrderByFechaCreacionDesc(String codigoPuesto);
}