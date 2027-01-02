package modelo.consumibles;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import modelo.entidades.Jugador;

/**
 * Gestiona la aparición aleatoria de consumibles al destruir bloques,
 * su recolección por los jugadores y la expiración de los efectos temporales.
 */
public class GestorConsumibles {

    public static final double PROBABILIDAD_POR_DEFECTO = 0.35;

    private final List<Consumible> consumibles;
    private double probabilidadAparicion;
    private final Random random;

    public GestorConsumibles() {
        this(PROBABILIDAD_POR_DEFECTO);
    }

    public GestorConsumibles(double probabilidadAparicion) {
        this.consumibles = new ArrayList<>();
        this.random = new Random();
        setProbabilidadAparicion(probabilidadAparicion);
    }

    /**
     * Evalúa si al destruirse un BLOQUE_DESTRUCTIBLE en (x, y) aparece un consumible aleatorio.
     *
     * @param x Columna del bloque destruido.
     * @param y Fila del bloque destruido.
     * @return El Consumible generado si se cumplió la probabilidad, o null si no apareció ninguno.
     */
    public Consumible intentarGenerarAlRomperBloque(int x, int y) {
        if (hayConsumibleActivoEn(x, y)) {
            return null;
        }

        double tirada = random.nextDouble();
        if (tirada >= probabilidadAparicion) {
            return null;
        }

        TipoConsumible[] tipos = TipoConsumible.values();
        int indiceAleatorio = random.nextInt(tipos.length);
        TipoConsumible tipoElegido = tipos[indiceAleatorio];

        Consumible nuevo = new Consumible(x, y, tipoElegido);
        consumibles.add(nuevo);
        return nuevo;
    }

    /**
     * Agrega manualmente un consumible al mapa (útil para pruebas o eventos especiales).
     */
    public void agregarConsumible(Consumible consumible) {
        if (consumible != null) {
            consumibles.add(consumible);
        }
    }

    /**
     * Comprueba si existe un consumible activo en las coordenadas (x, y).
     */
    public boolean hayConsumibleActivoEn(int x, int y) {
        for (int i = 0; i < consumibles.size(); i++) {
            Consumible c = consumibles.get(i);
            if (c.isActivo() && c.getX() == x && c.getY() == y) {
                return true;
            }
        }
        return false;
    }

    /**
     * Verifica si un jugador vivo está sobre la celda de un consumible activo.
     * Si existe, lo recoge y aplica su efecto inmediatamente.
     *
     * @param jugador Jugador a evaluar.
     * @return El Consumible recogido y aplicado, o null si no había ninguno en su celda.
     */
    public Consumible procesarRecoleccion(Jugador jugador) {
        if (jugador == null || !jugador.isVivo()) {
            return null;
        }

        int celdaX = jugador.getCeldaX();
        int celdaY = jugador.getCeldaY();

        for (int i = 0; i < consumibles.size(); i++) {
            Consumible c = consumibles.get(i);
            if (c.isActivo() && c.getX() == celdaX && c.getY() == celdaY) {
                boolean aplicado = c.aplicarEfecto(jugador);
                if (aplicado) {
                    return c;
                }
            }
        }

        return null;
    }

    /**
     * Evalúa la recolección de consumibles para todos los jugadores vivos.
     */
    public List<Consumible> procesarRecoleccionTodos(List<Jugador> jugadores) {
        List<Consumible> recogidos = new ArrayList<>();
        if (jugadores == null) {
            return recogidos;
        }

        for (int i = 0; i < jugadores.size(); i++) {
            Consumible c = procesarRecoleccion(jugadores.get(i));
            if (c != null) {
                recogidos.add(c);
            }
        }

        return recogidos;
    }

    /**
     * Actualiza los temporizadores de efectos temporales (PROPULSOR_VELOCIDAD,
     * SUPERCARGADOR y CAMUFLAJE) para todos los jugadores y los revierte al expirar.
     *
     * @param jugadores     Lista de jugadores de la partida.
     * @param deltaSegundos Tiempo transcurrido en segundos desde el último tick.
     */
    public void actualizarEfectos(List<Jugador> jugadores, double deltaSegundos) {
        if (jugadores == null || deltaSegundos <= 0.0) {
            return;
        }

        for (int i = 0; i < jugadores.size(); i++) {
            Jugador jugador = jugadores.get(i);
            if (jugador != null) {
                jugador.actualizarEfectosTemporales(deltaSegundos);
            }
        }
    }

    /**
     * Devuelve una lista con todos los consumibles que siguen activos en el mapa.
     */
    public List<Consumible> getConsumiblesActivos() {
        List<Consumible> activos = new ArrayList<>();
        for (int i = 0; i < consumibles.size(); i++) {
            Consumible c = consumibles.get(i);
            if (c.isActivo()) {
                activos.add(c);
            }
        }
        return activos;
    }

    public double getProbabilidadAparicion() {
        return probabilidadAparicion;
    }

    public void setProbabilidadAparicion(double probabilidadAparicion) {
        if (probabilidadAparicion < 0.0) {
            this.probabilidadAparicion = 0.0;
        } else if (probabilidadAparicion > 1.0) {
            this.probabilidadAparicion = 1.0;
        } else {
            this.probabilidadAparicion = probabilidadAparicion;
        }
    }
}
