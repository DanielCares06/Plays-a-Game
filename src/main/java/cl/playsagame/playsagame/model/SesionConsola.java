package cl.playsagame.playsagame.model;

public class SesionConsola  extends Sesion {
    private String modelo;
    private int jugadores;

    public SesionConsola(String codigo, Cliente cliente, String juego, int horas, String estado, String modelo, int jugadores) {
        super(codigo, cliente, juego, horas, estado);
        setModelo(modelo);
        setJugadores(jugadores);
    }

    public String getModelo() {
        return modelo;
    }
    public int getJugadores() {
        return jugadores;
    }

    public void setModelo(String modelo) {
        if (modelo == null || (!modelo.equals("PS5") && !modelo.equals("PS5 Pro")
                && !modelo.equals("Xbox Series S") && !modelo.equals("Xbox Series X"))) {
            throw new IllegalArgumentException("El modelo debe ser PS5, PS5 Pro, Xbox Series S o Xbox Series X");
        }
        this.modelo = modelo;
    }

    public void setJugadores(int jugadores) {
        if (jugadores < 1 || jugadores > 4) {
            throw new IllegalArgumentException("Los jugadores deben ser de 1 a 4");
        }
        this.jugadores = jugadores;
    }

    @Override
    public int precioBase() {
        if (aplicaOferta()) {
            return 4000;
        }
        return 5000;
    }

    @Override
    public int calcularExtras() {
        int extras = (jugadores - 1) * 500;
        if (modelo.equals("PS5 Pro") || modelo.equals("Xbox Series X")) {
            extras += 1000;
        }
        return extras;
    }
}