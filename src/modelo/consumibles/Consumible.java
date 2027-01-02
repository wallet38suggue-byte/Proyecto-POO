package modelo.consumibles;

import modelo.entidades.Jugador;

/**
 * Representa un consumible o modificador temporal ubicado en una celda del mapa.
 */
public class Consumible {

    public static final double FRACCION_CURACION_POCION = 0.35;

    private static int contadorId = 1;

    private final int id;
    private final int x;
    private final int y;
    private final TipoConsumible tipo;
    private final double duracionSegundos;
    private boolean activo;

    /**
     * Crea un consumible en (x, y) con la duración por defecto de su tipo.
     */
    public Consumible(int x, int y, TipoConsumible tipo) {
        this(x, y, tipo, tipo != null ? tipo.getDuracionPorDefecto() : 0.0);
    }

    /**
     * Crea un consumible en (x, y) con una duración personalizada en segundos.
     */
    public Consumible(int x, int y, TipoConsumible tipo, double duracionSegundos) {
        this.id = contadorId;
        contadorId++;
        this.x = x;
        this.y = y;
        this.tipo = tipo;
        if (duracionSegundos > 0.0) {
            this.duracionSegundos = duracionSegundos;
        } else {
            this.duracionSegundos = 0.0;
        }
        this.activo = true;
    }

    /**
     * Aplica el efecto de este consumible al jugador y marca el consumible como recogido.
     *
     * @param jugador Jugador que recoge el consumible.
     * @return true si el efecto se aplicó correctamente, false si no era válido o ya fue recogido.
     */
    public boolean aplicarEfecto(Jugador jugador) {
        if (!activo || jugador == null || !jugador.isVivo() || tipo == null) {
            return false;
        }

        if (tipo == TipoConsumible.POCION_SALUD) {
            jugador.curarFraccion(FRACCION_CURACION_POCION);
        } else if (tipo == TipoConsumible.PROPULSOR_VELOCIDAD) {
            jugador.activarPropulsorVelocidad(duracionSegundos);
        } else if (tipo == TipoConsumible.SUPERCARGADOR) {
            jugador.activarSupercargador(duracionSegundos);
        } else if (tipo == TipoConsumible.CAMUFLAJE) {
            jugador.activarCamuflaje(duracionSegundos);
        } else {
            return false;
        }

        this.activo = false;
        return true;
    }

    public int getId() {
        return id;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public TipoConsumible getTipo() {
        return tipo;
    }

    public double getDuracionSegundos() {
        return duracionSegundos;
    }

    public boolean isActivo() {
        return activo;
    }

    public boolean isRecogido() {
        return !activo;
    }

    @Override
    public String toString() {
        String estado = "Recogido";
        if (activo) {
            estado = "Activo";
        }
        return "Consumible{id=" + id + ", tipo=" + tipo + ", x=" + x + ", y=" + y
                + ", duracion=" + duracionSegundos + "s, estado=" + estado + "}";
    }
}
