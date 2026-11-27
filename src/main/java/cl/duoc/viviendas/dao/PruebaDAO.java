
package cl.duoc.viviendas.dao;

import cl.duoc.viviendas.model.Casa;
import cl.duoc.viviendas.model.Departamento;
import cl.duoc.viviendas.model.Vivienda;

import java.util.List;

public class PruebaDAO {

    public static void main(String[] args) throws PersistenciaException {

        // Crear el DAO
        ViviendaDAOMySQL dao = new ViviendaDAOMySQL();

        // 1. READ: consultar viviendas existentes
        System.out.println("===== 1. CONSULTAR VIVIENDAS =====");

        List<Vivienda> viviendas = dao.obtenerTodos();

        System.out.println("Viviendas encontradas: " + viviendas.size());

        for (Vivienda v : viviendas) {
            System.out.println(
                    v.getId() + " | " +
                            v.getTipo() + " | " +
                            v.getCodigo()
            );
        }

        // 2. CREATE: insertar una Casa
        System.out.println("\n===== 2. INSERTAR CASA =====");

        Casa casa = new Casa(
                "TEST-CASA-EP3",
                90,
                3,
                true
        );

        dao.insertar(casa);

        System.out.println("Casa insertada. ID: " + casa.getId());

        // 3. CREATE: insertar un Departamento
        System.out.println("\n===== 3. INSERTAR DEPARTAMENTO =====");

        Departamento departamento = new Departamento(
                "TEST-DEPTO-EP3",
                75,
                2,
                4,
                true,
                true
        );

        dao.insertar(departamento);

        System.out.println(
                "Departamento insertado. ID: " + departamento.getId()
        );

        // 4. READ: comprobar los registros insertados
        System.out.println("\n===== 4. CONSULTAR REGISTROS =====");

        viviendas = dao.obtenerTodos();

        for (Vivienda v : viviendas) {
            System.out.println(
                    v.getId() + " | " +
                            v.getTipo() + " | " +
                            v.getCodigo()
            );
        }

        // 5. UPDATE: modificar la Casa
        System.out.println("\n===== 5. ACTUALIZAR CASA =====");

        casa.setSuperficie(95);
        casa.setPatio(false);

        dao.actualizar(casa);

        System.out.println("Casa actualizada correctamente.");

        // 6. READ: comprobar la modificación
        System.out.println("\n===== 6. COMPROBAR ACTUALIZACION =====");

        viviendas = dao.obtenerTodos();

        for (Vivienda v : viviendas) {

            if (v.getId() == casa.getId()) {

                Casa casaActualizada = (Casa) v;

                System.out.println(
                        "Superficie: " + casaActualizada.getSuperficie()
                );

                System.out.println(
                        "Tiene patio: " + casaActualizada.isPatio()
                );
            }
        }

        // 7. DELETE: eliminar los registros de prueba
        System.out.println("\n===== 7. ELIMINAR REGISTROS =====");

        dao.eliminar(casa.getId());
        dao.eliminar(departamento.getId());

        System.out.println("Registros de prueba eliminados.");

        // 8. READ: comprobación final
        System.out.println("\n===== 8. CONSULTA FINAL =====");

        viviendas = dao.obtenerTodos();

        System.out.println(
                "Viviendas restantes: " + viviendas.size()
        );

        System.out.println("\n===== PRUEBA CRUD FINALIZADA =====");
    }
}
