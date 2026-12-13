package com.example.demo.controller;

import com.example.demo.dto.ConsultorAutenticadoDTO;
import com.example.demo.dto.ConsultorLoginDTO;
import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.service.GestorAutenticacionConsultor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/login")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class LoginController {

    private final GestorAutenticacionConsultor gestorAutenticacionConsultor;

    @PostMapping
    public ResponseEntity<ConsultorAutenticadoDTO> iniciarSesion(
            @RequestBody ConsultorLoginDTO request) {
        return ResponseEntity.ok(gestorAutenticacionConsultor.iniciarSesion(request));
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<?> manejarReglaNegocio(ReglaNegocioException ex) {
        return ResponseEntity.badRequest().body(Map.of(
                "mensaje", ex.getMessage(),
                "errores", ex.getErrores()
        ));
    }
}
