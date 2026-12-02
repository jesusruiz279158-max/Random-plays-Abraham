/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.randomplay;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;


/**
 * Gestiona la persistencia de objetos Pelicula mediante RandomAccessFile
 */
public class GestorPeliculasRAF {

    private final String rutaArchivo;

    /**
     * Construye el gestor y asegura que exista el directorio contenedor del archivo.
     */
    public GestorPeliculasRAF(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
        File archivo = new File(rutaArchivo);
        if (archivo.getParentFile() != null && !archivo.getParentFile().exists()) {
            archivo.getParentFile().mkdirs();
        }
    }

    /**
     * Calcula la cantidad total de registros (activos e inactivos) almacenados en el archivo.
     */
    public synchronized int obtenerTotalRegistros() throws IOException {
        File archivo = new File(rutaArchivo);
        if (!archivo.exists()) {
            return 0;
        }
        return (int) (archivo.length() / Pelicula.TAMANO_REGISTRO);
    }

    /**
     * Registra una nueva película al final del archivo asignándole su ID consecutivo.
     */
    public synchronized void agregar(Pelicula pelicula) throws IOException {
        int nuevoId = obtenerTotalRegistros();
        pelicula.setIdPelicula(nuevoId);
        pelicula.setActivo(true);

        try (RandomAccessFile raf = new RandomAccessFile(rutaArchivo, "rw")) {
            raf.seek((long) nuevoId * Pelicula.TAMANO_REGISTRO);
            escribirRegistro(raf, pelicula);
        }
    }

    /**
     * Consulta una película específica por su ID (posición en el archivo).
     */
    public synchronized Pelicula buscarPorId(int id) throws IOException {
        if (id < 0 || id >= obtenerTotalRegistros()) {
            return null;
        }
        try (RandomAccessFile raf = new RandomAccessFile(rutaArchivo, "r")) {
            raf.seek((long) id * Pelicula.TAMANO_REGISTRO);
            Pelicula p = leerRegistro(raf);
            return p.isActivo() ? p : null;
        }
    }

    /**
     * Busca una película activa por su código de inventario (ej. RP-0001).
     */
    public synchronized Pelicula buscarPorCodigo(String codigo) throws IOException {
        int total = obtenerTotalRegistros();
        try (RandomAccessFile raf = new RandomAccessFile(rutaArchivo, "r")) {
            for (int i = 0; i < total; i++) {
                raf.seek((long) i * Pelicula.TAMANO_REGISTRO);
                Pelicula p = leerRegistro(raf);
                if (p.isActivo() && p.getCodigo().equalsIgnoreCase(codigo.trim())) {
                    return p;
                }
            }
        }
        return null;
    }

    /**
     * Devuelve todas las películas activas registradas para llenar la JTable.
     */
    public synchronized List<Pelicula> listarActivas() throws IOException {
        List<Pelicula> lista = new ArrayList<>();
        int total = obtenerTotalRegistros();
        if (total == 0) {
            return lista;
        }

        try (RandomAccessFile raf = new RandomAccessFile(rutaArchivo, "r")) {
            for (int i = 0; i < total; i++) {
                raf.seek((long) i * Pelicula.TAMANO_REGISTRO);
                Pelicula p = leerRegistro(raf);
                if (p.isActivo()) {
                    lista.add(p);
                }
            }
        }
        return lista;
    }

    /**
     * Sobrescribe los datos de una película existente en su posición exacta.
     */
    public synchronized boolean modificar(Pelicula pelicula) throws IOException {
        int id = pelicula.getIdPelicula();
        if (id < 0 || id >= obtenerTotalRegistros()) {
            return false;
        }
        try (RandomAccessFile raf = new RandomAccessFile(rutaArchivo, "rw")) {
            raf.seek((long) id * Pelicula.TAMANO_REGISTRO);
            escribirRegistro(raf, pelicula);
            return true;
        }
    }

    /**
     * Realiza la baja lógica de una película marcando su estado activo como false.
     */
    public synchronized boolean eliminarLogico(int id) throws IOException {
        Pelicula p = buscarPorId(id);
        if (p == null) {
            return false;
        }
        p.setActivo(false);
        return modificar(p);
    }

    // Métodos de lectura/escritura 

    private void escribirRegistro(RandomAccessFile raf, Pelicula p) throws IOException {
        raf.writeInt(p.getIdPelicula());                                    // 4 bytes
        escribirCadenaFija(raf, p.getCodigo(), Pelicula.LONG_CODIGO);       // 14 bytes
        escribirCadenaFija(raf, p.getTitulo(), Pelicula.LONG_TITULO);       // 70 bytes
        escribirCadenaFija(raf, p.getGenero(), Pelicula.LONG_GENERO);       // 30 bytes
        escribirCadenaFija(raf, p.getSinopsis(), Pelicula.LONG_SINOPSIS);   // 100 bytes
        raf.writeDouble(p.getPrecioRenta());                                // 8 bytes
        raf.writeInt(p.getCopiasDisponibles());                             // 4 bytes
        raf.writeBoolean(p.isActivo());                                     // 1 byte
    }

    private Pelicula leerRegistro(RandomAccessFile raf) throws IOException {
        Pelicula p = new Pelicula();
        p.setIdPelicula(raf.readInt());
        p.setCodigo(leerCadenaFija(raf, Pelicula.LONG_CODIGO));
        p.setTitulo(leerCadenaFija(raf, Pelicula.LONG_TITULO));
        p.setGenero(leerCadenaFija(raf, Pelicula.LONG_GENERO));
        p.setSinopsis(leerCadenaFija(raf, Pelicula.LONG_SINOPSIS));
        p.setPrecioRenta(raf.readDouble());
        p.setCopiasDisponibles(raf.readInt());
        p.setActivo(raf.readBoolean());
        return p;
    }

    private void escribirCadenaFija(RandomAccessFile raf, String texto, int longitud) throws IOException {
        StringBuilder sb = new StringBuilder(texto != null ? texto : "");
        sb.setLength(longitud); // Rellena con caracteres nulos '\0' o recorta al tamaño exacto
        raf.writeChars(sb.toString());
    }

    private String leerCadenaFija(RandomAccessFile raf, int longitud) throws IOException {
        char[] chars = new char[longitud];
        for (int i = 0; i < longitud; i++) {
            chars[i] = raf.readChar();
        }
        return new String(chars).replace('\0', ' ').trim();
    }
}