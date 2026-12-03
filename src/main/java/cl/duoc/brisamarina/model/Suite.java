package cl.duoc.brisamarina.model;

/**
 * Suite del hotel.
 * <p>
 * Costo por noche: base de $120.000; si no es reserva anticipada, se incrementa en un 20%.
 */
public class Suite extends Habitacion implements ConDesayuno {

    public static final String TIPO = "Suite";
    private static final double COSTO_BASE = 120000;
    private static final double RECARGO_SIN_ANTICIPACION = 0.20;

    private String vista;
    private boolean reservaAnticipada;
    private boolean desayunoIncluido;

    public Suite(String codigo, int capacidad, double superficie, String vista,
                 boolean reservaAnticipada, boolean desayunoIncluido) {
        super(codigo, capacidad, superficie);
        setVista(vista);
        this.reservaAnticipada = reservaAnticipada;
        this.desayunoIncluido = desayunoIncluido;
    }

    public String getVista() {
        return vista;
    }

    /** @param vista no puede ser nula ni vacía. */
    public void setVista(String vista) {
        if (vista == null || vista.isBlank()) {
            throw new IllegalArgumentException("La vista no puede estar vacía.");
        }
        this.vista = vista.trim();
    }

    public boolean isReservaAnticipada() {
        return reservaAnticipada;
    }

    public void setReservaAnticipada(boolean reservaAnticipada) {
        this.reservaAnticipada = reservaAnticipada;
    }

    @Override
    public boolean isDesayunoIncluido() {
        return desayunoIncluido;
    }

    @Override
    public void setDesayunoIncluido(boolean desayunoIncluido) {
        this.desayunoIncluido = desayunoIncluido;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoNoche() {
        double costo = COSTO_BASE;
        if (!reservaAnticipada) {
            costo += COSTO_BASE * RECARGO_SIN_ANTICIPACION;
        }
        return costo;
    }
}
