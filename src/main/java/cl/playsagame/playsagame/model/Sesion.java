package cl.playsagame.playsagame.model;

public abstract class Sesion implements Promocion {
    private String codigo;
    private Cliente cliente;
    private String juego;
    private int horas;
    private String estado;

    public Sesion(){}

    public Sesion(String codigo, Cliente cliente, String juego, int horas, String estado) {
        setCodigo(codigo);
        setCliente(cliente);
        setJuego(juego);
        setHoras(horas);
        setEstado(estado);
    }

    public String getCodigo() {
        return codigo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public String getJuego() {
        return juego;
    }

    public int getHoras() {
        return horas;
    }

    public String getEstado() {
        return estado;
    }

    private void setCodigo(String codigo) {
        if (codigo == null || !codigo.matches("SES-\\d{3}")){
            throw new IllegalArgumentException("El codigo no puede ser nulo y debe estar en el formato correcto como: SES-001");
        }
        this.codigo = codigo;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null){
            throw new IllegalArgumentException("El cliente no puede ser nulo");
        }
        this.cliente = cliente;
    }

    public void setJuego(String juego) {
        if (juego == null || juego.trim().isEmpty()){
            throw new IllegalArgumentException("El juego no puede ser nulo ni estar vacio");
        }
        this.juego = juego;
    }

    public void setHoras(int horas) {
        if (horas < 1 || horas > 8){
            throw new IllegalArgumentException("Las horas deben ser entre el rango de 1 a 8");
        }
        this.horas = horas;
    }

    public void setEstado(String estado) {
        if (estado == null || !estado.equals("Reservada") && !estado.equals("En juego") && !estado.equals("Finalizada")){
            throw new IllegalArgumentException("El estado no puede ser nulo, y debe ser Reservada, En juego, o Finalizada");
        }
        this.estado = estado;
    }

    public boolean aplicaOferta() {
        return horas >= 3;
    }

    public abstract int calcularExtras();

    public int calcularTotal() {
        return (precioBase() + calcularExtras()) * horas;
    }

    public void avanzarEstado() {
        if (estado.equals("Reservada")) {
            estado = "En juego";
        } else if (estado.equals("En juego")) {
            estado = "Finalizada";
        } else {
            throw new IllegalStateException("La sesión ya está en el último estado");
        }
    }
}
