package modelo.entidades;

import java.util.List;
import modelo.mapa.Mapa;

/**
 * Héroe Tirador: especializado en ataques a distancia.
 * Su habilidad especial lanza un proyectil perforante de alta velocidad
 * que atraviesa múltiples bloques destructibles sin detenerse al primer impacto.
 */
public class Tirador extends Jugador {

    public static final int HP_MAX_TIRADOR = 90;
    public static final double VELOCIDAD_BASE_TIRADOR = 0.25;
    public static final double COOLDOWN_TIRADOR = 6.0;
    public static final double VELOCIDAD_DISPARO_PERFORANTE = 0.85;
    public static final int DANIO_DISPARO_PERFORANTE = 30;

    public Tirador(int id, String nombre, double spawnX, double spawnY) {
        super(id, nombre, spawnX, spawnY, HP_MAX_TIRADOR, VELOCIDAD_BASE_TIRADOR, COOLDOWN_TIRADOR);
    }

    @Override
    public boolean usarHabilidadEspecial(Mapa mapa, List<Entidad> entidades) {
        if (!vivo || enCooldown || direccion == null) {
            return false;
        }

        double origenX = x + direccion.getDeltaX() * 0.5;
        double origenY = y + direccion.getDeltaY() * 0.5;

        Proyectil disparoPerforante = new Proyectil(
            id,
            origenX,
            origenY,
            direccion,
            VELOCIDAD_DISPARO_PERFORANTE,
            DANIO_DISPARO_PERFORANTE,
            true
        );

        if (entidades != null) {
            entidades.add(disparoPerforante);
        }

        iniciarCooldown();
        return true;
    }
}
