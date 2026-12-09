package com.hostal.brisamarina.model;

import com.mysql.cj.exceptions.DataReadException;

public enum EstadoReserva {
    CONFIRMADO("Confirmado"),
    CHECK_IN("Check_in"),
    CHECK_OUT("Check_out"),
    FACTTURADO("Facturado");


    private final String etiqueta;


    EstadoReserva(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public static EstadoReserva fromEtiqueta(String texto) throws DatosInvalidosException {
        if (texto == null || texto.isBlank()) {
            throw new DatosInvalidosException("El estado de la reserva es obligatorio");
        }
        for (EstadoReserva estado : values()) {
            if (estado.etiqueta.equalsIgnoreCase((texto.trim()))) {
                return estado;
            }
        }
        throw new DatosInvalidosException("Estado de reserva no valido:" + texto);
    }
    @Override
    public String toString() {
        return etiqueta;
    }
}
