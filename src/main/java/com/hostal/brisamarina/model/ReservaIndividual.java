package com.hostal.brisamarina.model;

import java.time.LocalDate;

public class ReservaIndividual extends Reserva {

    public static final String TIPO = "Individual";
    public static final double TARIFA_NOCHE = 20000;
    public static final double EXTRA_CAMA_PLAZA_MEDIA = 3000;

    private String tipoCama;
    private boolean escritorio;

    public ReservaIndividual(String codigo, LocalDate fechaIngreso, int noches, int cantidadHuespedes, Huesped huesped, String tipoCama, boolean escritorio) throws IllegalArgumentException {
        super(codigo, fechaIngreso, noches, cantidadHuespedes, huesped);
        setTipoCama(tipoCama);
        this.escritorio = escritorio;
    }

    public ReservaIndividual(String codigo, LocalDate fechaIngreso, int noches, int cantidadHuespedes, String estado, Huesped huesped, boolean aplicarDescuento, String tipoCama, boolean escritorio) throws IllegalArgumentException {
        super(codigo, fechaIngreso, noches, cantidadHuespedes, estado, huesped, aplicarDescuento);
        setTipoCama(tipoCama);
        this.escritorio = escritorio;
    }
    public String getTipoCama() {
        return tipoCama;
    }
    public void setTipoCama(String tipoCama) {
        if (tipoCama == null) {
            throw new IllegalArgumentException("El tipo de cama debe ser '1 plaza' o '1.5 plazas'");
        }
        String normalizado = tipoCama.trim().replace(",", ".");
        if (!normalizado.equals("1 plaza") && !normalizado.equals("1.5 plazas")) {
            throw new IllegalArgumentException("El tipo de cama debe ser '1 plaza' o '1.5 plazas'");
        }
        this.tipoCama = normalizado;
    }
    public boolean isEscritorio() {
        return escritorio;
    }
    public void setEscritorio(boolean escritorio) {
        this.escritorio = escritorio;
    }
    @Override
    public String getTipo(){
        return TIPO;
    }

    @Override
    public double calcularCostoBase() {
        double tarifa = TARIFA_NOCHE;
        if ("1.5 plazas".equals(tipoCama)) {
            tarifa += EXTRA_CAMA_PLAZA_MEDIA;
        }
        return getNoches() * tarifa;
    }
}
