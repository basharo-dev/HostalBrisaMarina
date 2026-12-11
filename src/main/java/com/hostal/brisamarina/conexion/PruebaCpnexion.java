package com.hostal.brisamarina.conexion;

import java.sql.Connection;
import java.sql.SQLException;

public class PruebaCpnexion {
    public static void main(String[] args) {
        try(Connection con = ConexionBD.getConnection()) {
            System.out.println("Conexion OK " + con.getMetaData().getDatabaseProductName());
        } catch (SQLException e) {
            System.out.println("No Conectado: " + e.getMessage());
        }
    }
}
