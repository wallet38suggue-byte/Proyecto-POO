package pruebas;

import java.util.ArrayList;
import java.util.List;
import modelo.consumibles.Consumible;
import modelo.consumibles.GestorConsumibles;
import modelo.consumibles.TipoConsumible;
import modelo.entidades.Direccion;
import modelo.entidades.Entidad;
import modelo.entidades.Jugador;
import modelo.entidades.Proyectil;
import modelo.entidades.Saboteador;
import modelo.entidades.Tanque;
import modelo.entidades.Tirador;
import modelo.mapa.Mapa;
import modelo.mecanicas.GestorColisiones;

/**
 * Prueba integral de consumibles (Prompt 4):
 * - Aparición aleatoria al romper bloques destructibles.
 * - Recolección y aplicación de los 4 tipos de consumibles.
 * - Expiración y reversión de los efectos temporales.
 */
public class PruebaConsumibles {

    public static void main(String[] args) {
        System.out.println("===================================================");
        System.out.println("  PRUEBA CRYSTAL HEIST 2D (CONSUMIBLES Y BONUS)    ");
        System.out.println("===================================================\n");

        Mapa mapa = new Mapa();
        // Probabilidad 1.0 para validar determinísticamente la generación al romper bloques
        GestorConsumibles gestorConsumibles = new GestorConsumibles(1.0);
        GestorColisiones gestorColisiones = new GestorColisiones(gestorConsumibles);

        Jugador tirador = new Tirador(1, "Alex (Tirador)", 10, 1);
        Jugador tanque = new Tanque(2, "Bruno (Tanque)", 1, 7);
        Jugador saboteador = new Saboteador(3, "Clara (Saboteador)", 19, 7);

        List<Jugador> jugadores = new ArrayList<>();
        jugadores.add(tirador);
        jugadores.add(tanque);
        jugadores.add(saboteador);

        // 1. Aparicion de consumibles al romper bloques destructibles con proyectil perforante
        System.out.println("[1] Generacion de consumibles al romper bloques destructibles (fila 6):");
        tirador.setX(5.0);
        tirador.setY(6.0);
        tirador.setDireccion(Direccion.DERECHA);
        List<Entidad> entidades = new ArrayList<>();
        tirador.usarHabilidadEspecial(mapa, entidades);
        Proyectil perforante = (Proyectil) entidades.get(0);
        List<Proyectil> proyectiles = new ArrayList<>();
        proyectiles.add(perforante);

        while (!proyectiles.isEmpty()) {
            gestorColisiones.actualizarProyectiles(proyectiles, mapa, jugadores);
        }

        List<Consumible> generados = gestorConsumibles.getConsumiblesActivos();
        System.out.println("    Bloques destruidos: " + perforante.getBloquesAtravesados()
                + " | Consumibles generados: " + generados.size());
        for (int i = 0; i < generados.size(); i++) {
            System.out.println("      - " + generados.get(i));
        }
        System.out.println();

        // 2. POCION_SALUD (curacion instantanea sin pasar de hpMax)
        System.out.println("[2] Prueba de POCION_SALUD:");
        tanque.recibirDanio(60); // 150 -> 90
        System.out.println("    HP Tanque tras danio: " + tanque.getHp() + "/" + tanque.getHpMax());
        tanque.setX(2.0);
        tanque.setY(7.0);
        gestorConsumibles.agregarConsumible(new Consumible(2, 7, TipoConsumible.POCION_SALUD));
        Consumible recogidoPocion = gestorColisiones.procesarColisionJugadorConsumible(tanque);
        System.out.println("    Recogido: " + recogidoPocion);
        System.out.println("    HP Tanque tras pocion: " + tanque.getHp() + "/" + tanque.getHpMax() + "\n");

        // 3. PROPULSOR_VELOCIDAD (mitiga peso de cristales y expira tras 6s)
        System.out.println("[3] Prueba de PROPULSOR_VELOCIDAD:");
        saboteador.agregarCristalInventario();
        saboteador.agregarCristalInventario();
        saboteador.agregarCristalInventario();
        saboteador.agregarCristalInventario();
        System.out.println("    Velocidad con 4 cristales (sin propulsor): "
                + String.format("%.4f", saboteador.getVelocidadActual()));
        saboteador.setX(18.0);
        saboteador.setY(7.0);
        gestorConsumibles.agregarConsumible(new Consumible(18, 7, TipoConsumible.PROPULSOR_VELOCIDAD));
        gestorConsumibles.procesarRecoleccion(saboteador);
        System.out.println("    Velocidad CON propulsor: "
                + String.format("%.4f", saboteador.getVelocidadActual())
                + " | Activo: " + saboteador.isPropulsorActivo());
        gestorConsumibles.actualizarEfectos(jugadores, 6.0);
        System.out.println("    Tras 6.0s -> Propulsor activo: " + saboteador.isPropulsorActivo()
                + " | Velocidad restaurada: " + String.format("%.4f", saboteador.getVelocidadActual()) + "\n");

        // 4. SUPERCARGADOR (reduce cooldown a 0 y permite usar habilidad sin cooldown durante 5s)
        System.out.println("[4] Prueba de SUPERCARGADOR:");
        System.out.println("    Tirador en cooldown antes del supercargador: " + tirador.isEnCooldown()
                + " (" + tirador.getTiempoCooldownRestante() + "s)");
        tirador.setX(10.0);
        tirador.setY(1.0);
        gestorConsumibles.agregarConsumible(new Consumible(10, 1, TipoConsumible.SUPERCARGADOR));
        gestorConsumibles.procesarRecoleccion(tirador);
        System.out.println("    Tras recoger SUPERCARGADOR -> enCooldown: " + tirador.isEnCooldown()
                + " | supercargadorActivo: " + tirador.isSupercargadorActivo());
        boolean usoSinCooldown = tirador.usarHabilidadEspecial(mapa, entidades);
        System.out.println("    Uso de habilidad durante supercargador: " + usoSinCooldown
                + " | enCooldown despues de usar: " + tirador.isEnCooldown());
        gestorConsumibles.actualizarEfectos(jugadores, 5.0);
        System.out.println("    Tras 5.0s -> supercargadorActivo: " + tirador.isSupercargadorActivo());
        tirador.usarHabilidadEspecial(mapa, entidades);
        System.out.println("    Uso tras expirar supercargador -> enCooldown: " + tirador.isEnCooldown()
                + " (" + tirador.getTiempoCooldownRestante() + "s)\n");

        // 5. CAMUFLAJE (reduce nivelResplandor a 0 y lo restaura al expirar tras 6s)
        System.out.println("[5] Prueba de CAMUFLAJE:");
        System.out.println("    Resplandor Saboteador (4 cristales) antes: " + saboteador.getNivelResplandor()
                + " | Invisible: " + saboteador.esInvisible());
        saboteador.setX(17.0);
        saboteador.setY(7.0);
        gestorConsumibles.agregarConsumible(new Consumible(17, 7, TipoConsumible.CAMUFLAJE));
        gestorConsumibles.procesarRecoleccion(saboteador);
        System.out.println("    Resplandor CON camuflaje: " + saboteador.getNivelResplandor()
                + " | Invisible: " + saboteador.esInvisible());
        gestorConsumibles.actualizarEfectos(jugadores, 6.0);
        System.out.println("    Tras 6.0s -> Invisible: " + saboteador.esInvisible()
                + " | Resplandor restaurado: " + saboteador.getNivelResplandor());
    }
}
