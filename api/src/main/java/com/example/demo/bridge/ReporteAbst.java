package com.example.demo.bridge;

public abstract class ReporteAbst<T> {

    protected final FormatoReporteImplementor<T> implementor;

    protected ReporteAbst(FormatoReporteImplementor<T> implementor) {
        this.implementor = implementor;
    }

    public abstract T emitir();
}