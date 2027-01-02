package modelo.entidades;

import modelo.mapa.Mapa;
import modelo.mapa.TipoCelda;

/**
 * Representa un proyectil disparado por un jugador.
 * Puede ser un disparo primario normal o un disparo perforante del Tirador.
 */
public class Proyectil extends Entidad {

    private final int idDueno;
    private final Direccion direccion;
    private final double velocidad;
    private final int danio;
    private final boolean esPerforante;
    private int bloquesAtravesados;

    public Proyectil(int idDueno, double x, double y, Direccion direccion,
                     double velocidad, int danio, boolean esPerforante) {
        super(x, y);
        this.idDueno = idDueno;
        this.direccion = direccion;
        this.velocidad = velocidad;
        this.danio = danio;
        this.esPerforante = esPerforante;
        this.bloquesAtravesados = 0;
    }

    /**
     * Desplaza el proyectil un paso según su dirección y velocidad sin evaluar colisiones.
     */
    public void actualizarPosicion() {
        if (!activa || direccion == null) {
            return;
        }
        x = x + direccion.getDeltaX() * velocidad;
        y = y + direccion.getDeltaY() * velocidad;
    }

    /**
     * Avanza el proyectil un paso y evalúa colisiones básicas con los muros y bloques del mapa.
     * Si es perforante, destruye múltiples bloques destructibles sin detenerse al primer impacto.
     *
     * @param mapa Referencia al mapa del juego.
     */
    public void actualizar(Mapa mapa) {
        if (!activa || mapa == null || direccion == null) {
            return;
        }

        actualizarPosicion();

        int celdaX = getCeldaX();
        int celdaY = getCeldaY();

        if (!mapa.esCoordenadaValida(celdaX, celdaY)) {
            destruir();
            return;
        }

        TipoCelda celda = mapa.getCelda(celdaX, celdaY);
        if (celda == TipoCelda.MURO_FIJO || celda == TipoCelda.TRAMPA_MURO || celda == TipoCelda.NUCLEO_ENERGIA) {
            destruir();
        } else if (celda == TipoCelda.BLOQUE_DESTRUCTIBLE) {
            mapa.destruirBloque(celdaX, celdaY);
            registrarBloqueAtravesado();
            if (!esPerforante) {
                destruir();
            }
        }
    }

    public void destruir() {
        this.activa = false;
    }

    public void registrarBloqueAtravesado() {
        this.bloquesAtravesados++;
    }

    public int getIdDueno() {
        return idDueno;
    }

    public int getIdPropietario() {
        return idDueno;
    }

    public Direccion getDireccion() {
        return direccion;
    }

    public double getVelocidad() {
        return velocidad;
    }

    public int getDanio() {
        return danio;
    }

    public boolean esPerforante() {
        return esPerforante;
    }

    public boolean isPerforante() {
        return esPerforante;
    }

    public int getBloquesAtravesados() {
        return bloquesAtravesados;
    }
}
