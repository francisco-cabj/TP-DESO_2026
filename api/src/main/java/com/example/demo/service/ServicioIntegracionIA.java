package com.example.demo.service;

import com.example.demo.exception.ReglaNegocioException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ServicioIntegracionIA implements IProveedorIA {

    @Override
    public Map<String, String> solicitarPreguntaAutogenerada(String competencia, String factor) {
        List<String> omisiones = new ArrayList<>();
        if (competencia == null || competencia.isBlank()) {
            omisiones.add("Debe seleccionar una Competencia.");
        }
        if (factor == null || factor.isBlank()) {
            omisiones.add("Debe seleccionar un Factor.");
        }
        if (!omisiones.isEmpty()) {
            throw new ReglaNegocioException(omisiones);
        }

        return adaptarFormato(competencia.trim().toUpperCase(), factor.trim().toUpperCase());
    }

    public Map<String, String> adaptarFormato(String competencia, String factor) {
        return Map.of(
                "nombre", "EVALUACIÓN DE " + factor,
                "enunciado", "¿CUÁL DE LAS SIGUIENTES OPCIONES DEMUESTRA MAYOR DOMINIO DE " + factor + " EN " + competencia + "?",
                "descripcion", "PREGUNTA SUGERIDA POR IA PARA EL FACTOR " + factor
        );
    }
}