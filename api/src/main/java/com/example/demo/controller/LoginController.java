package com.example.demo.controller;

import com.example.demo.dto.ConsultorAutenticadoDTO;
import com.example.demo.dto.ConsultorLoginDTO;
import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.service.GestorAutenticacionConsultor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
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
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class LoginController {

    public static final String CONSULTOR_AUTENTICADO = "consultorAutenticado";

    private final GestorAutenticacionConsultor gestorAutenticacionConsultor;

    @PostMapping("/login")
    public ResponseEntity<ConsultorAutenticadoDTO> iniciarSesion(
            @RequestBody ConsultorLoginDTO credenciales, HttpServletRequest request) {
        ConsultorAutenticadoDTO consultor = gestorAutenticacionConsultor.iniciarSesion(credenciales);
        invalidarSesionActual(request);
        request.getSession().setAttribute(CONSULTOR_AUTENTICADO, consultor);
        return ResponseEntity.ok(consultor);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> cerrarSesion(HttpServletRequest request) {
        invalidarSesionActual(request);
        return ResponseEntity.noContent().build();
    }

    private void invalidarSesionActual(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<?> manejarReglaNegocio(ReglaNegocioException ex) {
        return ResponseEntity.badRequest().body(Map.of(
                "mensaje", ex.getMessage(),
                "errores", ex.getErrores()
        ));
    }
}
