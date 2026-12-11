package com.hostal.brisamarina.dao;

import com.hostal.brisamarina.conexion.ConexionBD;
import com.hostal.brisamarina.model.DatosInvalidosException;
import com.hostal.brisamarina.model.Huesped;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class HuespedDAOImpl implements HuespedDAO {

    private static final String SQL_TODOS =
            "SELECT documento_identidad, nombre_completo, correo FROM huespedes ORDER BY nombre_completo";

    private static final String SQL_POR_DOCUMENTO =
            "SELECT documento_identidad, nombre_completo, correo FROM huespedes WHERE documento_identidad = ?";

    private static final String SQL_INSERTAR =
            "INSERT INTO huespedes (documento_identidad, nombre_completo, correo) VALUES (?, ?, ?)";

    private static final String SQL_ACTUALIZAR =
            "UPDATE huespedes SET nombre_completo = ?, correo = ? WHERE documento_identidad = ?";

    @Override
    public List<Huesped> obtenerTodos() throws PersistenciaException {
        List<Huesped> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_TODOS);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(crearDesdeFila(rs));
            }
            return lista;
        } catch (SQLException | DatosInvalidosException e) {
            throw new PersistenciaException("Error al obtener los huéspedes: " + e.getMessage(), e);
        }
    }

    @Override
    public Huesped buscarPorDocumento(String documentoIdentidad) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_POR_DOCUMENTO)) {

            ps.setString(1, documentoIdentidad);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return crearDesdeFila(rs);
                }
                return null;
            }
        } catch (SQLException | DatosInvalidosException e) {
            throw new PersistenciaException("Error al buscar el huésped: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(Huesped huesped) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {

            ps.setString(1, huesped.getDocumentoIdentidad());
            ps.setString(2, huesped.getNombreCompleto());
            ps.setString(3, huesped.getCorreo());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo registrar el huésped en la base de datos.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el huésped (verifique que el documento no esté duplicado).", e);
        }
    }

    @Override
    public void actualizar(Huesped huesped) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {

            ps.setString(1, huesped.getNombreCompleto());
            ps.setString(2, huesped.getCorreo());
            ps.setString(3, huesped.getDocumentoIdentidad());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró el huésped con documento " + huesped.getDocumentoIdentidad());
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el huésped.", e);
        }
    }

    private Huesped crearDesdeFila(ResultSet rs) throws SQLException, DatosInvalidosException {
        return new Huesped(
                rs.getString("documento_identidad"),
                rs.getString("nombre_completo"),
                rs.getString("correo")
        );
    }
}