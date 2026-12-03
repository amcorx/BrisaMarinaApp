package cl.duoc.brisamarina.model;

/**
 * Datos comunes de todas las habitaciones del hotel.
 * <p>
 * El identificador (id) vale 0 mientras la habitación no ha sido almacenada.
 * Los métodos set rechazan los datos inválidos con una IllegalArgumentException
 * cuyo mensaje explica el motivo.
 */
public abstract class Habitacion {

    public static final int CAPACIDAD_MINIMA = 1;
    public static final int CAPACIDAD_MAXIMA = 6;

    private int id;
    private String codigo;
    private int capacidad;
    private double superficie;

    protected Habitacion(String codigo, int capacidad, double superficie) {
        setCodigo(codigo);
        setCapacidad(capacidad);
        setSuperficie(superficie);
    }

    /** @return identificador de la habitación (0 si aún no ha sido almacenada). */
    public int getId() {
        return id;
    }

    /** @param id identificador asignado al almacenar la habitación (no negativo). */
    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    /** @param codigo no puede ser nulo ni vacío. */
    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código no puede estar vacío.");
        }
        this.codigo = codigo.trim();
    }

    public int getCapacidad() {
        return capacidad;
    }

    /** @param capacidad cantidad de huéspedes, entre 1 y 6. */
    public void setCapacidad(int capacidad) {
        if (capacidad < CAPACIDAD_MINIMA || capacidad > CAPACIDAD_MAXIMA) {
            throw new IllegalArgumentException("La capacidad debe estar entre 1 y 6 huéspedes.");
        }
        this.capacidad = capacidad;
    }

    public double getSuperficie() {
        return superficie;
    }

    /** @param superficie en metros cuadrados, mayor que cero. */
    public void setSuperficie(double superficie) {
        if (superficie <= 0) {
            throw new IllegalArgumentException("La superficie debe ser mayor que cero.");
        }
        this.superficie = superficie;
    }

    /** @return tipo de la habitación: "Suite" o "Estándar". */
    public abstract String getTipo();

    /** @return costo por noche, en pesos. */
    public abstract double calcularCostoNoche();
}
