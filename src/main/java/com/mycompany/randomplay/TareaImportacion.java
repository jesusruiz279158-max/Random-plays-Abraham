/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.randomplay;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JProgressBar;
import javax.swing.SwingWorker;

/**
 * Tarea en segundo plano para importar registros de películas
 * desde un archivo CSV hacia el archivo binario de acceso aleatorio sin bloquear la UI.
 */
public class TareaImportacion extends SwingWorker<Integer, String> {

    private final File archivoCSV;
    private final GestorPeliculasRAF gestorPeliculas;
    private final JProgressBar barraProgreso;
    private final JLabel lblEstado;
    private final Runnable accionAlFinalizar;

    /**
     * Construye la tarea de importación masiva desde CSV.
     *
     */
    public TareaImportacion(File archivoCSV, GestorPeliculasRAF gestorPeliculas,
                            JProgressBar barraProgreso, JLabel lblEstado,
                            Runnable accionAlFinalizar) {
        this.archivoCSV = archivoCSV;
        this.gestorPeliculas = gestorPeliculas;
        this.barraProgreso = barraProgreso;
        this.lblEstado = lblEstado;
        this.accionAlFinalizar = accionAlFinalizar;
    }

    @Override
    protected Integer doInBackground() throws Exception {
        int importadas = 0;

        // Contar total de líneas para calcular el porcentaje real (0% a 100%)
        long totalLineas = Files.lines(archivoCSV.toPath(), StandardCharsets.UTF_8).count();
        if (totalLineas == 0) {
            return 0;
        }

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(archivoCSV), StandardCharsets.UTF_8))) {

            String linea;
            long lineaActual = 0;

            while ((linea = br.readLine()) != null) {
                if (isCancelled()) {
                    break;
                }

                lineaActual++;
                int porcentaje = (int) ((lineaActual * 100) / totalLineas);
                setProgress(Math.min(porcentaje, 100));

                linea = linea.trim();
                if (linea.isEmpty()) {
                    continue;
                }

                // Omitir fila de encabezados si existe
                if (lineaActual == 1 && linea.toLowerCase().startsWith("id,")) {
                    continue;
                }

                String[] partes = linea.split(",");
                // Formato esperado: id(0), codigo(1), titulo(2), genero(3), sinopsis(4), precio(5), copias(6)
                if (partes.length >= 7) {
                    try {
                        String codigo = partes[1].trim();
                        String titulo = partes[2].trim();
                        String genero = partes[3].trim();
                        String sinopsis = partes[4].trim();
                        double precio = Double.parseDouble(partes[5].trim());
                        int copias = Integer.parseInt(partes[6].trim());

                        Pelicula nueva = new Pelicula(codigo, titulo, genero, sinopsis, precio, copias);
                        gestorPeliculas.agregar(nueva);
                        importadas++;

                        publish("Importando: " + titulo + " (" + porcentaje + "%)");

                        // Breve pausa opcional para apreciar el avance en archivos pequeños
                        Thread.sleep(50);
                    } catch (NumberFormatException ex) {
                        publish("Línea " + lineaActual + " omitida por formato numérico inválido.");
                    }
                }
            }
        }

        return importadas;
    }

    @Override
    protected void process(List<String> chunks) {
        // Se ejecuta en el hilo de Swing: actualiza etiqueta y barra con el último mensaje
        if (!chunks.isEmpty() && lblEstado != null) {
            String ultimoMensaje = chunks.get(chunks.size() - 1);
            lblEstado.setText(ultimoMensaje);
        }
        if (barraProgreso != null) {
            barraProgreso.setValue(getProgress());
        }
    }

    @Override
    protected void done() {
        try {
            if (isCancelled()) {
                if (lblEstado != null) {
                    lblEstado.setText("Importación cancelada por el usuario.");
                }
                return;
            }

            int totalImportadas = get();
            if (barraProgreso != null) {
                barraProgreso.setValue(100);
            }
            if (lblEstado != null) {
                lblEstado.setText("Importación finalizada: " + totalImportadas + " películas agregadas.");
            }

            if (accionAlFinalizar != null) {
                accionAlFinalizar.run();
            }

            JOptionPane.showMessageDialog(null,
                    "Se importaron " + totalImportadas + " películas correctamente.",
                    "Importación CSV", JOptionPane.INFORMATION_MESSAGE);

        } catch (InterruptedException | ExecutionException e) {
            if (lblEstado != null) {
                lblEstado.setText("Error durante la importación.");
            }
            JOptionPane.showMessageDialog(null,
                    "Ocurrió un error al importar el archivo: " + e.getMessage(),
                    "Error de importación", JOptionPane.ERROR_MESSAGE);
        }
    }
}
