package com.hostal.brisamarina.model;

import java.time.LocalDate;

public abstract class Reserva {

    public static final int NOCHES_MIN = 1;
    public static final int NOCHES_MAX = 30;
    public static final int HUESPEDES_MIN = 1;
    private static final int HUESPEDES_MAX = 4;

    private String codigo;
    private LocalDate fechaIngreso;
    private int noches;
    private int cantidadHuespedes;
    private String estado;
    private Huesped huesped;
    private boolean aplicarDescuento;

    protected Reserva(String codigo, LocalDate fechaIngreso, int noches, int cantidadHuespedes, Huesped huesped) throws IllegalArgumentException {
        if (codigo == null || !codigo.trim().matches("RSV[0-9]{6}")) {
            throw new IllegalArgumentException("El codigp debe tener un formato RSV seguido de 6 digitos");
        }
        this.codigo = codigo.trim();
        setFechaIngreso(fechaIngreso);
        setNoches(noches);
        setCantidadHuespedes(cantidadHuespedes);
        setHuesped(huesped);
        this.estado = "Confirmada";
        this.aplicarDescuento = false;
    }

    protected Reserva(String codigo, LocalDate fechaIngreso, int noches, int cantidadHuespedes, String estado, Huesped huesped, boolean aplicarDescuento) throws IllegalArgumentException {
        if (codigo == null || !codigo.trim().matches("RSV[0-9]{6}")) {
            throw new IllegalArgumentException("El codigp debe tener un formato RSV seguido de 6 digitos");
        }
        this.codigo = codigo.trim();
        setFechaIngreso(fechaIngreso);
        setNoches(noches);
        setCantidadHuespedes(cantidadHuespedes);
        setHuesped(huesped);
        setEstado(estado);
        this.aplicarDescuento = aplicarDescuento;
    }

    public String getCodigo(){
        return codigo;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        if (fechaIngreso == null) {
            throw new IllegalArgumentException("La fecha de ingreso es obligatorio");
        }
        this.fechaIngreso = fechaIngreso;
    }
    public int getNoches() {
        return noches;
    }

    public void setNoches(int noches) {
        if (noches < NOCHES_MIN || noches > NOCHES_MAX) {
            throw new IllegalArgumentException("Las noches deben estar entre " + NOCHES_MIN + " y " + NOCHES_MAX);
        }
        this.noches = noches;
    }
    public int getCantidadHuespedes() {
        return cantidadHuespedes;
    }
    public void setCantidadHuespedes(int cantidadHuespedes) {
        if (cantidadHuespedes < 1 || cantidadHuespedes > 4) {
            throw new IllegalArgumentException("Los huespedes deben estar entre " + HUESPEDES_MIN + "y" + HUESPEDES_MAX);
        }
        this.cantidadHuespedes = cantidadHuespedes;
    }
    public String getEstado() {
        return estado;
    }
    public void setEstado(String estado) {
        if (estado == null || estado.isBlank()) {
            throw new IllegalArgumentException("El estado de la reserva no puede estar vacío.");
        }
        String valor = estado.trim();
        if (valor.equalsIgnoreCase("Confirmada") || valor.equalsIgnoreCase("Confirmado")) {
            this.estado = "Confirmada";
        } else if (valor.equalsIgnoreCase("Check-in")) {
            this.estado = "Check-in";
        } else if (valor.equalsIgnoreCase("Check-out") || valor.equalsIgnoreCase("Check out")) {
            this.estado = "Check-out";
        } else if (valor.equalsIgnoreCase("Facturada") || valor.equalsIgnoreCase("Facturado")) {
            this.estado = "Facturada";
        } else {
            throw new IllegalArgumentException("Estado no válido. Debe ser Confirmada, Check-in, Check-out o Facturada.");
        }
    }
    public Huesped getHuesped() {
        return huesped;
    }
    public void setHuesped(Huesped huesped) {
        if (huesped == null) {
            throw new IllegalArgumentException("Debe seleccionar un huesped titular");
        }
        this.huesped = huesped;
    }
    public boolean isAplicarDescuento() {
        return aplicarDescuento;
    }
    public void setAplicarDescuento(boolean aplicarDescuento) {
        this.aplicarDescuento = aplicarDescuento;
    }
    public abstract String getTipo();

    public abstract double calcularCostoBase();

    public double calcularCostoEstadia() {
        double costo = calcularCostoBase();
        if (aplicarDescuento) {
            costo -= costo * 0.10;
        }
        return costo;
    }
    public double calcularCostoEstadia(double porcentajeExtra) {
        if (porcentajeExtra < 0 || porcentajeExtra > 100) {
            throw new IllegalArgumentException("El porcetaje de descuento debe estar entre 0 y 100");
        }
        double costo = calcularCostoEstadia();
        return costo - (costo * (porcentajeExtra / 100.0));
    }
}