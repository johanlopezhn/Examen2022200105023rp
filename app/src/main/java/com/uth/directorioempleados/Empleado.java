package com.uth.directorioempleados;

public class Empleado {
    private String id;
    private String nombre;
    private String cargo;
    private double latitud;
    private double longitud;

    // Requerido por Firebase
    public Empleado() { }

    public Empleado(String id, String nombre, String cargo, double latitud, double longitud) {
        this.id = id;
        this.nombre = nombre;
        this.cargo = cargo;
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }
    public double getLatitud() { return latitud; }
    public void setLatitud(double latitud) { this.latitud = latitud; }
    public double getLongitud() { return longitud; }
    public void setLongitud(double longitud) { this.longitud = longitud; }
}
