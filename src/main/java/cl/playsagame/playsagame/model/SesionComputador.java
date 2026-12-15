package cl.playsagame.playsagame.model;

public class SesionComputador extends Sesion{
    private String equipo;
    private String accesorio;

    public SesionComputador(String codigo, Cliente cliente, String juego, int horas, String estado, String equipo, String accesorio) {
        super(codigo, cliente, juego, horas, estado);
        setEquipo(equipo);
        setAccesorio(accesorio);
    }

    public String getEquipo() { return equipo; }
    public String getAccesorio() { return accesorio; }

    public void setEquipo(String equipo) {
        if (equipo == null || (!equipo.equals("R5+RTX3060") && !equipo.equals("R7+RTX5060"))) {
            throw new IllegalArgumentException("El equipo debe ser R5+RTX3060 o R7+RTX5060");
        }
        this.equipo = equipo;
    }

    public void setAccesorio(String accesorio) {
        if (accesorio == null || (!accesorio.equals("Ninguno") && !accesorio.equals("Control")
                && !accesorio.equals("Volante"))) {
            throw new IllegalArgumentException("El accesorio debe ser Ninguno, Control o Volante");
        }
        this.accesorio = accesorio;
    }

    @Override
    public int precioBase() {
        if (equipo.equals("R5+RTX3060")) {
            if (aplicaOferta()) {
                return 4000;
            }
            return 5000;
        }
        if (aplicaOferta()) {
            return 5000;
        }
        return 7000;
    }

    @Override
    public int calcularExtras() {
        if (accesorio.equals("Control")) {
            return 500;
        }
        if (accesorio.equals("Volante")) {
            return 1500;
        }
        return 0;
    }
}