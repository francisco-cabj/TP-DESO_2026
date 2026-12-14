package com.example.demo.controller;

import com.example.demo.dto.CuestionarioDTO.BloqueCuestionarioDTO;
import com.example.demo.dto.CuestionarioDTO.ErrorCuestionarioDTO;
import com.example.demo.dto.CuestionarioDTO.GuardarBloqueRequestDTO;
import com.example.demo.dto.CuestionarioDTO.ValidarClaveRequestDTO;
import com.example.demo.exception.CuestionarioApiException;
import com.example.demo.service.GestorCuestionarios;
import com.example.demo.service.GestorCuestionarios.ResultadoAvance;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cuestionarios")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class CuestionarioController {

    private final GestorCuestionarios gestorCuestionarios;

    @PostMapping("/validar-clave")
    public ResponseEntity<BloqueCuestionarioDTO> validarClave(@RequestBody ValidarClaveRequestDTO request) {
        return ResponseEntity.ok(gestorCuestionarios.validarClaveYObtenerBloque(
                request == null ? null : request.claveAcceso()
        ));
    }

    @PostMapping("/iniciar")
    public ResponseEntity<BloqueCuestionarioDTO> iniciar(@RequestBody ValidarClaveRequestDTO request) {
        return ResponseEntity.ok(gestorCuestionarios.iniciarCuestionario(
                request == null ? null : request.claveAcceso()
        ));
    }

    @PostMapping("/siguiente-bloque")
    public ResponseEntity<?> siguienteBloque(@RequestBody GuardarBloqueRequestDTO request) {
        if (request == null) {
            throw new CuestionarioApiException("SOLICITUD_INVALIDA", "Debe enviar los datos del bloque");
        }
        ResultadoAvance resultado = gestorCuestionarios.avanzarBloque(
                request.claveAcceso(),
                request.numeroBloque(),
                request.respuestas()
        );
        if (resultado.code() != null) {
            return ResponseEntity.badRequest().body(new ErrorCuestionarioDTO(resultado.code(), resultado.message()));
        }
        return ResponseEntity.ok(resultado.bloque());
    }

    @PostMapping("/guardar-parcial")
    public ResponseEntity<Void> guardarParcial(
            @RequestBody GuardarBloqueRequestDTO request,
            @RequestParam(defaultValue = "false") boolean tiempoAgotado
    ) {
        if (request == null) {
            throw new CuestionarioApiException("SOLICITUD_INVALIDA", "Debe enviar los datos del bloque");
        }
        gestorCuestionarios.guardarProgresoParcial(
                request.claveAcceso(),
                request.numeroBloque(),
                request.respuestas(),
                tiempoAgotado
        );
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(CuestionarioApiException.class)
    public ResponseEntity<ErrorCuestionarioDTO> manejarErrorCuestionario(CuestionarioApiException error) {
        return ResponseEntity.badRequest().body(new ErrorCuestionarioDTO(error.getCode(), error.getMessage()));
    }
}
