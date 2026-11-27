package cl.duoc.viviendas.conexion;

import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexion {

    public static void main(String[] args) {

        try (Connection conexion = ConexionBD.getConnection()) {

            System.out.println("¡Conexión exitosa con MySQL!");

        } catch (SQLException e) {

            System.out.println("Error de conexión: " + e.getMessage());

        }
    }
}