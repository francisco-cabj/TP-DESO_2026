package com.example.demo.exception;

import java.util.List;

public class ReglaNegocioException extends RuntimeException {
    private final List<String> errores;

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
        this.errores = List.of(mensaje);
    }

    public ReglaNegocioException(List<String> errores) {
        super(String.join("; ", errores));
        this.errores = errores;
    }

    public List<String> getErrores() {
        return errores;
    }
}