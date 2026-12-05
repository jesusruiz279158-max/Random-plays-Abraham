package com.mycompany.randomplay;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class DialogBusquedaReemplazo extends JDialog {

    private final GestorPeliculasRAF gestorPeliculas;
    private final Runnable alActualizar;

    private JTextField txtBuscarRegex;
    private JTextField txtReemplazarPor;
    private JCheckBox chkIgnorarMayusculas;
    private JTextArea txtResultados;

    public DialogBusquedaReemplazo(Frame parent, GestorPeliculasRAF gestorPeliculas, Runnable alActualizar) {
        super(parent, "Buscar y Reemplazar en Sinopsis (Regex)", true);
        this.gestorPeliculas = gestorPeliculas;
        this.alActualizar = alActualizar;
        iniciarComponentes();
    }

    private void iniciarComponentes() {
        setSize(520, 400);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout(10, 10));

        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        panelFormulario.add(new JLabel("Expresion Regular (Buscar):"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtBuscarRegex = new JTextField();
        panelFormulario.add(txtBuscarRegex, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        panelFormulario.add(new JLabel("Reemplazar con:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtReemplazarPor = new JTextField();
        panelFormulario.add(txtReemplazarPor, gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        chkIgnorarMayusculas = new JCheckBox("Ignorar mayusculas y minusculas", true);
        panelFormulario.add(chkIgnorarMayusculas, gbc);

        add(panelFormulario, BorderLayout.NORTH);

        txtResultados = new JTextArea();
        txtResultados.setEditable(false);
        JScrollPane scroll = new JScrollPane(txtResultados);
        scroll.setBorder(BorderFactory.createTitledBorder("Vista previa / Resultados"));
        add(scroll, BorderLayout.CENTER);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnBuscar = new JButton("Buscar coincidencias");
        JButton btnReemplazar = new JButton("Reemplazar y Guardar");
        JButton btnCerrar = new JButton("Cerrar");

        btnBuscar.addActionListener(e -> ejecutarBusqueda(false));
        btnReemplazar.addActionListener(e -> ejecutarBusqueda(true));
        btnCerrar.addActionListener(e -> dispose());

        panelBotones.add(btnBuscar);
        panelBotones.add(btnReemplazar);
        panelBotones.add(btnCerrar);
        add(panelBotones, BorderLayout.SOUTH);
    }

    // Busca coincidencias con Pattern/Matcher y opcionalmente guarda el reemplazo en el archivo
    private void ejecutarBusqueda(boolean aplicarReemplazo) {
        String patronTexto = txtBuscarRegex.getText();
        if (patronTexto == null || patronTexto.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Escribe una expresion regular para buscar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Pattern patron;
        try {
            int flags = chkIgnorarMayusculas.isSelected() ? Pattern.CASE_INSENSITIVE : 0;
            patron = Pattern.compile(patronTexto, flags);
        } catch (PatternSyntaxException ex) {
            JOptionPane.showMessageDialog(this, "Expresion regular invalida:\n" + ex.getDescription(), "Error de Regex", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            List<Pelicula> peliculas = gestorPeliculas.listarActivas();
            StringBuilder reporte = new StringBuilder();
            int coincidencias = 0;

            for (Pelicula p : peliculas) {
                String sinopsisOriginal = p.getSinopsis() != null ? p.getSinopsis() : "";
                Matcher m = patron.matcher(sinopsisOriginal);

                if (m.find()) {
                    coincidencias++;
                    if (aplicarReemplazo) {
                        String nuevaSinopsis = m.replaceAll(txtReemplazarPor.getText());
                        p.setSinopsis(nuevaSinopsis);
                        gestorPeliculas.modificar(p);
                        reporte.append("[ACTUALIZADA] ").append(p.getCodigo()).append(" - ").append(p.getTitulo()).append("\n");
                        reporte.append("   Antes: ").append(sinopsisOriginal).append("\n");
                        reporte.append("   Ahora: ").append(nuevaSinopsis).append("\n\n");
                    } else {
                        reporte.append("[COINCIDENCIA] ").append(p.getCodigo()).append(" - ").append(p.getTitulo()).append("\n");
                        reporte.append("   Sinopsis: ").append(sinopsisOriginal).append("\n\n");
                    }
                }
            }

            if (coincidencias == 0) {
                txtResultados.setText("No se encontraron coincidencias para: " + patronTexto);
            } else {
                txtResultados.setText(reporte.toString());
                if (aplicarReemplazo && alActualizar != null) {
                    alActualizar.run();
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al procesar registros: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
