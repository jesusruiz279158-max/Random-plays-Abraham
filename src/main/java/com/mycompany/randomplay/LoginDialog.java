package com.mycompany.randomplay;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Diálogo modal de inicio de sesión de Random Play.
 * <p>
 * Valida el formato del usuario y la contraseña con {@link ValidadorRegex}
 * y después compara las credenciales con una lista fija de usuarios.
 * Quien lo invoque puede consultar el resultado con {@link #isAutenticado()},
 * {@link #getUsuario()} y {@link #getRol()}.
 *
 * @author Isaac
 */
public class LoginDialog extends JDialog {

    /** Número máximo de intentos fallidos antes de cerrar el diálogo. */
    private static final int MAX_INTENTOS = 3;

    /** IDs de usuarios válidos. La posición coincide con {@link #PASSWORDS}. */
    private static final String[] USUARIOS = {"RP-2026M", "RP-2026E"};

    /** Contraseñas de los usuarios. La posición coincide con {@link #USUARIOS}. */
    private static final String[] PASSWORDS = {"Manager#2026", "Staff#2026"};

    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JCheckBox chkMostrar;
    private JButton btnEntrar;
    private JButton btnCancelar;
    private JLabel lblAyuda;

    private char caracterOculto;
    private boolean autenticado = false;
    private String usuario = null;
    private String rol = null;
    private int intentos = 0;

    /**
     * Crea el diálogo de inicio de sesión.
     *
     * @param padre ventana dueña del diálogo (puede ser null)
     */
    public LoginDialog(Frame padre) {
        super(padre, "Random Play - Iniciar sesión", true);
        initComponents();
        configurarEventos();
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setResizable(false);
        pack();
        setLocationRelativeTo(padre);
    }

    /**
     * Construye la interfaz usando BorderLayout, GridBagLayout y FlowLayout anidados.
     */
    private void initComponents() {
        JPanel contenido = new JPanel(new BorderLayout(10, 10));
        contenido.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // Título (BorderLayout, zona NORTH)
        JLabel titulo = new JLabel("Random Play", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        contenido.add(titulo, BorderLayout.NORTH);

        // Formulario (GridBagLayout)
        JPanel formulario = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        txtUsuario = new JTextField(15);
        txtPassword = new JPasswordField(15);
        caracterOculto = txtPassword.getEchoChar();
        chkMostrar = new JCheckBox("Mostrar contraseña");
        lblAyuda = new JLabel(" ");
        lblAyuda.setForeground(Color.RED);

        gbc.gridx = 0;
        gbc.gridy = 0;
        formulario.add(new JLabel("Usuario:"), gbc);
        gbc.gridx = 1;
        formulario.add(txtUsuario, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formulario.add(new JLabel("Contraseña:"), gbc);
        gbc.gridx = 1;
        formulario.add(txtPassword, gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        formulario.add(chkMostrar, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        formulario.add(lblAyuda, gbc);

        contenido.add(formulario, BorderLayout.CENTER);

        // Botones (FlowLayout)
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnEntrar = new JButton("Entrar");
        btnCancelar = new JButton("Cancelar");
        botones.add(btnEntrar);
        botones.add(btnCancelar);
        contenido.add(botones, BorderLayout.SOUTH);

        setContentPane(contenido);
        getRootPane().setDefaultButton(btnEntrar);
    }

    /**
     * Registra los listeners: ActionListener, DocumentListener y KeyListener.
     */
    private void configurarEventos() {
        // ActionListener: botón Entrar
        btnEntrar.addActionListener((ActionEvent e) -> {
            intentarLogin();
        });

        // ActionListener: botón Cancelar
        btnCancelar.addActionListener((ActionEvent e) -> {
            dispose();
        });

        // ActionListener: casilla para mostrar u ocultar la contraseña
        chkMostrar.addActionListener((ActionEvent e) -> {
            if (chkMostrar.isSelected()) {
                txtPassword.setEchoChar((char) 0);
            } else {
                txtPassword.setEchoChar(caracterOculto);
            }
        });

        // DocumentListener: avisa en vivo si el formato del usuario es incorrecto
        txtUsuario.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                actualizarAyuda();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                actualizarAyuda();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                actualizarAyuda();
            }
        });

        // KeyListener: la tecla ESC cierra el diálogo
        KeyAdapter cerrarConEsc = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    dispose();
                }
            }
        };
        txtUsuario.addKeyListener(cerrarConEsc);
        txtPassword.addKeyListener(cerrarConEsc);
    }

    /**
     * Muestra u oculta el aviso de formato según lo que escribe el usuario.
     */
    private void actualizarAyuda() {
        String texto = txtUsuario.getText().trim();
        if (texto.isEmpty() || ValidadorRegex.validarUsuario(texto)) {
            lblAyuda.setText(" ");
        } else {
            lblAyuda.setText("Formato esperado: RP-2026M o RP-2026E");
        }
    }

    /**
     * Valida los campos y comprueba las credenciales.
     * Si todo es correcto, guarda el usuario y el rol y cierra el diálogo.
     */
    private void intentarLogin() {
        String user = txtUsuario.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (!ValidadorRegex.validarUsuario(user)) {
            mostrarError("El usuario no es válido.\nDebe tener el formato RP-2026M o RP-2026E.",
                    txtUsuario);
            return;
        }
        if (!ValidadorRegex.validarPassword(pass)) {
            mostrarError("""
                         La contrase\u00f1a no es v\u00e1lida.
                         M\u00ednimo 8 caracteres, con una may\u00fascula, un n\u00famero y un s\u00edmbolo (@#$%&*!).""", txtPassword);
            return;
        }

        boolean credencialesCorrectas = false;
        for (int i = 0; i < USUARIOS.length; i++) {
            if (USUARIOS[i].equals(user) && PASSWORDS[i].equals(pass)) {
                credencialesCorrectas = true;
            }
        }

        if (!credencialesCorrectas) {
            intentos++;
            txtPassword.setText("");
            if (intentos >= MAX_INTENTOS) {
                JOptionPane.showMessageDialog(this,
                        "Demasiados intentos fallidos. Se cerrará el inicio de sesión.",
                        "Acceso denegado", JOptionPane.ERROR_MESSAGE);
                dispose();
            } else {
                mostrarError("Usuario o contraseña incorrectos.\nIntentos restantes: "
                        + (MAX_INTENTOS - intentos), txtPassword);
            }
            return;
        }

        autenticado = true;
        usuario = user;
        rol = ValidadorRegex.obtenerRol(user);
        dispose();
    }

    /**
     * Muestra un mensaje de error al usuario y regresa el foco al campo con problema.
     *
     * @param mensaje texto del error
     * @param campo   componente que recibirá el foco
     */
    private void mostrarError(String mensaje, JComponent campo) {
        JOptionPane.showMessageDialog(this, mensaje, "Error de inicio de sesión",
                JOptionPane.ERROR_MESSAGE);
        campo.requestFocusInWindow();
    }

    /**
     * Indica si el usuario inició sesión correctamente.
     *
     * @return true si las credenciales fueron aceptadas
     */
    public boolean isAutenticado() {
        return autenticado;
    }

    /**
     * Devuelve el ID del empleado que inició sesión.
     *
     * @return ID del usuario, o null si no hubo login
     */
    public String getUsuario() {
        return usuario;
    }

    /**
     * Devuelve el rol del usuario autenticado.
     *
     * @return "Manager" o "Staff", o null si no hubo login
     */
    public String getRol() {
        return rol;
    }

    /**
     * Prueba rápida del diálogo. Se puede borrar cuando se integre a la ventana principal.
     *
     * @param args argumentos de línea de comandos (no se usan)
     */
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> {
            LoginDialog dialogo = new LoginDialog(null);
            dialogo.setVisible(true);
            if (dialogo.isAutenticado()) {
                JOptionPane.showMessageDialog(null,
                        "Bienvenido " + dialogo.getUsuario() + " (" + dialogo.getRol() + ")");
            }
            System.exit(0);
        });
    }
}