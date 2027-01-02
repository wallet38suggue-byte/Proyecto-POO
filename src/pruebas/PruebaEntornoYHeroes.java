package pruebas;

import java.awt.Point;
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
import modelo.mapa.TipoCelda;

/**
 * Clase de prueba por consola para verificar el funcionamiento de los paquetes
 * modelo.mapa y modelo.entidades (Prompt 1 y Prompt 2).
 */
public class PruebaEntornoYHeroes {

    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("  PRUEBA CRYSTAL HEIST 2D (MAPA + HEROES) ");
        System.out.println("==========================================\n");

        // 1. Crear mapa y verificar centro y zonas de escape
        Mapa mapa = new Mapa();
        Point spawn1 = mapa.getSpawnPoint(1);
        Point spawn2 = mapa.getSpawnPoint(2);
        Point spawn3 = mapa.getSpawnPoint(3);

        System.out.println("[1] Dimensiones del mapa: " + mapa.getColumnas() + "x" + mapa.getFilas());
        System.out.println("    Nucleo de Energia en: (" + mapa.getNucleoEnergia().getX() + ", " + mapa.getNucleoEnergia().getY() + ")");
        System.out.println("    Spawn Z1 (P1): (" + spawn1.x + ", " + spawn1.y + ")");
        System.out.println("    Spawn Z2 (P2): (" + spawn2.x + ", " + spawn2.y + ")");
        System.out.println("    Spawn Z3 (P3): (" + spawn3.x + ", " + spawn3.y + ")\n");

        // 2. Probar generacion periodica de cristales (aceleramos ticks para la prueba)
        mapa.getNucleoEnergia().setTicksPorGeneracion(10);
        System.out.println("[2] Simulando 35 ticks del Nucleo de Energia (cada 10 ticks genera 1 cristal):");
        for (int tick = 1; tick <= 35; tick++) {
            Cristal generado = mapa.actualizar();
            if (generado != null) {
                System.out.println("    Tick " + tick + " -> Generado: " + generado);
            }
        }
        System.out.println("    Total cristales en suelo: " + mapa.contarCristalesEnSuelo() + "\n");

        System.out.println("--- MAPA INICIAL CON CRISTALES (*) ---");
        System.out.println(mapa.renderizarConsola());

        // 3. Crear los 3 heroes polimorficamente en sus Spawn Points
        Jugador p1 = new Tirador(1, "Alex (Tirador)", spawn1.x, spawn1.y);
        Jugador p2 = new Tanque(2, "Bruno (Tanque)", spawn2.x, spawn2.y);
        Jugador p3 = new Saboteador(3, "Clara (Saboteador)", spawn3.x, spawn3.y);

        List<Entidad> entidades = new ArrayList<>();
        entidades.add(p1);
        entidades.add(p2);
        entidades.add(p3);

        // 4. Probar movimiento, peso de cristales y nivel de resplandor
        System.out.println("[3] Prueba de movimiento, peso por cristales y resplandor (" + p1.getNombre() + "):");
        System.out.println("    Velocidad sin cristales: " + p1.calcularVelocidadActual()
                + " | Resplandor: " + p1.getNivelResplandor());
        p1.agregarCristalInventario();
        p1.agregarCristalInventario();
        p1.agregarCristalInventario();
        System.out.println("    Velocidad con 3 cristales: " + String.format("%.4f", p1.calcularVelocidadActual())
                + " | Resplandor: " + p1.getNivelResplandor());
        boolean seMovio = p1.mover(Direccion.DERECHA, mapa);
        System.out.println("    Movimiento a la derecha exitoso: " + seMovio
                + " -> Nueva pos: (" + String.format("%.2f", p1.getX()) + ", " + String.format("%.2f", p1.getY()) + ")\n");

        // 5. Probar habilidad especial del Tirador (proyectil perforante)
        System.out.println("[4] Habilidad Especial - TIRADOR (Disparo perforante):");
        // Ubicamos al Tirador en (5, 6) mirando a la derecha hacia bloques B en (6,6), (9,6), (11,6), (14,6)
        p1.setX(5);
        p1.setY(6);
        p1.setDireccion(Direccion.DERECHA);
        boolean habTirador = p1.usarHabilidadEspecial(mapa, entidades);
        System.out.println("    Habilidad activada: " + habTirador + " | En cooldown: " + p1.isEnCooldown());

        Proyectil perforante = (Proyectil) entidades.get(entidades.size() - 1);
        while (perforante.isActiva()) {
            perforante.actualizar(mapa);
        }
        System.out.println("    Proyectil perforante finalizado en (" + perforante.getCeldaX() + ", " + perforante.getCeldaY()
                + ") | Bloques destructibles atravesados: " + perforante.getBloquesAtravesados() + "\n");

        // 6. Probar habilidad especial del Tanque (escudo + embestida de bloque)
        System.out.println("[5] Habilidad Especial - TANQUE (Escudo y embestida):");
        // Ubicamos al Tanque en (5, 7) mirando a la derecha frente al bloque B en (6, 7)
        p2.setX(5);
        p2.setY(7);
        p2.setDireccion(Direccion.DERECHA);
        System.out.println("    Celda (6,7) antes de embestir: " + mapa.getCelda(6, 7));
        boolean habTanque = p2.usarHabilidadEspecial(mapa, entidades);
        System.out.println("    Escudo activado: " + habTanque + " | HP inicial: " + p2.getHp());
        p2.recibirDanio(40);
        System.out.println("    Tras recibir 40 de danio con escudo -> HP: " + p2.getHp()
                + " | Energia escudo restante: " + ((Tanque) p2).getEnergiaEscudo());
        // Embestimos hacia (6, 7) avanzando hasta cruzar la celda
        for (int paso = 0; paso < 6; paso++) {
            p2.mover(Direccion.DERECHA, mapa);
        }
        System.out.println("    Celda (6,7) despues de embestir: " + mapa.getCelda(6, 7) + "\n");

        // 7. Probar habilidad especial del Saboteador (colocar TRAMPA_MURO)
        System.out.println("[6] Habilidad Especial - SABOTEADOR (Colocar TRAMPA_MURO):");
        p3.setX(18);
        p3.setY(7);
        p3.setDireccion(Direccion.IZQUIERDA);
        boolean habSaboteador = p3.usarHabilidadEspecial(mapa, entidades);
        System.out.println("    Trampa colocada en (17,7): " + habSaboteador
                + " | TipoCelda(17,7): " + mapa.getCelda(17, 7)
                + " | Es transitable: " + mapa.esTransitable(17, 7) + "\n");

        // 8. Probar eliminacion, derrame de cristales y respawn de 5 segundos
        System.out.println("[7] Prueba de eliminacion, derrame de cristales y Respawn (5s):");
        p1.recibirDanio(200);
        if (!p1.isVivo()) {
            p1.derramarCristales(mapa);
        }
        System.out.println("    " + p1.getNombre() + " vivo: " + p1.isVivo()
                + " | HP: " + p1.getHp()
                + " | Cristales en inventario: " + p1.getCristalesInventario()
                + " | Tiempo respawn: " + p1.getTiempoRespawn() + "s");
        System.out.println("    Cristales en suelo tras derrame: " + mapa.contarCristalesEnSuelo());

        for (int seg = 1; seg <= 5; seg++) {
            boolean reaparecio = p1.actualizarRespawn(1.0);
            if (reaparecio) {
                System.out.println("    Segundo " + seg + " -> REAPARECIO en ("
                        + p1.getCeldaX() + ", " + p1.getCeldaY() + ") con HP: " + p1.getHp());
            }
        }

        System.out.println("\n--- MAPA FINAL TRAS LAS PRUEBAS (B destruidos, T=Trampa, *=Cristal) ---");
        System.out.println(mapa.renderizarConsola());
    }
}
