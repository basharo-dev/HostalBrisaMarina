package com.hostal.brisamarina.repository;

import com.hostal.brisamarina.dao.PersistenciaException;
import com.hostal.brisamarina.dao.ReservaDAO;
import com.hostal.brisamarina.model.Reserva;

import java.util.*;

public class ReservaRepository {
    private static final int MINIMO_RESERVAS_DESCUENTO = 3;

    private final ReservaDAO reservaDAO;
    private final List<Reserva> reservas;

    public ReservaRepository(ReservaDAO reservaDAO) {
        if (reservaDAO == null) {
            throw new IllegalArgumentException("La implementación de ReservaDAO es obligatoria.");
        }
        this.reservaDAO = reservaDAO;
        this.reservas = new ArrayList<>();
    }

    public List<Reserva> cargarTodas() throws PersistenciaException {
        reservas.clear();
        reservas.addAll(reservaDAO.obtenerTodos());
        recalcularDescuentosR4();
        return Collections.unmodifiableList(reservas);
    }

    public List<Reserva> obtenerTodas() {
        return Collections.unmodifiableList(reservas);
    }

    public boolean existeCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return false;
        }
        String codigoNormalizado = codigo.trim();
        for (Reserva r : reservas) {
            if (r.getCodigo().equalsIgnoreCase(codigoNormalizado)) {
                return true;
            }
        }
        return false;
    }

    public void insertar(Reserva reserva) throws PersistenciaException {
        if (existeCodigo(reserva.getCodigo())) {
            throw new IllegalArgumentException("Ya existe una reserva con el código " + reserva.getCodigo() + ".");
        }
        reservaDAO.insertar(reserva);
        reservas.add(reserva);
        recalcularDescuentosR4();
    }

    public void actualizar(Reserva reserva) throws PersistenciaException {
        reservaDAO.actualizar(reserva);
        for (int i = 0; i < reservas.size(); i++) {
            if (reservas.get(i).getCodigo().equalsIgnoreCase(reserva.getCodigo())) {
                reservas.set(i, reserva);
                break;
            }
        }
        recalcularDescuentosR4();
    }

    public void eliminar(String codigo) throws PersistenciaException {
        reservaDAO.eliminar(codigo);
        reservas.removeIf(r -> r.getCodigo().equalsIgnoreCase(codigo));
        recalcularDescuentosR4();
    }

    private void recalcularDescuentosR4() {
        Map<String, Integer> conteoPorHuesped = new HashMap<>();
        for (Reserva r : reservas) {
            String doc = r.getHuesped().getDocumentoIdentidad();
            conteoPorHuesped.put(doc, conteoPorHuesped.getOrDefault(doc, 0) + 1);
        }
        for (Reserva r : reservas) {
            String doc = r.getHuesped().getDocumentoIdentidad();
            int total = conteoPorHuesped.getOrDefault(doc, 0);
            r.setAplicarDescuento(total >= MINIMO_RESERVAS_DESCUENTO);
        }
    }
}