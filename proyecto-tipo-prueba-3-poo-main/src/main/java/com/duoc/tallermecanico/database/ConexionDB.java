package com.duoc.tallermecanico.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexionDB {
    private static final String URL = "jdbc:postgresql://localhost:5432/mi_base_javafx";
    private static final String USER = "admin";
    private static final String PASS = "TuPassword123";

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public static void main(String[] args) {
        try (
                Connection con = ConexionDB.obtenerConexion()
        ) {
            System.out.println("Exito al conectar");
            ConexionDB.crearTablaRepuestos();
        } catch (SQLException ex) {
            System.out.println("Error al conectar: " + ex);
        }
    }

    private static void crearTablaRepuestos() {
        String DDL =
                "CREATE TABLE IF NOT EXISTS repuestos ("
                        + "id SERIAL PRIMARY KEY, "
                        + "tipo VARCHAR(10) NOT NULL, "
                        + "es_original SMALLINT NOT NULL, "
                        + "descripcion VARCHAR(100) NOT NULL, "
                        + "anio_modelo INTEGER NOT NULL, "
                        + "precio DOUBLE PRECISION NOT NULL, "
                        + "es_reutilizable SMALLINT, "
                        + "tipo_filtro VARCHAR(20), "
                        + "es_radial SMALLINT, "
                        + "rodado VARCHAR(10), "
                        + "CONSTRAINT ck_rep_tipo CHECK (tipo IN ('FILTRO', 'NEUMATICO')), "
                        + "CONSTRAINT ck_rep_orig CHECK (es_original IN (0, 1)), "
                        + "CONSTRAINT ck_rep_anio CHECK (anio_modelo >= 1900), "
                        + "CONSTRAINT ck_rep_precio CHECK (precio > 0), "
                        + "CONSTRAINT ck_rep_filtro CHECK (tipo_filtro IN ('Aceite', 'Aire', 'Combustible')), "
                        + "CONSTRAINT ck_rep_rodado CHECK (rodado IN ('Aro 14', 'Aro 15', 'Aro 16'))"
                        + ")";
        try (
                Connection con = ConexionDB.obtenerConexion();
                Statement st = con.createStatement();
        ) {
            st.execute(DDL);
            System.out.println("Exito al crear Tabla de repuestos");
        } catch (SQLException ex) {
            System.out.println("Error intentando crear Tabla repuestos: " + ex.getMessage());
        }
    }

    private static void eliminarTablaRepuestos() {
        // PURGE evita que la tabla quede en la papelera de reciclaje de Oracle
        String DDL = "DROP TABLE repuestos PURGE";
        try (
                Connection con = ConexionDB.obtenerConexion();
                Statement st = con.createStatement();
        ) {
            st.execute(DDL);
            System.out.println("Exito al eliminar Tabla de repuestos");
        } catch (SQLException ex) {
            // Si la tabla no existía previamente, Oracle lanzará ORA-00942
            System.out.println("Aviso al eliminar Tabla repuestos: " + ex.getMessage());
        }
    }
}
