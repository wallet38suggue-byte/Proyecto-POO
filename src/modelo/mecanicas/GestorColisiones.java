package modelo.mecanicas;

import java.util.ArrayList;
import java.util.List;
import modelo.consumibles.Consumible;
import modelo.consumibles.GestorConsumibles;
import modelo.entidades.Jugador;
import modelo.entidades.Proyectil;
import modelo.mapa.Cristal;
import modelo.mapa.Mapa;
import modelo.mapa.TipoCelda;

/**
 * Gestiona las colisiones físicas entre proyectiles, celdas del mapa,
 * jugadores rivales, cristales y consumibles en el suelo.
 */
public class GestorColisiones {

    public static final double RADIO_IMPACTO_JUGADOR = 0.6;

    private GestorConsumibles gestorConsumibles;

    public GestorColisiones() {
        this.gestorConsumibles = null;
    }

    public GestorColisiones(GestorConsumibles gestorConsumibles) {
        this.gestorConsumibles = gestorConsumibles;
    }

    public GestorConsumibles getGestorConsumibles() {
        return gestorConsumibles;
    }

    public void setGestorConsumibles(GestorConsumibles gestorConsumibles) {
        this.gestorConsumibles = gestorConsumibles;
    }

    /**
     * Evalúa la colisión de un proyectil activo contra el mapa y contra los jugadores rivales.
     *
     * Reglas:
     * - Contra MURO_FIJO, TRAMPA_MURO o NUCLEO_ENERGIA: el proyectil se destruye.
     * - Contra BLOQUE_DESTRUCTIBLE: destruye el bloque (pasa a PASILLO). Si esPerforante
     *   es false, destruye el proyectil; si es true, continúa avanzando.
     * - Contra un Jugador rival vivo: aplica daño respetando el escudo temporal del Tanque,
     *   derrama cristales si el rival muere y destruye el proyectil.
     *
     * @param proyectil Proyectil a evaluar.
     * @param mapa      Mapa actual del juego.
     * @param jugadores Lista de jugadores en la partida.
     * @return true si ocurrió algún impacto relevante, false en caso contrario.
     */
    public boolean procesarColisionProyectil(Proyectil proyectil, Mapa mapa, List<Jugador> jugadores) {
        if (proyectil == null || !proyectil.isActiva() || mapa == null) {
            return false;
        }

        int celdaX = proyectil.getCeldaX();
        int celdaY = proyectil.getCeldaY();

        if (!mapa.esCoordenadaValida(celdaX, celdaY)) {
            proyectil.destruir();
            return true;
        }

        TipoCelda celda = mapa.getCelda(celdaX, celdaY);
        if (celda == TipoCelda.MURO_FIJO || celda == TipoCelda.TRAMPA_MURO || celda == TipoCelda.NUCLEO_ENERGIA) {
            proyectil.destruir();
            return true;
        }

        boolean impactoBloque = false;
        if (celda == TipoCelda.BLOQUE_DESTRUCTIBLE) {
            boolean destruido = mapa.destruirBloque(celdaX, celdaY);
            if (destruido && gestorConsumibles != null) {
                gestorConsumibles.intentarGenerarAlRomperBloque(celdaX, celdaY);
            }
            proyectil.registrarBloqueAtravesado();
            impactoBloque = true;
            if (!proyectil.esPerforante()) {
                proyectil.destruir();
                return true;
            }
        }

        if (jugadores != null) {
            for (int i = 0; i < jugadores.size(); i++) {
                Jugador objetivo = jugadores.get(i);
                if (esImpactoContraRival(proyectil, objetivo)) {
                    objetivo.recibirDanio(proyectil.getDanio());
                    if (!objetivo.isVivo()) {
                        objetivo.derramarCristales(mapa);
                    }
                    proyectil.destruir();
                    return true;
                }
            }
        }

        return impactoBloque;
    }

    /**
     * Avanza todos los proyectiles activos, evalúa sus colisiones y elimina los inactivos.
     *
     * @param proyectiles Lista mutable de proyectiles activos en la partida.
     * @param mapa        Mapa actual del juego.
     * @param jugadores   Lista de jugadores en la partida.
     */
    public void actualizarProyectiles(List<Proyectil> proyectiles, Mapa mapa, List<Jugador> jugadores) {
        if (proyectiles == null || mapa == null) {
            return;
        }

        for (int i = proyectiles.size() - 1; i >= 0; i--) {
            Proyectil proyectil = proyectiles.get(i);
            if (proyectil == null || !proyectil.isActiva()) {
                proyectiles.remove(i);
            } else {
                proyectil.actualizarPosicion();
                procesarColisionProyectil(proyectil, mapa, jugadores);
                if (!proyectil.isActiva()) {
                    proyectiles.remove(i);
                }
            }
        }
    }

    /**
     * Verifica si un jugador vivo está sobre la celda de un cristal disponible en el suelo.
     * Si existe, lo recoge y lo suma a su inventario (actualizando peso y resplandor).
     *
     * @param jugador Jugador que se desplazó.
     * @param mapa    Mapa actual del juego.
     * @return El Cristal recogido, o null si no había ninguno disponible en su celda.
     */
    public Cristal procesarColisionJugadorCristal(Jugador jugador, Mapa mapa) {
        if (jugador == null || !jugador.isVivo() || mapa == null) {
            return null;
        }

        int celdaX = jugador.getCeldaX();
        int celdaY = jugador.getCeldaY();

        Cristal recogido = mapa.recogerCristalEn(celdaX, celdaY);
        if (recogido != null) {
            jugador.agregarCristalInventario();
            return recogido;
        }

        return null;
    }

    /**
     * Evalúa la recolección de cristales para todos los jugadores vivos en el tick actual.
     *
     * @param jugadores Lista de jugadores.
     * @param mapa      Mapa actual del juego.
     * @return Lista de cristales recogidos durante este tick.
     */
    public List<Cristal> procesarRecoleccionCristales(List<Jugador> jugadores, Mapa mapa) {
        List<Cristal> recogidos = new ArrayList<>();
        if (jugadores == null || mapa == null) {
            return recogidos;
        }

        for (int i = 0; i < jugadores.size(); i++) {
            Cristal c = procesarColisionJugadorCristal(jugadores.get(i), mapa);
            if (c != null) {
                recogidos.add(c);
            }
        }

        return recogidos;
    }

    /**
     * Evalúa si un jugador vivo recoge un consumible activo en su celda actual.
     */
    public Consumible procesarColisionJugadorConsumible(Jugador jugador) {
        if (gestorConsumibles == null) {
            return null;
        }
        return gestorConsumibles.procesarRecoleccion(jugador);
    }

    /**
     * Determina si un proyectil impacta a un jugador rival vivo.
     */
    private boolean esImpactoContraRival(Proyectil proyectil, Jugador objetivo) {
        if (objetivo == null || !objetivo.isVivo()) {
            return false;
        }
        if (objetivo.getId() == proyectil.getIdDueno()) {
            return false;
        }

        if (objetivo.getCeldaX() == proyectil.getCeldaX() && objetivo.getCeldaY() == proyectil.getCeldaY()) {
            return true;
        }

        double dx = objetivo.getX() - proyectil.getX();
        double dy = objetivo.getY() - proyectil.getY();
        double distancia = Math.sqrt((dx * dx) + (dy * dy));
        if (distancia <= RADIO_IMPACTO_JUGADOR) {
            return true;
        }

        return false;
    }
}
