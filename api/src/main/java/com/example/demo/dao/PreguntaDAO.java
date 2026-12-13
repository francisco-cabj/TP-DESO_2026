package com.example.demo.dao;

import com.example.demo.model.Pregunta;
import java.util.List;

public interface PreguntaDAO {
    List<Pregunta> obtenerPreguntasActivasPorFactor(Long idFactor);
    long contarPreguntasActivasPorFactor(Long idFactor);
}
