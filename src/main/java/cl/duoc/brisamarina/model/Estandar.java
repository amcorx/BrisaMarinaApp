package cl.duoc.brisamarina.model;

/**
 * Habitación estándar del hotel.
 * <p>
 * Costo por noche: base de $60.000; si tiene más de 2 camas, se incrementa en un 10%.
 */
public class Estandar extends Habitacion {

    public static final String TIPO = "Estándar";
    private static final double COSTO_BASE = 60000;
    private static final double RECARGO_CAMAS = 0.10;

    private int camas;

    public Estandar(String codigo, int capacidad, double superficie, int camas) {
        super(codigo, capacidad, superficie);
        setCamas(camas);
    }

    public int getCamas() {
        return camas;
    }

    /** @param camas cantidad de camas, mayor que cero. */
    public void setCamas(int camas) {
        if (camas <= 0) {
            throw new IllegalArgumentException("La cantidad de camas debe ser mayor que cero.");
        }
        this.camas = camas;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoNoche() {
        double costo = COSTO_BASE;
        if (camas > 2) {
            costo += COSTO_BASE * RECARGO_CAMAS;
        }
        return costo;
    }
}
