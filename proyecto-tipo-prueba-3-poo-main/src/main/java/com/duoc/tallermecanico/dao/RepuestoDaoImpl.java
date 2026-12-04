package com.duoc.tallermecanico.dao;

import com.duoc.tallermecanico.database.ConexionDB;
import com.duoc.tallermecanico.model.Filtro;
import com.duoc.tallermecanico.model.Neumatico;
import com.duoc.tallermecanico.model.Repuesto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class RepuestoDaoImpl implements RepuestoDao {

    private static final String COLUMNAS =
            "id, tipo, es_original, descripcion, anio_modelo, precio, "
                    + "es_reutilizable, tipo_filtro, es_radial, rodado";

    private static final String LISTAR = "SELECT " + COLUMNAS + " FROM repuestos ORDER BY id";

    private static final String BUSCAR_POR_ID = "SELECT " + COLUMNAS + " FROM repuestos WHERE id = ?";

    private static final String CREAR = "INSERT INTO repuestos "
            + "(tipo, es_original, descripcion, anio_modelo, precio, "
            + "es_reutilizable, tipo_filtro, es_radial, rodado) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String ACTUALIZAR = "UPDATE repuestos SET "
            + "tipo = ?, es_original = ?, descripcion = ?, anio_modelo = ?, precio = ?, "
            + "es_reutilizable = ?, tipo_filtro = ?, es_radial = ?, rodado = ? "
            + "WHERE id = ?";

    private static final String ELIMINAR = "DELETE FROM repuestos WHERE id = ?";

    @Override
    public List<Repuesto> obtenerRepuestos() throws RepuestoDaoException {
        List<Repuesto> listado = new ArrayList<>();
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                listado.add(mapear(rs));
            }
        } catch (SQLException | IllegalArgumentException ex) {
            throw new RepuestoDaoException("Error al listar repuestos: " + ex.getMessage());
        }
        return listado;
    }

    @Override
    public Repuesto obtenerRepuestoPorId(Long id) throws RepuestoDaoException {
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(BUSCAR_POR_ID)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException | IllegalArgumentException ex) {
            throw new RepuestoDaoException("Error al buscar el repuesto: " + ex.getMessage());
        }
    }

    @Override
    public void crearRepuesto(Repuesto repuesto) throws RepuestoDaoException {
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(CREAR)) {
            llenarParametros(ps, repuesto);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RepuestoDaoException("Error al crear el repuesto: " + ex.getMessage());
        }
    }

    @Override
    public void actualizarRepuesto(Long id, Repuesto repuesto) throws RepuestoDaoException {
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(ACTUALIZAR)) {
            llenarParametros(ps, repuesto);
            ps.setLong(10, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RepuestoDaoException("Error al actualizar el repuesto: " + ex.getMessage());
        }
    }

    @Override
    public void eliminarRepuestoPorId(Long id) throws RepuestoDaoException {
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(ELIMINAR)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RepuestoDaoException("Error al eliminar el repuesto: " + ex.getMessage());
        }
    }

    // Convierte una fila en Filtro o Neumatico según la columna TIPO
    private Repuesto mapear(ResultSet rs) throws SQLException {
        long id = rs.getLong("id");
        String tipo = rs.getString("tipo");
        boolean esOriginal = rs.getInt("es_original") == 1;
        String descripcion = rs.getString("descripcion");
        int anio = rs.getInt("anio_modelo");
        double precio = rs.getDouble("precio");

        if ("FILTRO".equals(tipo)) {
            boolean esReutilizable = rs.getInt("es_reutilizable") == 1;
            String tipoFiltro = rs.getString("tipo_filtro");
            return new Filtro(id, esOriginal, descripcion, anio, precio, esReutilizable, tipoFiltro);
        } else if ("NEUMATICO".equals(tipo)) {
            boolean esRadial = rs.getInt("es_radial") == 1;
            String rodado = rs.getString("rodado");
            return new Neumatico(id, esOriginal, descripcion, anio, precio, esRadial, rodado);
        }
        throw new IllegalArgumentException("Tipo de repuesto desconocido en la BD: " + tipo);
    }

    // Parámetros 1 a 9, compartidos por INSERT y UPDATE
    private void llenarParametros(PreparedStatement ps, Repuesto r) throws SQLException {
        ps.setInt(2, r.isEsOriginal() ? 1 : 0);
        ps.setString(3, r.getDescripcion());
        ps.setInt(4, r.getAnioModeloCompatible());
        ps.setDouble(5, r.getPrecio());

        if (r instanceof Filtro f) {
            ps.setString(1, "FILTRO");
            ps.setInt(6, f.isEsReutilizable() ? 1 : 0);
            ps.setString(7, f.getTipoFiltro());
            ps.setNull(8, Types.NUMERIC);
            ps.setNull(9, Types.VARCHAR);
        } else if (r instanceof Neumatico n) {
            ps.setString(1, "NEUMATICO");
            ps.setNull(6, Types.NUMERIC);
            ps.setNull(7, Types.VARCHAR);
            ps.setInt(8, n.isEsRadial() ? 1 : 0);
            ps.setString(9, n.getRodado());
        } else {
            throw new IllegalArgumentException("Tipo de repuesto no soportado.");
        }
    }
}