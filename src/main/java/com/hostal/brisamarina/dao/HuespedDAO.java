package com.hostal.brisamarina.dao;

import com.hostal.brisamarina.model.Huesped;

import java.util.List;

public interface HuespedDAO {

    List<Huesped> obtenerTodos() throws PersistenciaException;

    Huesped buscarPorDocumento(String documentoIdentidad) throws PersistenciaException;

    void insertar(Huesped huesped) throws PersistenciaException;

    void actualizar(Huesped huesped) throws PersistenciaException;
}
