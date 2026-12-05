package com.mycompany.randomplay;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

public class HiloAutoguardado extends Thread {

    private final GestorPeliculasRAF gestorPeliculas;
    private final GestorRentaRAF gestorRentas;
    private final JLabel lblEstado;
    private volatile boolean ejecutando;
    private final int intervaloSegundos;

    public HiloAutoguardado(GestorPeliculasRAF gestorPeliculas, GestorRentaRAF gestorRentas, JLabel lblEstado, int intervaloSegundos) {
        this.gestorPeliculas = gestorPeliculas;
        this.gestorRentas = gestorRentas;
        this.lblEstado = lblEstado;
        this.intervaloSegundos = intervaloSegundos;
        this.ejecutando = true;
        setDaemon(true);
    }

    @Override
    public void run() {
        DateTimeFormatter formatoHora = DateTimeFormatter.ofPattern("HH:mm:ss");

        while (ejecutando) {
            try {
                Thread.sleep(intervaloSegundos * 1000L);

                if (!ejecutando) {
                    break;
                }

                // Sincronizar sobre los gestores para evitar choques con la ventana
                synchronized (gestorPeliculas) {
                    GestorArchivosUtil.respaldarArchivoBinario("datos/peliculas.dat", "respaldos/peliculas.bak");
                }
                synchronized (gestorRentas) {
                    GestorArchivosUtil.respaldarArchivoBinario("datos/rentas.dat", "respaldos/rentas.bak");
                }

                String horaActual = LocalTime.now().format(formatoHora);
                actualizarEtiqueta("Autoguardado activo | Ultimo respaldo: " + horaActual);

            } catch (InterruptedException e) {
                ejecutando = false;
                Thread.currentThread().interrupt();
            } catch (IOException e) {
                actualizarEtiqueta("Error en respaldo automatico: " + e.getMessage());
            }
        }
    }

    // Actualizar el JLabel desde el hilo seguro de Swing (EDT)
    private void actualizarEtiqueta(String texto) {
        if (lblEstado != null) {
            SwingUtilities.invokeLater(() -> lblEstado.setText(texto));
        }
    }

    public void detener() {
        ejecutando = false;
        this.interrupt();
    }
}
