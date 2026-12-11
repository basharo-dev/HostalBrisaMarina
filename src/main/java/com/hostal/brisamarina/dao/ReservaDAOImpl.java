package com.hostal.brisamarina.dao;

import com.hostal.brisamarina.conexion.ConexionBD;
import com.hostal.brisamarina.model.DatosInvalidosException;
import com.hostal.brisamarina.model.Huesped;
import com.hostal.brisamarina.model.Reserva;
import com.hostal.brisamarina.model.ReservaDoble;
import com.hostal.brisamarina.model.ReservaIndividual;
import com.hostal.brisamarina.model.ReservaSuite;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReservaDAOImpl implements ReservaDAO {

    private static final String SQL_TODAS =
            "SELECT r.codigo, r.documento_huesped, r.tipo_habitacion, r.fecha_ingreso, r.noches, " +
                    "r.cantidad_huespedes, r.estado, r.tipo_cama, r.escritorio, r.configuracion_camas, " +
                    "r.vista, r.jacuzzi, r.desayuno_habitacion, " +
                    "h.nombre_completo, h.correo, " +
                    "(SELECT COUNT(*) FROM reservas r2 WHERE r2.documento_huesped = r.documento_huesped) AS total_reservas " +
                    "FROM reservas r " +
                    "INNER JOIN huespedes h ON r.documento_huesped = h.documento_identidad " +
                    "ORDER BY r.codigo";

    private static final String SQL_INSERTAR =
            "INSERT INTO reservas (codigo, documento_huesped, tipo_habitacion, fecha_ingreso, noches, " +
                    "cantidad_huespedes, estado, tipo_cama, escritorio, configuracion_camas, vista, jacuzzi, desayuno_habitacion) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR =
            "UPDATE reservas SET documento_huesped = ?, tipo_habitacion = ?, fecha_ingreso = ?, noches = ?, " +
                    "cantidad_huespedes = ?, estado = ?, tipo_cama = ?, escritorio = ?, configuracion_camas = ?, " +
                    "vista = ?, jacuzzi = ?, desayuno_habitacion = ? WHERE codigo = ?";

    private static final String SQL_ELIMINAR =
            "DELETE FROM reservas WHERE codigo = ?";

    @Override
    public List<Reserva> obtenerTodos() throws PersistenciaException {
        List<Reserva> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_TODAS);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(crearDesdeFila(rs));
            }
            return lista;
        } catch (SQLException | DatosInvalidosException | IllegalArgumentException e) {
            throw new PersistenciaException("Error al obtener las reservas: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(Reserva reserva) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {

            ps.setString(1, reserva.getCodigo());
            asignarDatos(ps, reserva, 2);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo registrar la reserva en la base de datos");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar la reserva (verifique que el código no exista).", e);
        }
    }

    @Override
    public void actualizar(Reserva reserva) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {

            asignarDatos(ps, reserva, 1);
            ps.setString(13, reserva.getCodigo());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró ninguna reserva con código " + reserva.getCodigo());
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar la reserva.", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {

            ps.setString(1, codigo);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró ninguna reserva con código " + codigo);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar la reserva.", e);
        }
    }

    private Reserva crearDesdeFila(ResultSet rs) throws SQLException, DatosInvalidosException {
        Huesped huesped = new Huesped(
                rs.getString("documento_huesped"),
                rs.getString("nombre_completo"),
                rs.getString("correo")
        );

        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo_habitacion");
        LocalDate fechaIngreso = rs.getDate("fecha_ingreso").toLocalDate();
        int noches = rs.getInt("noches");
        int cantidadHuespedes = rs.getInt("cantidad_huespedes");
        String estado = rs.getString("estado");
        boolean aplicarDescuento = rs.getInt("total_reservas") >= 3;

        String tipoLimpio = tipo == null ? "" : tipo.trim();

        if (ReservaIndividual.TIPO.equalsIgnoreCase(tipoLimpio)) {
            return new ReservaIndividual(
                    codigo, fechaIngreso, noches, cantidadHuespedes, estado, huesped, aplicarDescuento,
                    rs.getString("tipo_cama"),
                    rs.getBoolean("escritorio")
            );
        } else if (ReservaDoble.TIPO.equalsIgnoreCase(tipoLimpio)) {
            return new ReservaDoble(
                    codigo, fechaIngreso, noches, cantidadHuespedes, estado, huesped, aplicarDescuento,
                    rs.getString("configuracion_camas"),
                    rs.getString("vista")
            );
        } else if (ReservaSuite.TIPO.equalsIgnoreCase(tipoLimpio)) {
            return new ReservaSuite(
                    codigo, fechaIngreso, noches, cantidadHuespedes, estado, huesped, aplicarDescuento,
                    rs.getBoolean("jacuzzi"),
                    rs.getBoolean("desayuno_habitacion")
            );
        } else {
            throw new SQLException("Tipo de habitación no encontrada: " + tipo);
        }
    }

    private void asignarDatos(PreparedStatement ps, Reserva reserva, int inicio) throws SQLException {
        ps.setString(inicio, reserva.getHuesped().getDocumentoIdentidad());
        ps.setString(inicio + 1, reserva.getTipo());
        ps.setDate(inicio + 2, Date.valueOf(reserva.getFechaIngreso()));
        ps.setInt(inicio + 3, reserva.getNoches());
        ps.setInt(inicio + 4, reserva.getCantidadHuespedes());
        ps.setString(inicio + 5, reserva.getEstado());

        if (reserva instanceof ReservaIndividual) {
            ReservaIndividual ind = (ReservaIndividual) reserva;
            ps.setString(inicio + 6, ind.getTipoCama());
            ps.setBoolean(inicio + 7, ind.isEscritorio());
            ps.setNull(inicio + 8, Types.VARCHAR);
            ps.setNull(inicio + 9, Types.VARCHAR);
            ps.setNull(inicio + 10, Types.BOOLEAN);
            ps.setNull(inicio + 11, Types.BOOLEAN);
        } else if (reserva instanceof ReservaDoble) {
            ReservaDoble dob = (ReservaDoble) reserva;
            ps.setNull(inicio + 6, Types.VARCHAR);
            ps.setNull(inicio + 7, Types.BOOLEAN);
            ps.setString(inicio + 8, dob.getConfiguracionCamas());
            ps.setString(inicio + 9, dob.getVista());
            ps.setNull(inicio + 10, Types.BOOLEAN);
            ps.setNull(inicio + 11, Types.BOOLEAN);
        } else if (reserva instanceof ReservaSuite) {
            ReservaSuite sui = (ReservaSuite) reserva;
            ps.setNull(inicio + 6, Types.VARCHAR);
            ps.setNull(inicio + 7, Types.BOOLEAN);
            ps.setNull(inicio + 8, Types.VARCHAR);
            ps.setNull(inicio + 9, Types.VARCHAR);
            ps.setBoolean(inicio + 10, sui.isJacuzzi());
            ps.setBoolean(inicio + 11, sui.isDesayunoHabitacion());
        } else {
            throw new SQLException("Tipo de reserva no soportado: " + reserva.getTipo());
        }
    }
}