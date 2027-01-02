package modelo.entidades;

/**
 * Representa las cuatro direcciones cardinales de movimiento y disparo.
 */
public enum Direccion {
    ARRIBA,
    ABAJO,
    IZQUIERDA,
    DERECHA;

    /**
     * Desplazamiento horizontal en la matriz según la dirección.
     */
    public int getDeltaX() {
        if (this == IZQUIERDA) {
            return -1;
        } else if (this == DERECHA) {
            return 1;
        }
        return 0;
    }

    /**
     * Desplazamiento vertical en la matriz según la dirección.
     */
    public int getDeltaY() {
        if (this == ARRIBA) {
            return -1;
        } else if (this == ABAJO) {
            return 1;
        }
        return 0;
    }
}
