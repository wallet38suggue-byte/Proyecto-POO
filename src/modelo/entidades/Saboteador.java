package modelo.entidades;

import java.util.List;
import modelo.mapa.Mapa;

/**
 * Héroe Saboteador: especialista en control de rutas y obstrucción.
 * Su habilidad especial coloca una TRAMPA_MURO (muro artificial) en la celda
 * ubicada directamente frente a él para bloquear el paso de rivales o guardias.
 */
public class Saboteador extends Jugador {

    public static final int HP_MAX_SABOTEADOR = 100;
    public static final double VELOCIDAD_BASE_SABOTEADOR = 0.28;
    public static final double COOLDOWN_SABOTEADOR = 7.0;

    public Saboteador(int id, String nombre, double spawnX, double spawnY) {
        super(id, nombre, spawnX, spawnY, HP_MAX_SABOTEADOR, VELOCIDAD_BASE_SABOTEADOR, COOLDOWN_SABOTEADOR);
    }

    @Override
    public boolean usarHabilidadEspecial(Mapa mapa, List<Entidad> entidades) {
        if (!vivo || enCooldown || mapa == null || direccion == null) {
            return false;
        }

        int frenteX = getCeldaX() + direccion.getDeltaX();
        int frenteY = getCeldaY() + direccion.getDeltaY();

        boolean colocada = mapa.colocarTrampaMuro(frenteX, frenteY);
        if (colocada) {
            iniciarCooldown();
            return true;
        }

        return false;
    }
}
