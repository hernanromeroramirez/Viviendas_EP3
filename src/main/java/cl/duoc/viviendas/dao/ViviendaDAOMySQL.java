package cl.duoc.viviendas.dao;

import cl.duoc.viviendas.conexion.ConexionBD;
import cl.duoc.viviendas.model.Casa;
import cl.duoc.viviendas.model.Departamento;
import cl.duoc.viviendas.model.Vivienda;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ViviendaDAOMySQL implements ViviendaDAO {

    // CONSULTAR TODAS LAS VIVIENDAS
    @Override
    public List<Vivienda> obtenerTodos() throws PersistenciaException {

        String sql = """
                SELECT v.*, t.descripcion
                FROM vivienda v
                INNER JOIN tipo_vivienda t
                ON v.id_tipo = t.id_tipo
                ORDER BY v.id
                """;

        List<Vivienda> viviendas = new ArrayList<>();

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                int id = rs.getInt("id");
                String codigo = rs.getString("codigo");
                double superficie = rs.getDouble("superficie");
                int habitaciones = rs.getInt("habitaciones");
                String tipo = rs.getString("descripcion");

                Vivienda vivienda;

                if ("Departamento".equals(tipo)) {

                    Departamento departamento = new Departamento(
                            codigo,
                            superficie,
                            habitaciones,
                            rs.getInt("piso"),
                            rs.getBoolean("gasto_comun_al_dia"),
                            rs.getBoolean("estacionamiento")
                    );

                    vivienda = departamento;

                } else if ("Casa".equals(tipo)) {

                    vivienda = new Casa(
                            codigo,
                            superficie,
                            habitaciones,
                            rs.getBoolean("patio")
                    );

                } else {
                    throw new PersistenciaException(
                            "Tipo de vivienda desconocido: " + tipo
                    );
                }

                vivienda.setId(id);
                viviendas.add(vivienda);
            }

            return viviendas;

        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException(
                    "Error al obtener las viviendas.", e
            );
        }
    }

    // INSERTAR UNA VIVIENDA
    @Override
    public void insertar(Vivienda vivienda) throws PersistenciaException {

        String sql = """
                INSERT INTO vivienda
                (id_tipo, codigo, superficie, habitaciones,
                 piso, gasto_comun_al_dia, estacionamiento, patio)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(
                     sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {

            configurarDatos(ps, vivienda);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    vivienda.setId(rs.getInt(1));
                } else {
                    throw new SQLException(
                            "No se pudo obtener el identificador generado."
                    );
                }
            }

        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException(
                    "Error al insertar la vivienda.", e
            );
        }
    }

    // ACTUALIZAR UNA VIVIENDA

    @Override
    public void actualizar(Vivienda vivienda) throws PersistenciaException {

        String sql = """
            UPDATE vivienda
            SET id_tipo = ?, codigo = ?, superficie = ?,
                habitaciones = ?, piso = ?, gasto_comun_al_dia = ?,
                estacionamiento = ?, patio = ?
            WHERE id = ?
            """;

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            configurarDatos(ps, vivienda);
            ps.setInt(9, vivienda.getId());

            int filas = ps.executeUpdate();

            if (filas == 0) {
                throw new PersistenciaException(
                        "No existe una vivienda con el ID indicado."
                );
            }

        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException(
                    "Error al actualizar la vivienda.", e
            );
        }
    }


    // ELIMINAR UNA VIVIENDA
    @Override
    public void eliminar(int id) throws PersistenciaException {

        String sql = "DELETE FROM vivienda WHERE id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);

            int filas = ps.executeUpdate();

            if (filas == 0) {
                throw new PersistenciaException(
                        "No existe una vivienda con el ID indicado."
                );
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al eliminar la vivienda.", e
            );
        }
    }

    // CONFIGURAR LOS DATOS SEGÚN EL TIPO DE VIVIENDA
    private void configurarDatos(
            PreparedStatement ps,
            Vivienda vivienda
    ) throws SQLException {

        if (vivienda instanceof Departamento departamento) {

            ps.setInt(1, 1);
            ps.setString(2, vivienda.getCodigo());
            ps.setDouble(3, vivienda.getSuperficie());
            ps.setInt(4, vivienda.getHabitaciones());

            ps.setInt(5, departamento.getPiso());
            ps.setBoolean(6, departamento.isGastoComunAlDia());
            ps.setBoolean(7, departamento.isEstacionamiento());
            ps.setNull(8, Types.BOOLEAN);

        } else if (vivienda instanceof Casa casa) {

            ps.setInt(1, 2);
            ps.setString(2, vivienda.getCodigo());
            ps.setDouble(3, vivienda.getSuperficie());
            ps.setInt(4, vivienda.getHabitaciones());

            ps.setNull(5, Types.INTEGER);
            ps.setNull(6, Types.BOOLEAN);
            ps.setNull(7, Types.BOOLEAN);
            ps.setBoolean(8, casa.isPatio());

        } else {
            throw new IllegalArgumentException(
                    "Tipo de vivienda no compatible."
            );
        }
    }
}

