import java.util.Scanner;

public class Juego {
    private Scanner sc;
    private Jugador jugador1;
    private Jugador jugador2;

    public Juego() {
        sc = new Scanner(System.in);
    }

    public void iniciar() {
        limpiar();
        System.out.println("=========== BATALLA NAVAL ===========");
        System.out.print("Nombre del equipo 1: ");
        jugador1 = new Jugador(sc.nextLine());
        System.out.print("Nombre del equipo 2: ");
        jugador2 = new Jugador(sc.nextLine());

        pantallaDeCambio(jugador1.getNombre() + ", vas a colocar tu flota.");
        colocarFlota(jugador1);
        pantallaDeCambio(jugador2.getNombre() + ", vas a colocar tu flota.");
        colocarFlota(jugador2);

        batalla();
    }

    private void colocarFlota(Jugador jugador) {
        String mensaje = "";
        while (!jugador.flotaCompleta()) {
            limpiar();
            System.out.println("=== " + jugador.getNombre() + ": coloca tu flota ===");
            System.out.println();
            System.out.println(Tablero.encabezado());
            for (int f = 0; f < Tablero.TAM; f++) {
                System.out.println(jugador.getTablero().filaPropia(f));
            }
            System.out.println();

            Barco[] flota = jugador.getFlota();
            for (int i = 0; i < flota.length; i++) {
                String estado = flota[i].isColocado() ? "[colocado]" : "";
                System.out.println((i + 1) + ". " + flota[i].getNombre() + " (" + flota[i].getTamano() + " celdas) " + estado);
            }
            System.out.println();

            if (!mensaje.equals("")) {
                System.out.println(">> " + mensaje);
                System.out.println();
            }

            System.out.print("Elige el barco (1-5): ");
            int opcion = leerNumero();
            if (opcion < 1 || opcion > 5) {
                mensaje = "Opcion no valida.";
                continue;
            }
            Barco barco = flota[opcion - 1];
            if (barco.isColocado()) {
                mensaje = "El " + barco.getNombre() + " ya esta colocado.";
                continue;
            }

            System.out.print("Punto A (ej. B3): ");
            int[] puntoA = leerCoordenada();
            System.out.print("Punto B (ej. B7): ");
            int[] puntoB = leerCoordenada();

            if (puntoA == null || puntoB == null) {
                mensaje = "Coordenada no valida. Usa una letra de A a J y un numero de 1 a 10.";
                continue;
            }

            String resultado = jugador.getTablero().colocarBarco(barco, puntoA[0], puntoA[1], puntoB[0], puntoB[1]);
            if (resultado.equals("OK")) {
                mensaje = barco.getNombre() + " colocado.";
            } else {
                mensaje = "No cabe: " + resultado + " Intenta de nuevo.";
            }
        }

        limpiar();
        System.out.println("=== Flota de " + jugador.getNombre() + " lista ===");
        System.out.println();
        System.out.println(Tablero.encabezado());
        for (int f = 0; f < Tablero.TAM; f++) {
            System.out.println(jugador.getTablero().filaPropia(f));
        }
        System.out.println();
        System.out.print("Presiona ENTER para continuar...");
        sc.nextLine();
    }

    private void batalla() {
        Jugador atacante = jugador1;
        Jugador defensor = jugador2;

        while (true) {
            pantallaDeCambio("Turno de " + atacante.getNombre() + ".");

            String mensaje = "";
            int resultado = Tablero.REPETIDO;
            int[] tiro = null;

            while (resultado == Tablero.REPETIDO) {
                limpiar();
                mostrarTableros(atacante, defensor);
                if (!mensaje.equals("")) {
                    System.out.println(">> " + mensaje);
                    System.out.println();
                }
                System.out.print(atacante.getNombre() + ", elige donde disparar (ej. C5): ");
                tiro = leerCoordenada();
                if (tiro == null) {
                    mensaje = "Coordenada no valida. Usa una letra de A a J y un numero de 1 a 10.";
                    continue;
                }
                resultado = defensor.getTablero().recibirDisparo(tiro[0], tiro[1]);
                if (resultado == Tablero.REPETIDO) {
                    mensaje = "Ya disparaste en esa casilla, elige otra.";
                }
            }

            limpiar();
            mostrarTableros(atacante, defensor);

            if (resultado == Tablero.AGUA) {
                System.out.println(">> Agua. No habia nada ahi.");
            } else if (resultado == Tablero.TOCADO) {
                System.out.println(">> Tocado! Le diste a un barco.");
            } else {
                Barco hundido = defensor.getTablero().getBarcoEn(tiro[0], tiro[1]);
                System.out.println(">> Hundido! Destruiste el " + hundido.getNombre() + ".");
            }
            System.out.println();

            if (defensor.haPerdido()) {
                System.out.println("**************************************");
                System.out.println("   GANA EL EQUIPO " + atacante.getNombre().toUpperCase());
                System.out.println("   Hundio toda la flota de " + defensor.getNombre());
                System.out.println("**************************************");
                break;
            }

            System.out.print("Presiona ENTER para terminar tu turno...");
            sc.nextLine();

            Jugador temporal = atacante;
            atacante = defensor;
            defensor = temporal;
        }
    }

    private void mostrarTableros(Jugador atacante, Jugador defensor) {
        String espacio = "      ";
        System.out.println("=== Turno de " + atacante.getNombre() + " ===");
        System.out.println();
        System.out.println(String.format("%-33s", " TU FLOTA") + espacio + " FLOTA DE " + defensor.getNombre().toUpperCase());
        System.out.println(Tablero.encabezado() + espacio + Tablero.encabezado());
        for (int f = 0; f < Tablero.TAM; f++) {
            System.out.println(atacante.getTablero().filaPropia(f) + espacio + defensor.getTablero().filaEnemiga(f));
        }
        System.out.println();
        System.out.println(" O barco  # barco tocado  X agua" + "         O tocado  X agua  - sin disparar");
        System.out.println();
    }

    private void pantallaDeCambio(String texto) {
        limpiar();
        System.out.println("======================================");
        System.out.println(" " + texto);
        System.out.println(" El otro equipo no debe ver la pantalla.");
        System.out.println("======================================");
        System.out.print("Presiona ENTER cuando estes listo...");
        sc.nextLine();
    }

    private int[] leerCoordenada() {
        String texto = sc.nextLine().trim().toUpperCase();
        if (texto.length() < 2 || texto.length() > 3) {
            return null;
        }
        int fila = texto.charAt(0) - 'A';
        int columna;
        try {
            columna = Integer.parseInt(texto.substring(1)) - 1;
        } catch (NumberFormatException e) {
            return null;
        }
        if (fila < 0 || fila >= Tablero.TAM || columna < 0 || columna >= Tablero.TAM) {
            return null;
        }
        return new int[]{fila, columna};
    }

    private int leerNumero() {
        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void limpiar() {
        for (int i = 0; i < 50; i++) {
            System.out.println();
        }
    }
}
