public class Jugador {
    private String nombre;
    private Tablero tablero;
    private Barco[] flota;

    public Jugador(String nombre) {
        this.nombre = nombre;
        this.tablero = new Tablero();
        this.flota = new Barco[5];
        flota[0] = new Barco("Portaaviones", 5);
        flota[1] = new Barco("Acorazado", 4);
        flota[2] = new Barco("Crucero", 3);
        flota[3] = new Barco("Submarino", 3);
        flota[4] = new Barco("Destructor", 2);
    }

    public String getNombre() {
        return nombre;
    }

    public Tablero getTablero() {
        return tablero;
    }

    public Barco[] getFlota() {
        return flota;
    }

    public boolean flotaCompleta() {
        for (Barco b : flota) {
            if (!b.isColocado()) {
                return false;
            }
        }
        return true;
    }

    public boolean haPerdido() {
        for (Barco b : flota) {
            if (!b.estaHundido()) {
                return false;
            }
        }
        return true;
    }
}
