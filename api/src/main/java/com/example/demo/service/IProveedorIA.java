package com.example.demo.service;

import java.util.Map;

public interface IProveedorIA {
    Map<String, String> solicitarPreguntaAutogenerada(String competencia, String factor);
}