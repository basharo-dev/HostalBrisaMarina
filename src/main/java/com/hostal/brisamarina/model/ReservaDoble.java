package com.hostal.brisamarina.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReservaDoble  extends  Reserva implements ConServicioPremium{

    public static final String TIPO = "Doble";
    private static final double TARIFA_NOCHE = 45000;
    private static final double EXTRA_VISITA_MAR = 8000;

    private String configuracionCamas;
    private String vista;

    public ReservaDoble(String codigo, LocalDate fechaIngreso, int noches, int cantidadHuespedes, Huesped huesped, String configuracionCamas, String vista) throws IllegalArgumentException {
        super(codigo, fechaIngreso, noches, cantidadHuespedes, huesped);
        setConfiguracionCamas(configuracionCamas);
        setVista(vista);
    }

    public ReservaDoble(String codigo, LocalDate fechaIngreso, int noches, int cantidadHuespedes, String estado, Huesped huesped, boolean aplicarDescuento, String configuracionCamas, String vista) throws IllegalArgumentException {
        super(codigo, fechaIngreso, noches, cantidadHuespedes, estado, huesped, aplicarDescuento);
        setConfiguracionCamas(configuracionCamas);
        setVista(vista);
    }
    public String getConfiguracionCamas() {
        return configuracionCamas;
    }
    public void setConfiguracionCamas(String configuracionCamas) {
        if (configuracionCamas == null || configuracionCamas.isBlank()) {
            throw new IllegalArgumentException("La configuracion debe ser 'Matrimonial' o 'Dos individuales");
        }
        String valor = configuracionCamas.trim();
        if (!valor.equalsIgnoreCase("Matrimonial") && !valor.equalsIgnoreCase("Dos individuales")) {
            throw new IllegalArgumentException("Las camas deben ser 'Matrimonial' o 'Dos individuales'");
        }
        this.configuracionCamas = valor;
    }
    public String getVista() {
        return vista;
    }
    public void setVista(String vista) {
        if (vista == null || vista.isBlank()) {
            throw new IllegalArgumentException("El tipo de vista no puede estas vacio");
        }
        String valor = vista.trim();
        if (!valor.equalsIgnoreCase("Mar") && !valor.equalsIgnoreCase("Jardin") && !valor.equalsIgnoreCase("Jardín")) {
            throw new IllegalArgumentException("La vista debe ser 'Mar' o 'jardin'");
        }
        this.vista = valor;
    }
    @Override
    public String getTipo() {
        return TIPO;
    }
    @Override
    public double calcularCostoBase() {
        double tarifa = TARIFA_NOCHE;
        if ("Mar".equals(vista)) {
            tarifa += EXTRA_VISITA_MAR;
        }
        return getNoches() * tarifa;
    }
    @Override
    public List<String> servicioIncluido() {
        List<String> servicios = new ArrayList<>();
        servicios.add("vista: " + vista);
        return servicios;
    }
}
