package com.hostal.brisamarina;

import com.hostal.brisamarina.model.ConServicioPremium;
import com.hostal.brisamarina.model.Huesped;
import com.hostal.brisamarina.model.Reserva;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReservaSuite extends Reserva implements ConServicioPremium {

    public static final String TIPO = "Suite";
    private static final double TARIFA_NOCHE = 80000;
    private static final double EXTRA_JACUZZI = 15000;
    private static final double EXTRA_DESAYUNO = 6000;

    private boolean jacuzzi;
    private boolean desayunoHabitacion;

    public ReservaSuite(String codigo, LocalDate fechaIngreso, int noches, int cantidadHuespedes, Huesped huesped, boolean jacuzzi, boolean desayunoHabitacion) throws IllegalAccessException {
        super(codigo, fechaIngreso, noches, cantidadHuespedes, huesped);
        this.jacuzzi = jacuzzi;
        this.desayunoHabitacion = desayunoHabitacion;
    }

    public ReservaSuite(String codigo, LocalDate fechaIngreso, int noches, int cantidadHuespedes, String estado, Huesped huesped, boolean aplicarDescuento, boolean jacuzzi, boolean desayunoHabitacion) throws IllegalAccessException {
        super(codigo, fechaIngreso, noches, cantidadHuespedes, estado, huesped, aplicarDescuento);
        this.jacuzzi = jacuzzi;
        this.desayunoHabitacion = desayunoHabitacion;
    }

    public boolean isJacuzzi() {
        return jacuzzi;
    }

    public void setJacuzzi(boolean jacuzzi) {
        this.jacuzzi = jacuzzi;
    }

    public boolean isDesayunoHabitacion() {
        return desayunoHabitacion;
    }

    public void setDesayunoHabitacion(boolean desayunoHabitacion) {
        this.desayunoHabitacion = desayunoHabitacion;
    }
    @Override
    public String getTipo() {
        return TIPO;
    }
    @Override
    public double calcularCostoBase() {
        double tarifa = TARIFA_NOCHE;
        if(jacuzzi) {
            tarifa += EXTRA_JACUZZI;
        }
        if (desayunoHabitacion) {
            tarifa += EXTRA_DESAYUNO * getCantidadHuespedes();
        }
        return getNoches() * tarifa;
    }
    @Override
    public List<String> servicioIncluido() {
        List<String> servicios = new ArrayList<>();
        servicios.add(jacuzzi ? "Jacuzzi privado incluido" : "Sin jacuzzi privado");
        servicios.add(desayunoHabitacion ? "Desayuno en la habitacion incluido" : "Sin desayuno incluido");
        return servicios;
    }
}
