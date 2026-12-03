package cl.duoc.brisamarina.model;

/**
 * Comportamiento de las habitaciones que pueden incluir desayuno.
 */
public interface ConDesayuno {

    /** @return true si la habitación incluye desayuno. */
    boolean isDesayunoIncluido();

    /** @param desayunoIncluido true si la habitación incluye desayuno. */
    void setDesayunoIncluido(boolean desayunoIncluido);
}
