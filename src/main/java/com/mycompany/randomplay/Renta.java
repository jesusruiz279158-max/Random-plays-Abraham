/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.randomplay;

/*
*Clase que representa la transacción de la renta de las peliculas
*Defina las longitudes de los cracateres para el almacenamiento
*con RandomAccesFile
*/
public class Renta {
    //Longitudes de los caracteres
    public static final int LONG_CODIGO_PELICULA = 7;
    public static final int LONG_CLIENTE = 30;
    public static final int LONG_TELEFONO = 12;
    public static final int LONG_FECHA = 10;
    
    // Tamaño total del registro
    public static final int TAMANO_REGISTRO = 132;
    
    private int idRenta;
    private String codigoPelicula;
    private String nombreCliente;
    private String telefonoCliente;
    private String fechaRenta;
    private double montoPagado;
    private boolean devuelta;
    private boolean activo;

    
    //Constructor vacio por defecto
    public Renta() {
        this.devuelta = false;
        this.activo = true;
    }
    
    //Constructor de los parametors de la renta
    public Renta(int idRenta, String codigoPelicula, String nombreCliente, String telefonoCliente, String fechaRenta, double montoPagado, boolean devuelta, boolean activo) {
        this.idRenta = idRenta;
        this.codigoPelicula = codigoPelicula;
        this.nombreCliente = nombreCliente;
        this.telefonoCliente = telefonoCliente;
        this.fechaRenta = fechaRenta;
        this.montoPagado = montoPagado;
        this.devuelta = devuelta;
        this.activo = activo;
    }

    public int getIdRenta() {
        return idRenta;
    }

    public void setIdRenta(int idRenta) {
        this.idRenta = idRenta;
    }

    public String getCodigoPelicula() {
        return codigoPelicula;
    }

    public void setCodigoPelicula(String codigoPelicula) {
        this.codigoPelicula = codigoPelicula;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getTelefonoCliente() {
        return telefonoCliente;
    }

    public void setTelefonoCliente(String telefonoCliente) {
        this.telefonoCliente = telefonoCliente;
    }

    public String getFechaRenta() {
        return fechaRenta;
    }

    public void setFechaRenta(String fechaRenta) {
        this.fechaRenta = fechaRenta;
    }

    public double getMontoPagado() {
        return montoPagado;
    }

    public void setMontoPagado(double montoPagado) {
        this.montoPagado = montoPagado;
    }

    public boolean isDevuelta() {
        return devuelta;
    }

    public void setDevuelta(boolean devuelta) {
        this.devuelta = devuelta;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
    
    
    
    
}
