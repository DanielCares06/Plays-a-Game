package cl.playsagame.playsagame.model;

public class Cliente {
    private String rut;
    private String nombre;
    private String celular;

    public Cliente() {}

    public Cliente(String rut, String nombre, String celular) {
        setRut(rut);
        setNombre(nombre);
        setCelular(celular);
    }

    public String getRut(){
        return rut;
    }

    public String getNombre(){
        return nombre;
    }

    public String getCelular(){
        return celular;
    }

    public void setRut(String rut){
        if (rut == null || rut.trim().isEmpty()){
            throw new IllegalArgumentException("El rut no puede ser nulo ni estar vacío");
        }
        this.rut = rut;
    }

    public void setNombre(String nombre){
        if (nombre == null || nombre.trim().isEmpty()){
            throw new IllegalArgumentException("El nombre no puede ser nulo ni estar vacío");
        }
        this.nombre = nombre;
    }

    public void setCelular(String celular){
        if (celular == null || !celular.matches("\\d{9}")){
            throw new IllegalArgumentException("El número de celular debe tener 9 digitos");
        }
        this.celular = celular;
    }
}
