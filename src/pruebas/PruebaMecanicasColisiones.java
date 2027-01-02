package pruebas;

import java.util.ArrayList;
import java.util.List;
import modelo.entidades.Direccion;
import modelo.entidades.Entidad;
import modelo.entidades.Jugador;
import modelo.entidades.Proyectil;
import modelo.entidades.Saboteador;
import modelo.entidades.Tanque;
import modelo.entidades.Tirador;
import modelo.mapa.Cristal;
import modelo.mapa.Mapa;
import modelo.mecanicas.GestorColisiones;

/**
 * Prueba integral de colisiones, física de cristales y derrame al morir (Prompt 3).
 */
public class PruebaMecanicasColisiones {

    public static void main(String[] args) {
        System.out.println("===================================================");
        System.out.println("  PRUEBA CRYSTAL HEIST 2D (COLISIONES Y FISICA)    ");
        System.out.println("===================================================\n");

        Mapa mapa = new Mapa();
        GestorColisiones gestor = new GestorColisiones();

        Jugador tirador = new Tirador(1, "Alex (Tirador)", 10, 1);
        Jugador tanque = new Tanque(2, "Bruno (Tanque)", 1, 7);
        Jugador saboteador = new Saboteador(3, "Clara (Saboteador)", 19, 7);

        List<Jugador> jugadores = new ArrayList<>();
        jugadores.add(tirador);
        jugadores.add(tanque);
        jugadores.add(saboteador);

        // 1. Colision Proyectil normal vs MURO_FIJO
        System.out.println("[1] Proyectil normal contra MURO_FIJO:");
        Proyectil pMuro = new Proyectil(tirador.getId(), 1.0, 1.0, Direccion.ARRIBA, 0.5, 15, false);
        List<Proyectil> proyectiles = new ArrayList<>();
        proyectiles.add(pMuro);
        while (!proyectiles.isEmpty()) {
            gestor.actualizarProyectiles(proyectiles, mapa, jugadores);
        }
        System.out.println("    Proyectil destruido al chocar con MURO_FIJO en (1,0): " + !pMuro.isActiva() + "\n");

        // 2. Colision Proyectil normal vs TRAMPA_MURO (se destruye proyectil, trampa permanece)
        System.out.println("[2] Proyectil normal contra TRAMPA_MURO:");
        mapa.colocarTrampaMuro(5, 1);
        Proyectil pTrampa = new Proyectil(tirador.getId(), 3.0, 1.0, Direccion.DERECHA, 0.5, 15, false);
        proyectiles.add(pTrampa);
        while (!proyectiles.isEmpty()) {
            gestor.actualizarProyectiles(proyectiles, mapa, jugadores);
        }
        System.out.println("    Proyectil destruido en (" + pTrampa.getCeldaX() + "," + pTrampa.getCeldaY() + "): "
                + !pTrampa.isActiva() + " | Celda sigue siendo TRAMPA_MURO: " + mapa.getCelda(5, 1) + "\n");

        // 3. Colision Proyectil normal vs BLOQUE_DESTRUCTIBLE (rompe 1 y se destruye)
        System.out.println("[3] Proyectil normal contra BLOQUE_DESTRUCTIBLE en (6,7):");
        System.out.println("    Celda (6,7) antes: " + mapa.getCelda(6, 7));
        Proyectil pNormal = new Proyectil(saboteador.getId(), 4.5, 7.0, Direccion.DERECHA, 0.5, 15, false);
        proyectiles.add(pNormal);
        while (!proyectiles.isEmpty()) {
            gestor.actualizarProyectiles(proyectiles, mapa, jugadores);
        }
        System.out.println("    Celda (6,7) despues: " + mapa.getCelda(6, 7)
                + " | Bloques rotos: " + pNormal.getBloquesAtravesados()
                + " | Proyectil activo: " + pNormal.isActiva() + "\n");

        // 4. Colision Proyectil perforante (Tirador) vs multiples BLOQUE_DESTRUCTIBLE
        System.out.println("[4] Proyectil perforante (Tirador) atravesando fila 6:");
        tirador.setX(5.0);
        tirador.setY(6.0);
        tirador.setDireccion(Direccion.DERECHA);
        List<Entidad> entidades = new ArrayList<>();
        tirador.usarHabilidadEspecial(mapa, entidades);
        Proyectil pPerforante = (Proyectil) entidades.get(0);
        proyectiles.add(pPerforante);
        while (!proyectiles.isEmpty()) {
            gestor.actualizarProyectiles(proyectiles, mapa, jugadores);
        }
        System.out.println("    Bloques destructibles atravesados: " + pPerforante.getBloquesAtravesados()
                + " | Detenido en MURO_FIJO (" + pPerforante.getCeldaX() + "," + pPerforante.getCeldaY() + ")\n");

        // 5. Colision Jugador vs Cristal + Fisica (velocidad y resplandor)
        System.out.println("[5] Recoleccion de cristales, reduccion de velocidad y aumento de resplandor:");
        mapa.agregarCristal(new Cristal(10, 1));
        mapa.agregarCristal(new Cristal(11, 1));
        mapa.agregarCristal(new Cristal(12, 1));
        saboteador.setX(10.0);
        saboteador.setY(1.0);
        System.out.println("    Inicial -> Cristales: " + saboteador.getCristalesInventario()
                + " | Velocidad: " + String.format("%.4f", saboteador.getVelocidadActual())
                + " | Resplandor: " + saboteador.getNivelResplandor());

        gestor.procesarColisionJugadorCristal(saboteador, mapa);
        saboteador.setX(11.0);
        gestor.procesarColisionJugadorCristal(saboteador, mapa);
        saboteador.setX(12.0);
        gestor.procesarColisionJugadorCristal(saboteador, mapa);
        System.out.println("    Tras recoger 3 -> Cristales: " + saboteador.getCristalesInventario()
                + " | Velocidad: " + String.format("%.4f", saboteador.getVelocidadActual())
                + " | Resplandor: " + saboteador.getNivelResplandor() + "\n");

        // 6. Colision Proyectil vs Tanque con escudo temporal
        System.out.println("[6] Proyectil rival contra Tanque con escudo activo:");
        tanque.setX(8.0);
        tanque.setY(7.0);
        tanque.usarHabilidadEspecial(mapa, entidades);
        Proyectil pContraTanque = new Proyectil(tirador.getId(), 6.5, 7.0, Direccion.DERECHA, 0.5, 35, false);
        proyectiles.add(pContraTanque);
        while (!proyectiles.isEmpty()) {
            gestor.actualizarProyectiles(proyectiles, mapa, jugadores);
        }
        System.out.println("    HP Tanque tras impacto de 35 con escudo: " + tanque.getHp()
                + " | Escudo restante: " + ((Tanque) tanque).getEnergiaEscudo()
                + " | Proyectil destruido: " + !pContraTanque.isActiva() + "\n");

        // 7. Colision letal contra Saboteador -> derrame de cristales en posiciones validas + respawn 5s
        System.out.println("[7] Impacto letal contra Saboteador con 3 cristales:");
        saboteador.setX(10.0);
        saboteador.setY(5.0);
        Proyectil pLetal = new Proyectil(tirador.getId(), 8.5, 5.0, Direccion.DERECHA, 0.5, 120, false);
        proyectiles.add(pLetal);
        while (!proyectiles.isEmpty()) {
            gestor.actualizarProyectiles(proyectiles, mapa, jugadores);
        }
        System.out.println("    Saboteador vivo: " + saboteador.isVivo()
                + " | HP: " + saboteador.getHp()
                + " | Tiempo respawn: " + saboteador.getTiempoRespawn() + "s"
                + " | Cristales en inventario: " + saboteador.getCristalesInventario());
        System.out.println("    Cristales derramados en el suelo (" + mapa.contarCristalesEnSuelo() + "):");
        List<Cristal> enSuelo = mapa.getCristalesEnSuelo();
        for (int i = 0; i < enSuelo.size(); i++) {
            Cristal c = enSuelo.get(i);
            System.out.println("      - " + c + " | Celda transitable: " + mapa.esTransitable(c.getX(), c.getY()));
        }

        // Verificar respawn en 5 segundos
        boolean reaparecio = saboteador.actualizarRespawn(5.0);
        System.out.println("    Tras 5.0s -> Reaparecio: " + reaparecio
                + " en Spawn (" + saboteador.getCeldaX() + "," + saboteador.getCeldaY()
                + ") con HP: " + saboteador.getHp());
    }
}
