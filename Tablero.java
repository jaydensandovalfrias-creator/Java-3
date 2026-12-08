public class Tablero {
    public static final int TAM = 10;
    public static final int REPETIDO = 0;
    public static final int AGUA = 1;
    public static final int TOCADO = 2;
    public static final int HUNDIDO = 3;

    private Barco[][] barcos;
    private char[][] disparos;

    public Tablero() {
        barcos = new Barco[TAM][TAM];
        disparos = new char[TAM][TAM];
        for (int f = 0; f < TAM; f++) {
            for (int c = 0; c < TAM; c++) {
                disparos[f][c] = '-';
            }
        }
    }

    public String colocarBarco(Barco barco, int f1, int c1, int f2, int c2) {
        if (f1 != f2 && c1 != c2) {
            return "El barco debe ir en linea recta (horizontal o vertical).";
        }

        int filaMin = Math.min(f1, f2);
        int filaMax = Math.max(f1, f2);
        int colMin = Math.min(c1, c2);
        int colMax = Math.max(c1, c2);
        int largo = (filaMax - filaMin) + (colMax - colMin) + 1;

        if (largo != barco.getTamano()) {
            return "De A a B hay " + largo + " celdas y el " + barco.getNombre() + " mide " + barco.getTamano() + ".";
        }

        for (int f = filaMin; f <= filaMax; f++) {
            for (int c = colMin; c <= colMax; c++) {
                if (barcos[f][c] != null) {
                    return "Choca con el " + barcos[f][c].getNombre() + ".";
                }
            }
        }

        for (int f = filaMin; f <= filaMax; f++) {
            for (int c = colMin; c <= colMax; c++) {
                barcos[f][c] = barco;
            }
        }
        barco.setColocado(true);
        return "OK";
    }

    public int recibirDisparo(int f, int c) {
        if (disparos[f][c] != '-') {
            return REPETIDO;
        }
        if (barcos[f][c] == null) {
            disparos[f][c] = 'X';
            return AGUA;
        }
        disparos[f][c] = 'O';
        barcos[f][c].recibirImpacto();
        if (barcos[f][c].estaHundido()) {
            return HUNDIDO;
        }
        return TOCADO;
    }

    public Barco getBarcoEn(int f, int c) {
        return barcos[f][c];
    }

    public static String encabezado() {
        String linea = "   ";
        for (int c = 1; c <= TAM; c++) {
            linea += String.format("%3d", c);
        }
        return linea;
    }

    public String filaPropia(int f) {
        String linea = " " + (char) ('A' + f) + " ";
        for (int c = 0; c < TAM; c++) {
            char simbolo;
            if (barcos[f][c] != null && disparos[f][c] == 'O') {
                simbolo = '#';
            } else if (barcos[f][c] != null) {
                simbolo = 'O';
            } else if (disparos[f][c] == 'X') {
                simbolo = 'X';
            } else {
                simbolo = '-';
            }
            linea += "  " + simbolo;
        }
        return linea;
    }

    public String filaEnemiga(int f) {
        String linea = " " + (char) ('A' + f) + " ";
        for (int c = 0; c < TAM; c++) {
            linea += "  " + disparos[f][c];
        }
        return linea;
    }
}
