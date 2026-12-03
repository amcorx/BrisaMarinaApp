package cl.duoc.brisamarina.dao;

import cl.duoc.brisamarina.conexion.ConexionBD;
import cl.duoc.brisamarina.model.Estandar;
import cl.duoc.brisamarina.model.Habitacion;
import cl.duoc.brisamarina.model.Suite;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HabitacionDAOImpl implements HabitacionDAO{

    private static final int TIPO_SUITE = 1;
    private static final int TIPO_ESTANDAR = 2;

    private static final String SQL_OBTENER_TODOS =
            "SELECT id, id_tipo, codigo, capacidad, superficie, "
                    + "vista, reserva_anticipada, desayuno_incluido, camas "
                    + "FROM habitacion ORDER BY id";

    private static final String SQL_INSERTAR =
            "INSERT INTO habitacion (id_tipo, codigo, capacidad, superficie, "
                    + "vista, reserva_anticipada, desayuno_incluido, camas) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR =
            "UPDATE habitacion SET codigo = ?, capacidad = ?, superficie = ?, "
                    + "vista = ?, reserva_anticipada = ?, desayuno_incluido = ?, camas = ? "
                    + "WHERE id = ?";

    private static final String SQL_ELIMINAR =
            "DELETE FROM habitacion WHERE id = ?";

    @Override
    public List<Habitacion> obtenerTodos() throws PersistenciaException {
        List<Habitacion> habitaciones = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_OBTENER_TODOS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                habitaciones.add(crearDesdeFila(rs));
            }
            return habitaciones;
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible obtener las habitaciones. "
                            + "Verifica la conexión con la base de datos.", e);
        }

    }

    /** Reconstruye una fila del ResultSet como Suite o Estandar, con su id. */
    private Habitacion crearDesdeFila(ResultSet rs) throws SQLException {
        int idTipo = rs.getInt("id_tipo");
        String codigo = rs.getString("codigo");
        int capacidad = rs.getInt("capacidad");
        double superficie = rs.getDouble("superficie");
        Habitacion habitacion;
        if (idTipo == TIPO_SUITE) {
            habitacion = new Suite(codigo, capacidad, superficie,
                    rs.getString("vista"),
                    rs.getInt("reserva_anticipada") == 1,
                    rs.getInt("desayuno_incluido") == 1);
        } else if (idTipo == TIPO_ESTANDAR) {
            habitacion = new Estandar(codigo, capacidad, superficie, rs.getInt("camas"));
        } else {
            throw new SQLException("Tipo de habitación desconocido: " + idTipo);
        }
        habitacion.setId(rs.getInt("id"));
        return habitacion;
    }

    @Override
    public void insertar(Habitacion habitacion) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            ps.setInt(1, idTipoDe(habitacion));
            asignarDatos(ps, habitacion, 2); // parámetros 2 al 8
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible registrar la habitación "
                            + habitacion.getCodigo() + ".", e);
        }
    }

    /** @return el id_tipo que corresponde a la clase del objeto. */
    private int idTipoDe(Habitacion habitacion) {
        return (habitacion instanceof Suite) ? TIPO_SUITE : TIPO_ESTANDAR;
    }

    /**
     * Asigna, a partir de la posición indicada, los 7 parámetros comunes
     * a INSERT y UPDATE:
     * codigo, capacidad, superficie, vista, reserva_anticipada, desayuno_incluido, camas.
     * Las columnas que no corresponden al tipo quedan en NULL.
     */
    private void asignarDatos(PreparedStatement ps, Habitacion h, int inicio)
            throws SQLException {
        ps.setString(inicio, h.getCodigo());
        ps.setInt(inicio + 1, h.getCapacidad());
        ps.setDouble(inicio + 2, h.getSuperficie());
        if (h instanceof Suite suite) {
            ps.setString(inicio + 3, suite.getVista());
            ps.setInt(inicio + 4, suite.isReservaAnticipada() ? 1 : 0);
            ps.setInt(inicio + 5, suite.isDesayunoIncluido() ? 1 : 0);
            ps.setNull(inicio + 6, Types.INTEGER);
        } else if (h instanceof Estandar estandar) {
            ps.setNull(inicio + 3, Types.VARCHAR);
            ps.setNull(inicio + 4, Types.INTEGER);
            ps.setNull(inicio + 5, Types.INTEGER);
            ps.setInt(inicio + 6, estandar.getCamas());
        }
    }




    @Override
    public void actualizar(Habitacion habitacion) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            asignarDatos(ps, habitacion, 1); // parámetros 1 al 7
            ps.setInt(8, habitacion.getId());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException(
                        "No fue posible actualizar la habitación: "
                                + "ya no existe en la base de datos.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible actualizar la habitación "
                            + habitacion.getCodigo() + ".", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar la habitación.", e);
        }
    }
}
