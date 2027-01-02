package modelo.entidades;

import java.util.List;
import modelo.mapa.Mapa;

/**
 * Héroe Tanque: alta resistencia y control de espacio.
 * Su habilidad especial activa un escudo temporal que absorbe daño entrante
 * y le permite embestir y destruir bloques destructibles al chocar con ellos.
 */
public class Tanque extends Jugador {

    public static final int HP_MAX_TANQUE = 150;
    public static final double VELOCIDAD_BASE_TANQUE = 0.20;
    public static final double COOLDOWN_TANQUE = 8.0;
    public static final double DURACION_ESCUDO = 4.0;
    public static final int ABSORCION_ESCUDO = 60;

    private boolean escudoActivo;
    private double tiempoEscudoRestante;
    private int energiaEscudo;

    public Tanque(int id, String nombre, double spawnX, double spawnY) {
        super(id, nombre, spawnX, spawnY, HP_MAX_TANQUE, VELOCIDAD_BASE_TANQUE, COOLDOWN_TANQUE);
        this.escudoActivo = false;
        this.tiempoEscudoRestante = 0.0;
        this.energiaEscudo = 0;
    }

    @Override
    public boolean usarHabilidadEspecial(Mapa mapa, List<Entidad> entidades) {
        if (!vivo || enCooldown) {
            return false;
        }

        this.escudoActivo = true;
        this.tiempoEscudoRestante = DURACION_ESCUDO;
        this.energiaEscudo = ABSORCION_ESCUDO;

        iniciarCooldown();
        return true;
    }

    /**
     * Actualiza la duración restante del escudo temporal del Tanque.
     *
     * @param deltaTime Tiempo transcurrido en segundos.
     */
    public void actualizarEscudo(double deltaTime) {
        if (!escudoActivo || deltaTime <= 0) {
            return;
        }

        tiempoEscudoRestante = tiempoEscudoRestante - deltaTime;
        if (tiempoEscudoRestante <= 0.0) {
            desactivarEscudo();
        }
    }

    @Override
    protected int procesarDanioEntrante(int cantidad) {
        if (!escudoActivo || cantidad <= 0) {
            return cantidad;
        }

        if (energiaEscudo >= cantidad) {
            energiaEscudo = energiaEscudo - cantidad;
            if (energiaEscudo == 0) {
                desactivarEscudo();
            }
            return 0;
        } else {
            int danioRestante = cantidad - energiaEscudo;
            desactivarEscudo();
            return danioRestante;
        }
    }

    @Override
    protected boolean puedeEmbestirBloques() {
        return escudoActivo;
    }

    private void desactivarEscudo() {
        this.escudoActivo = false;
        this.tiempoEscudoRestante = 0.0;
        this.energiaEscudo = 0;
    }

    public boolean isEscudoActivo() {
        return escudoActivo;
    }

    public double getTiempoEscudoRestante() {
        return tiempoEscudoRestante;
    }

    public int getEnergiaEscudo() {
        return energiaEscudo;
    }
}
