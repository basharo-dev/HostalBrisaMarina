package com.hostal.brisamarina.repository;

import com.hostal.brisamarina.dao.HuespedDAO;
import com.hostal.brisamarina.dao.PersistenciaException;
import com.hostal.brisamarina.model.Huesped;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HuespedRepository {

    private final HuespedDAO huespedDAO;
    private final List<Huesped> huespedes;

    public HuespedRepository(HuespedDAO huespedDAO) {
        if (huespedDAO == null) {
            throw new IllegalArgumentException("La implementación de HuespedDAO es obligatoria.");
        }
        this.huespedDAO = huespedDAO;
        this.huespedes = new ArrayList<>();
    }

    public List<Huesped> cargarTodos() throws PersistenciaException {
        huespedes.clear();
        huespedes.addAll(huespedDAO.obtenerTodos());
        return Collections.unmodifiableList(huespedes);
    }

    public List<Huesped> obtenerTodos() {
        return Collections.unmodifiableList(huespedes);
    }

    public Huesped buscarPorDocumento(String documentoIdentidad) throws PersistenciaException {
        if (documentoIdentidad == null || documentoIdentidad.isBlank()) {
            return null;
        }
        String docNormalizado = documentoIdentidad.trim();
        for (Huesped h : huespedes) {
            if (h.getDocumentoIdentidad().equalsIgnoreCase(docNormalizado)) {
                return h;
            }
        }
        return huespedDAO.buscarPorDocumento(docNormalizado);
    }

    public void guardar(Huesped huesped) throws PersistenciaException {
        Huesped existente = buscarPorDocumento(huesped.getDocumentoIdentidad());
        if (existente == null) {
            huespedDAO.insertar(huesped);
            huespedes.add(huesped);
        } else {
            huespedDAO.actualizar(huesped);
            for (int i = 0; i < huespedes.size(); i++) {
                if (huespedes.get(i).getDocumentoIdentidad().equalsIgnoreCase(huesped.getDocumentoIdentidad())) {
                    huespedes.set(i, huesped);
                    break;
                }
            }
        }
    }
}
