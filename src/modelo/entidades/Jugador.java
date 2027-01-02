package modelo.entidades;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import modelo.mapa.Cristal;
import modelo.mapa.Mapa;
import modelo.mapa.TipoCelda;

/**
 * Clase abstracta que modela a los jugadores (héroes) de Crystal Heist 2D.
 * Define el comportamiento común de movimiento, disparo primario, daño, respawn
 * y el contrato polimórfico de la habilidad especial.
 */
public abstract class Jugador extends Entidad {

    public static final double DURACION_RESPAWN = 5.0;
    public static final double PENALIZACION_POR_CRISTAL = 0.06;
    public static final double FACTOR_VELOCIDAD_MINIMA = 0.35;
    public static final double MULTIPLICADOR_PROPULSOR = 1.35;
    public static final double VELOCIDAD_PROYECTIL_PRIMARIO = 0.45;
    public static final int DANIO_PROYECTIL_PRIMARIO = 15;

    protected final int id;
    protected String nombre;
    protected Direccion direccion;
    protected int hp;
    protected int hpMax;
    protected double velocidadBase;
    protected int cristalesInventario;
    protected double nivelResplandor;
    protected boolean enCooldown;
    protected double tiempoCooldownRestante;
    protected double duracionCooldown;
    protected double tiempoRespawn;
    protected boolean vivo;
    protected double spawnX;
    protected double spawnY;
    protected boolean propulsorActivo;
    protected double tiempoPropulsorRestante;
    protected boolean supercargadorActivo;
    protected double tiempoSupercargadorRestante;
    protected boolean camuflajeActivo;
    protected double tiempoCamuflajeRestante;

    public Jugador(int id, String nombre, double spawnX, double spawnY,
                   int hpMax, double velocidadBase, double duracionCooldown) {
        super(spawnX, spawnY);
        this.id = id;
        this.nombre = nombre;
        this.spawnX = spawnX;
        this.spawnY = spawnY;
        this.direccion = Direccion.ABAJO;
        this.hpMax = hpMax;
        this.hp = hpMax;
        this.velocidadBase = velocidadBase;
        this.cristalesInventario = 0;
        this.nivelResplandor = 0.0;
        this.enCooldown = false;
        this.tiempoCooldownRestante = 0.0;
        this.duracionCooldown = duracionCooldown;
        this.tiempoRespawn = 0.0;
        this.vivo = true;
        this.propulsorActivo = false;
        this.tiempoPropulsorRestante = 0.0;
        this.supercargadorActivo = false;
        this.tiempoSupercargadorRestante = 0.0;
        this.camuflajeActivo = false;
        this.tiempoCamuflajeRestante = 0.0;
    }

    /**
     * Desplaza al jugador en la dirección indicada verificando colisiones con el mapa.
     * La velocidad efectiva disminuye proporcionalmente a los cristales cargados.
     *
     * @param direccion Dirección de desplazamiento.
     * @param mapa      Mapa actual del juego.
     * @return true si el jugador logró moverse, false en caso contrario.
     */
    public boolean mover(Direccion direccion, Mapa mapa) {
        if (!vivo || direccion == null || mapa == null) {
            return false;
        }

        this.direccion = direccion;

        double velocidadActual = getVelocidadActual();
        double nuevaX = x + direccion.getDeltaX() * velocidadActual;
        double nuevaY = y + direccion.getDeltaY() * velocidadActual;

        int celdaX = (int) Math.round(nuevaX);
        int celdaY = (int) Math.round(nuevaY);

        if (!mapa.esCoordenadaValida(celdaX, celdaY)) {
            return false;
        }

        if (mapa.esTransitable(celdaX, celdaY)) {
            this.x = nuevaX;
            this.y = nuevaY;
            return true;
        } else if (puedeEmbestirBloques() && mapa.getCelda(celdaX, celdaY) == TipoCelda.BLOQUE_DESTRUCTIBLE) {
            mapa.destruirBloque(celdaX, celdaY);
            this.x = nuevaX;
            this.y = nuevaY;
            return true;
        }

        return false;
    }

    /**
     * Dispara un proyectil primario estándar en la dirección actual del jugador.
     *
     * @return El objeto Proyectil creado, o null si el jugador no está vivo.
     */
    public Proyectil dispararPrimario() {
        if (!vivo || direccion == null) {
            return null;
        }

        double origenX = x + direccion.getDeltaX() * 0.5;
        double origenY = y + direccion.getDeltaY() * 0.5;

        return new Proyectil(
            id,
            origenX,
            origenY,
            direccion,
            VELOCIDAD_PROYECTIL_PRIMARIO,
            DANIO_PROYECTIL_PRIMARIO,
            false
        );
    }

    /**
     * Aplica daño al jugador. Si su HP llega a 0, queda incapacitado e inicia
     * el temporizador de reaparición de 5 segundos.
     *
     * @param cantidad Puntos de daño entrantes.
     */
    public void recibirDanio(int cantidad) {
        if (!vivo || cantidad <= 0) {
            return;
        }

        int danioFinal = procesarDanioEntrante(cantidad);
        if (danioFinal <= 0) {
            return;
        }

        hp = hp - danioFinal;
        if (hp <= 0) {
            hp = 0;
            vivo = false;
            activa = false;
            tiempoRespawn = DURACION_RESPAWN;
            limpiarEfectosTemporales();
        }
    }

    /**
     * Derrama todos los cristales del inventario en el suelo en posiciones cercanas
     * válidas y transitables del mapa. Si el jugador aún no tenía iniciado el respawn
     * porque su HP llegó a 0, garantiza el estado de eliminación y respawn de 5 segundos.
     *
     * @param mapa Referencia al mapa donde caerán los cristales.
     * @return Lista de cristales soltados en el suelo.
     */
    public List<Cristal> derramarCristales(Mapa mapa) {
        List<Cristal> derramados = new ArrayList<>();
        if (cristalesInventario <= 0) {
            return derramados;
        }

        int centroX = getCeldaX();
        int centroY = getCeldaY();
        List<Point> posicionesValidas = buscarPosicionesCercanasValidas(mapa, centroX, centroY);

        for (int i = 0; i < cristalesInventario; i++) {
            Point destino = new Point(centroX, centroY);
            if (!posicionesValidas.isEmpty()) {
                destino = posicionesValidas.get(i % posicionesValidas.size());
            }

            Cristal cristalSoltado = new Cristal(destino.x, destino.y);
            if (mapa != null) {
                mapa.agregarCristal(cristalSoltado);
            }
            derramados.add(cristalSoltado);
        }

        cristalesInventario = 0;
        actualizarNivelResplandor();

        if (hp <= 0 && vivo) {
            vivo = false;
            activa = false;
            tiempoRespawn = DURACION_RESPAWN;
        }

        return derramados;
    }

    /**
     * Sobrecarga sin mapa: suelta los cristales alrededor de la posición actual del jugador.
     *
     * @return Lista de cristales soltados en el suelo.
     */
    public List<Cristal> derramarCristales() {
        return derramarCristales(null);
    }

    /**
     * Busca celdas transitables cercanas alrededor de (centroX, centroY) para distribuir
     * los cristales derramados sin colocarlos dentro de muros.
     */
    private List<Point> buscarPosicionesCercanasValidas(Mapa mapa, int centroX, int centroY) {
        List<Point> libresSinCristal = new ArrayList<>();
        List<Point> transitablesAlternas = new ArrayList<>();

        if (mapa == null) {
            libresSinCristal.add(new Point(centroX, centroY));
            return libresSinCristal;
        }

        int[] offsetsX = {0, 1, -1, 0, 0, 1, -1, 1, -1, 2, -2, 0, 0};
        int[] offsetsY = {0, 0, 0, 1, -1, 1, -1, -1, 1, 0, 0, 2, -2};

        for (int i = 0; i < offsetsX.length; i++) {
            int cx = centroX + offsetsX[i];
            int cy = centroY + offsetsY[i];

            if (mapa.esTransitable(cx, cy)) {
                if (!mapa.hayCristalEn(cx, cy)) {
                    libresSinCristal.add(new Point(cx, cy));
                } else {
                    transitablesAlternas.add(new Point(cx, cy));
                }
            }
        }

        if (!libresSinCristal.isEmpty()) {
            return libresSinCristal;
        }
        return transitablesAlternas;
    }

    /**
     * Actualiza el temporizador de respawn cuando el jugador está eliminado.
     * Al llegar a 0, reaparece en su Spawn Point con vida completa.
     *
     * @param deltaTime Tiempo transcurrido en segundos desde el último tick.
     * @return true si el jugador reapareció en este tick, false en caso contrario.
     */
    public boolean actualizarRespawn(double deltaTime) {
        if (vivo || deltaTime <= 0) {
            return false;
        }

        tiempoRespawn = tiempoRespawn - deltaTime;
        if (tiempoRespawn <= 0.0) {
            tiempoRespawn = 0.0;
            vivo = true;
            activa = true;
            hp = hpMax;
            x = spawnX;
            y = spawnY;
            cristalesInventario = 0;
            actualizarNivelResplandor();
            return true;
        }

        return false;
    }

    /**
     * Actualiza el temporizador de cooldown de la habilidad especial.
     *
     * @param deltaTime Tiempo transcurrido en segundos.
     */
    public void actualizarCooldown(double deltaTime) {
        if (!enCooldown || deltaTime <= 0) {
            return;
        }

        tiempoCooldownRestante = tiempoCooldownRestante - deltaTime;
        if (tiempoCooldownRestante <= 0.0) {
            tiempoCooldownRestante = 0.0;
            enCooldown = false;
        }
    }

    /**
     * Habilidad especial polimórfica que implementa cada subclase de héroe.
     *
     * @param mapa      Referencia al mapa del juego.
     * @param entidades Lista de entidades activas en la partida (jugadores, proyectiles, etc.).
     * @return true si la habilidad se activó correctamente, false si no pudo usarse.
     */
    public abstract boolean usarHabilidadEspecial(Mapa mapa, List<Entidad> entidades);

    /**
     * Hook polimórfico para modificar el daño entrante (ej. escudo del Tanque).
     */
    protected int procesarDanioEntrante(int cantidad) {
        return cantidad;
    }

    /**
     * Hook polimórfico que indica si el jugador puede embestir bloques destructibles.
     */
    protected boolean puedeEmbestirBloques() {
        return false;
    }

    protected void iniciarCooldown() {
        if (supercargadorActivo) {
            enCooldown = false;
            tiempoCooldownRestante = 0.0;
            return;
        }
        enCooldown = true;
        tiempoCooldownRestante = duracionCooldown;
    }

    /**
     * Restaura una cantidad fija de HP sin superar hpMax.
     */
    public void curar(int cantidad) {
        if (!vivo || cantidad <= 0) {
            return;
        }
        hp = hp + cantidad;
        if (hp > hpMax) {
            hp = hpMax;
        }
    }

    /**
     * Restaura una fracción del HP máximo (por ejemplo, 0.35 = 35%) sin superar hpMax.
     */
    public void curarFraccion(double fraccion) {
        if (!vivo || fraccion <= 0.0) {
            return;
        }
        int cantidad = (int) Math.round(hpMax * fraccion);
        if (cantidad < 1) {
            cantidad = 1;
        }
        curar(cantidad);
    }

    /**
     * Activa el Propulsor de Velocidad para mitigar el peso de los cristales temporalmente.
     */
    public void activarPropulsorVelocidad(double duracionSegundos) {
        if (!vivo || duracionSegundos <= 0.0) {
            return;
        }
        this.propulsorActivo = true;
        this.tiempoPropulsorRestante = duracionSegundos;
    }

    /**
     * Activa el Supercargador, reduciendo a 0 el cooldown actual y evitando nuevos cooldowns
     * mientras dure el efecto.
     */
    public void activarSupercargador(double duracionSegundos) {
        if (!vivo || duracionSegundos <= 0.0) {
            return;
        }
        this.supercargadorActivo = true;
        this.tiempoSupercargadorRestante = duracionSegundos;
        this.enCooldown = false;
        this.tiempoCooldownRestante = 0.0;
    }

    /**
     * Activa el Camuflaje, reduciendo el nivel de resplandor a 0 temporalmente.
     */
    public void activarCamuflaje(double duracionSegundos) {
        if (!vivo || duracionSegundos <= 0.0) {
            return;
        }
        this.camuflajeActivo = true;
        this.tiempoCamuflajeRestante = duracionSegundos;
        actualizarNivelResplandor();
    }

    /**
     * Actualiza la duración restante de los efectos temporales activos y los revierte al expirar.
     */
    public void actualizarEfectosTemporales(double deltaSegundos) {
        if (deltaSegundos <= 0.0) {
            return;
        }

        if (propulsorActivo) {
            tiempoPropulsorRestante = tiempoPropulsorRestante - deltaSegundos;
            if (tiempoPropulsorRestante <= 0.0) {
                propulsorActivo = false;
                tiempoPropulsorRestante = 0.0;
            }
        }

        if (supercargadorActivo) {
            tiempoSupercargadorRestante = tiempoSupercargadorRestante - deltaSegundos;
            if (tiempoSupercargadorRestante <= 0.0) {
                supercargadorActivo = false;
                tiempoSupercargadorRestante = 0.0;
            }
        }

        if (camuflajeActivo) {
            tiempoCamuflajeRestante = tiempoCamuflajeRestante - deltaSegundos;
            if (tiempoCamuflajeRestante <= 0.0) {
                camuflajeActivo = false;
                tiempoCamuflajeRestante = 0.0;
                actualizarNivelResplandor();
            }
        }
    }

    private void limpiarEfectosTemporales() {
        this.propulsorActivo = false;
        this.tiempoPropulsorRestante = 0.0;
        this.supercargadorActivo = false;
        this.tiempoSupercargadorRestante = 0.0;
        this.camuflajeActivo = false;
        this.tiempoCamuflajeRestante = 0.0;
        actualizarNivelResplandor();
    }

    /**
     * Devuelve la velocidad real considerando la reducción proporcional por peso de cristales
     * o el incremento temporal otorgado por el Propulsor de Velocidad.
     */
    public double getVelocidadActual() {
        if (propulsorActivo) {
            return velocidadBase * MULTIPLICADOR_PROPULSOR;
        }
        double factor = 1.0 - (cristalesInventario * PENALIZACION_POR_CRISTAL);
        if (factor < FACTOR_VELOCIDAD_MINIMA) {
            factor = FACTOR_VELOCIDAD_MINIMA;
        }
        return velocidadBase * factor;
    }

    /**
     * Alias compatible de getVelocidadActual().
     */
    public double calcularVelocidadActual() {
        return getVelocidadActual();
    }

    public void agregarCristalInventario() {
        cristalesInventario++;
        actualizarNivelResplandor();
    }

    public int entregarCristales() {
        int entregados = cristalesInventario;
        cristalesInventario = 0;
        actualizarNivelResplandor();
        return entregados;
    }

    protected void actualizarNivelResplandor() {
        if (camuflajeActivo) {
            this.nivelResplandor = 0.0;
        } else {
            this.nivelResplandor = cristalesInventario * 1.5;
        }
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Direccion getDireccion() {
        return direccion;
    }

    public void setDireccion(Direccion direccion) {
        if (direccion != null) {
            this.direccion = direccion;
        }
    }

    public int getHp() {
        return hp;
    }

    public int getHpMax() {
        return hpMax;
    }

    public double getVelocidadBase() {
        return velocidadBase;
    }

    public int getCristalesInventario() {
        return cristalesInventario;
    }

    public double getNivelResplandor() {
        return nivelResplandor;
    }

    public boolean isEnCooldown() {
        return enCooldown;
    }

    public double getTiempoCooldownRestante() {
        return tiempoCooldownRestante;
    }

    public double getDuracionCooldown() {
        return duracionCooldown;
    }

    public double getTiempoRespawn() {
        return tiempoRespawn;
    }

    public boolean isVivo() {
        return vivo;
    }

    public double getSpawnX() {
        return spawnX;
    }

    public double getSpawnY() {
        return spawnY;
    }

    public boolean isPropulsorActivo() {
        return propulsorActivo;
    }

    public double getTiempoPropulsorRestante() {
        return tiempoPropulsorRestante;
    }

    public boolean isSupercargadorActivo() {
        return supercargadorActivo;
    }

    public double getTiempoSupercargadorRestante() {
        return tiempoSupercargadorRestante;
    }

    public boolean isCamuflajeActivo() {
        return camuflajeActivo;
    }

    public double getTiempoCamuflajeRestante() {
        return tiempoCamuflajeRestante;
    }

    public boolean esInvisible() {
        return camuflajeActivo;
    }
}
