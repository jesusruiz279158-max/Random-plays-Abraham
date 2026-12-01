/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.randomplay;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class GestorArchivosUtil {

    public static void exportarPeliculasCSV(ArrayList<Pelicula> peliculas, String rutaArchivo) throws IOException {
        File archivo = new File(rutaArchivo);
        if (archivo.getParentFile() != null && !archivo.getParentFile().exists()) {
            archivo.getParentFile().mkdirs();
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivo))) {
            bw.write("ID,CODIGO,TITULO,GENERO,SINOPSIS,PRECIO,COPIAS");
            bw.newLine();

            for (Pelicula p : peliculas) {
                bw.write(p.toCSV());
                bw.newLine();
            }
        }
    }

    public static ArrayList<Pelicula> importarPeliculasCSV(String rutaArchivo) throws IOException {
        ArrayList<Pelicula> importadas = new ArrayList<>();
        File archivo = new File(rutaArchivo);
        if (!archivo.exists()) {
            return importadas;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            boolean primeraLinea = true;

            while ((linea = br.readLine()) != null) {
                if (primeraLinea) {
                    primeraLinea = false; // Saltar encabezado
                    continue;
                }
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] partes = linea.split(",");
                if (partes.length >= 7) {
                    try {
                        int id = Integer.parseInt(partes[0].trim());
                        String codigo = partes[1].trim();
                        String titulo = partes[2].trim();
                        String genero = partes[3].trim();
                        String sinopsis = partes[4].trim();
                        double precio = Double.parseDouble(partes[5].trim());
                        int copias = Integer.parseInt(partes[6].trim());

                        if (ValidadorRegex.validarCodigoCinta(codigo)) {
                            importadas.add(new Pelicula(id, codigo, titulo, genero, sinopsis, precio, copias, true));
                        }
                    } catch (NumberFormatException e) {
                        // Ignorar fila con numero invalido
                    }
                }
            }
        }
        return importadas;
    }

    // Copia byte por byte hacia la carpeta de respaldos
    public static void respaldarArchivoBinario(String rutaOrigen, String rutaDestino) throws IOException {
        File origen = new File(rutaOrigen);
        if (!origen.exists()) {
            return;
        }

        File destino = new File(rutaDestino);
        if (destino.getParentFile() != null && !destino.getParentFile().exists()) {
            destino.getParentFile().mkdirs();
        }

        try (FileInputStream fis = new FileInputStream(origen);
             FileOutputStream fos = new FileOutputStream(destino)) {

            byte[] buffer = new byte[1024];
            int bytesLeidos;
            while ((bytesLeidos = fis.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesLeidos);
            }
        }
    }

    public static String obtenerInfoCarpeta(String rutaCarpeta) {
        File carpeta = new File(rutaCarpeta);
        if (!carpeta.exists() || !carpeta.isDirectory()) {
            return "La carpeta '" + rutaCarpeta + "' aun no existe.";
        }

        File[] archivos = carpeta.listFiles();
        if (archivos == null || archivos.length == 0) {
            return "Carpeta '" + rutaCarpeta + "' vacia (0 archivos).";
        }

        StringBuilder info = new StringBuilder();
        info.append("Carpeta: ").append(carpeta.getAbsolutePath()).append("\n");
        for (File f : archivos) {
            info.append(" - ").append(f.getName())
                .append(" (").append(f.length()).append(" bytes)\n");
        }
        return info.toString();
    }
}