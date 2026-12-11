package com.hostal.brisamarina.dao;

import  com.hostal.brisamarina.model.Reserva;

import java.util.List;

public interface ReservaDAO{

    List<Reserva> obtenerTodos() throws PersistenciaException;

    void insertar(Reserva reserva) throws PersistenciaException;

    void actualizar(Reserva reserva) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;
}
