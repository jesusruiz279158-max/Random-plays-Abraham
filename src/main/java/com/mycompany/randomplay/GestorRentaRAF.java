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
 * Gestiona la persistencia de objetos Renta mediante RandomAccessFile
 */
public class GestorRentaRAF {

    private final String rutaArchivo;

    /**
     * Construye el gestor y crea la carpeta contenedora si aún no existe.
     */
    public GestorRentaRAF(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
        File archivo = new File(rutaArchivo);
        if (archivo.getParentFile() != null && !archivo.getParentFile().exists()) {
            archivo.getParentFile().mkdirs();
        }
    }

    /**
     * Calcula el total de registros físicos almacenados en el archivo de rentas.
     */
    public synchronized int obtenerTotalRegistros() throws IOException {
        File archivo = new File(rutaArchivo);
        if (!archivo.exists()) {
            return 0;
        }
        return (int) (archivo.length() / Renta.TAMANO_REGISTRO);
    }

    /**
     * Guarda una nueva renta al final del archivo asignándole su ID consecutivo.
     */
    public synchronized void agregar(Renta renta) throws IOException {
        int nuevoId = obtenerTotalRegistros();
        renta.setIdRenta(nuevoId);
        renta.setActivo(true);

        try (RandomAccessFile raf = new RandomAccessFile(rutaArchivo, "rw")) {
            raf.seek((long) nuevoId * Renta.TAMANO_REGISTRO);
            escribirRegistro(raf, renta);
        }
    }

    /**
     * Busca una renta activa por su identificador numérico.
     */
    public synchronized Renta buscarPorId(int idRenta) throws IOException {
        if (idRenta < 0 || idRenta >= obtenerTotalRegistros()) {
            return null;
        }
        try (RandomAccessFile raf = new RandomAccessFile(rutaArchivo, "r")) {
            raf.seek((long) idRenta * Renta.TAMANO_REGISTRO);
            Renta r = leerRegistro(raf);
            return r.isActivo() ? r : null;
        }
    }

    /**
     * Lista todas las rentas activas registradas en el sistema.
     */
    public synchronized List<Renta> listarActivas() throws IOException {
        List<Renta> lista = new ArrayList<>();
        int total = obtenerTotalRegistros();
        if (total == 0) {
            return lista;
        }

        try (RandomAccessFile raf = new RandomAccessFile(rutaArchivo, "r")) {
            for (int i = 0; i < total; i++) {
                raf.seek((long) i * Renta.TAMANO_REGISTRO);
                Renta r = leerRegistro(raf);
                if (r.isActivo()) {
                    lista.add(r);
                }
            }
        }
        return lista;
    }

    /**
     * Modifica una renta existente (por ejemplo, para marcarla como devuelta).
     */
    public synchronized boolean modificar(Renta renta) throws IOException {
        int id = renta.getIdRenta();
        if (id < 0 || id >= obtenerTotalRegistros()) {
            return false;
        }
        try (RandomAccessFile raf = new RandomAccessFile(rutaArchivo, "rw")) {
            raf.seek((long) id * Renta.TAMANO_REGISTRO);
            escribirRegistro(raf, renta);
            return true;
        }
    }

    /**
     * Realiza la baja lógica de un registro de renta.
     */
    public synchronized boolean eliminarLogico(int idRenta) throws IOException {
        Renta r = buscarPorId(idRenta);
        if (r == null) {
            return false;
        }
        r.setActivo(false);
        return modificar(r);
    }

    //  Métodos de lectura/escritura 

    private void escribirRegistro(RandomAccessFile raf, Renta r) throws IOException {
        raf.writeInt(r.getIdRenta());                                               // 4 bytes
        escribirCadenaFija(raf, r.getCodigoPelicula(), Renta.LONG_CODIGO_PELICULA); // 14 bytes
        escribirCadenaFija(raf, r.getNombreCliente(), Renta.LONG_CLIENTE);          // 60 bytes
        escribirCadenaFija(raf, r.getTelefonoCliente(), Renta.LONG_TELEFONO);       // 24 bytes
        escribirCadenaFija(raf, r.getFechaRenta(), Renta.LONG_FECHA);               // 20 bytes
        raf.writeDouble(r.getMontoPagado());                                        // 8 bytes
        raf.writeBoolean(r.isDevuelta());                                           // 1 byte
        raf.writeBoolean(r.isActivo());                                             // 1 byte
    }

    private Renta leerRegistro(RandomAccessFile raf) throws IOException {
        Renta r = new Renta();
        r.setIdRenta(raf.readInt());
        r.setCodigoPelicula(leerCadenaFija(raf, Renta.LONG_CODIGO_PELICULA));
        r.setNombreCliente(leerCadenaFija(raf, Renta.LONG_CLIENTE));
        r.setTelefonoCliente(leerCadenaFija(raf, Renta.LONG_TELEFONO));
        r.setFechaRenta(leerCadenaFija(raf, Renta.LONG_FECHA));
        r.setMontoPagado(raf.readDouble());
        r.setDevuelta(raf.readBoolean());
        r.setActivo(raf.readBoolean());
        return r;
    }

    private void escribirCadenaFija(RandomAccessFile raf, String texto, int longitud) throws IOException {
        StringBuilder sb = new StringBuilder(texto != null ? texto : "");
        sb.setLength(longitud);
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
