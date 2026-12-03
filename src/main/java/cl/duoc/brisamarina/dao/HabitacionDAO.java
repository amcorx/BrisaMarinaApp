package cl.duoc.brisamarina.dao;

import cl.duoc.brisamarina.model.Habitacion;

import java.util.List;

/**
 * Operaciones de almacenamiento que utiliza la ventana.
 * <p>
 * Si una operación no puede completarse, debe lanzar PersistenciaException con un
 * mensaje que indique qué operación falló; la ventana muestra ese mensaje en el
 * área de mensajes.
 */
public interface HabitacionDAO {

    /**
     * @return todas las habitaciones almacenadas, cada una como objeto de su tipo
     *         (Suite o Estandar), con todos sus datos y su identificador.
     */
    List<Habitacion> obtenerTodos() throws PersistenciaException;

    /**
     * Guarda una habitación nueva con todos sus datos, incluidos los propios de su tipo.
     * El identificador lo genera la base de datos.
     */
    void insertar(Habitacion habitacion) throws PersistenciaException;

    /**
     * Modifica todos los datos de la habitación que tiene el mismo identificador,
     * incluidos los propios de su tipo.
     */
    void actualizar(Habitacion habitacion) throws PersistenciaException;

    /**
     * Elimina la habitación con el identificador indicado.
     */
    void eliminar(int id) throws PersistenciaException;
}
