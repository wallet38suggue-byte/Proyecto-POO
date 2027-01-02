package modelo.entidades;

/**
 * Clase base abstracta para todas las entidades dinámicas del juego
 * (Jugadores, Proyectiles y, posteriormente, Guardias IA).
 */
public abstract class Entidad {

    protected double x;
    protected double y;
    protected boolean activa;

    public Entidad(double x, double y) {
        this.x = x;
        this.y = y;
        this.activa = true;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public int getCeldaX() {
        return (int) Math.round(x);
    }

    public int getCeldaY() {
        return (int) Math.round(y);
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }
}
