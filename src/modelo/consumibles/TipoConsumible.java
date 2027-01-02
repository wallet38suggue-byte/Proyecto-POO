package modelo.consumibles;

/**
 * Tipos de consumibles y modificadores (bonus) que pueden aparecer
 * al destruir bloques destructibles del laberinto.
 */
public enum TipoConsumible {
    POCION_SALUD,
    PROPULSOR_VELOCIDAD,
    SUPERCARGADOR,
    CAMUFLAJE;

    /**
     * Devuelve la duración por defecto en segundos del efecto (0 si es instantáneo).
     */
    public double getDuracionPorDefecto() {
        if (this == POCION_SALUD) {
            return 0.0;
        } else if (this == PROPULSOR_VELOCIDAD) {
            return 6.0;
        } else if (this == SUPERCARGADOR) {
            return 5.0;
        } else if (this == CAMUFLAJE) {
            return 6.0;
        }
        return 0.0;
    }
}
