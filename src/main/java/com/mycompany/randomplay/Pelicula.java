/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.randomplay;

/**
 * Clase de representación en el catálogo de Random Play
 * Definición de las longitudes de los caracteres y su almacenamiento
 * con RandomAccesFile
 */
public class Pelicula {
    
    //Longitudes maximas en caracteres de los campos de texto
    public static final int LONG_CODIGO = 7;
    public static final int LONG_TITULO = 35;
    public static final int LONG_GENERO = 15;
    public static final int LONG_SINOPSIS = 50;
    
    //Tamaño total del registro en bytes:
    // int(4) + codPel(14) + cliente(60) + tel(24) + fecha(20) + double(8) + boolean(1) + boolean(1) = 132 bytes
    public static final int TAMANO_REGISTRO = 231;
    
    private int idPelicula;
    private String codigo;
    private String titulo;
    private String genero;
    private String sinopsis;
    private double precioRenta;
    private int copiasDisponibles;
    private boolean activo;
    
    //Constructor vacio por defecto
    public Pelicula() {
        this.activo = true;
    }
    
    //Constructor usado por TareaImportación y formularios de alta
    public Pelicula(String codigo, String titulo, String genero, String sinopsis, double precioRenta, int copiasDisponibles) {
        this.codigo = codigo;
        this.titulo = titulo;
        this.genero = genero;
        this.sinopsis = sinopsis;
        this.precioRenta = precioRenta;
        this.copiasDisponibles = copiasDisponibles;
        this.activo = true;
    }

    //Constructor completo de 8 parámetros
    public Pelicula(int idPelicula, String codigo, String titulo, String genero, String sinopsis, double precioRenta, int copiasDisponibles, boolean activo) {
        this.idPelicula = idPelicula;
        this.codigo = codigo;
        this.titulo = titulo;
        this.genero = genero;
        this.sinopsis = sinopsis;
        this.precioRenta = precioRenta;
        this.copiasDisponibles = copiasDisponibles;
        this.activo = activo;
    }
    
    public int getIdPelicula() {
        return idPelicula;
    }

    public void setIdPelicula(int idPelicula) {
        this.idPelicula = idPelicula;
    }
    
        // Alias para compatibilidad con GestorPeliculasRAF
    public int getId() {
        return idPelicula;
    }

    public void setId(int id) {
        this.idPelicula = id;
    }
    
    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public String getSinopsis() {
        return sinopsis;
    }

    public void setSinopsis(String sinopsis) {
        this.sinopsis = sinopsis;
    }

    public double getPrecioRenta() {
        return precioRenta;
    }

    public void setPrecioRenta(double precioRenta) {
        this.precioRenta = precioRenta;
    }

    public int getCopiasDisponibles() {
        return copiasDisponibles;
    }

    public void setCopiasDisponibles(int copiasDisponibles) {
        this.copiasDisponibles = copiasDisponibles;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
    
    /**
     * Convierte los datos de la película para exportarla CSV.
     */
    public String toCSV() {
        return idPelicula + "," + codigo + "," + titulo.replace(",", " ") + ","
                + genero + "," + sinopsis.replace(",", " ") + ","
                + precioRenta + "," + copiasDisponibles;
    }

    @Override
    public String toString() {
        return codigo + " - " + titulo + " ($" + precioRenta + ")";
    }
 
}
