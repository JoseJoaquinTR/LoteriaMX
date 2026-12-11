package mvcregistro;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Base de las ventanas del CU1. Cada ventana decide que hacer segun el estado
 * del modelo; ninguna conoce a otra.
 */
public abstract class VistaBase extends JFrame implements IObservadorRegistroVista {

    // Mismos colores que la sala de espera
    protected static final Color FONDO = new Color(0xFDEAE6);
    protected static final Color TITULO = new Color(0x8B2A1A);
    protected static final Color CAFE = new Color(0x7B3F2E);
    protected static final Color VERDE = new Color(0x2DC653);
    protected static final Color ERROR = new Color(0xC8101E);

    protected final ControladorRegistro controlador;
    protected final JPanel contenido = new JPanel();
    private final JLabel lblMensaje = new JLabel(" ", SwingConstants.CENTER);

    protected VistaBase(ControladorRegistro controlador, String titulo) {
        super("Lotería Mexicana");
        this.controlador = controlador;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel encabezado = new JLabel(titulo, SwingConstants.CENTER);
        encabezado.setFont(fuente(32));
        encabezado.setForeground(TITULO);
        lblMensaje.setFont(fuente(15));

        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setOpaque(false);

        JPanel base = new JPanel(new BorderLayout(0, 16));
        base.setBackground(FONDO);
        base.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        base.add(encabezado, BorderLayout.NORTH);
        base.add(contenido, BorderLayout.CENTER);
        base.add(lblMensaje, BorderLayout.SOUTH);
        setContentPane(base);
    }

    public void mostrar() {
        if (!isVisible()) {
            pack();
            setLocationRelativeTo(null);
            setVisible(true);
        }
    }

    public void ocultar() {
        setVisible(false);
    }

    protected void mostrarMensaje(String mensaje) {
        lblMensaje.setForeground(ERROR);
        lblMensaje.setText(mensaje == null ? " " : mensaje);
    }

    protected static Font fuente(int tamano) {
        return new Font("Comic Sans MS", Font.BOLD, tamano);
    }

    protected static JButton boton(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(fuente(20));
        boton.setBackground(VERDE);
        boton.setOpaque(true);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        return boton;
    }

    // Agrega un componente centrado con un espacio debajo
    protected void agregar(JComponent componente) {
        componente.setAlignmentX(Component.CENTER_ALIGNMENT);
        contenido.add(componente);
        contenido.add(javax.swing.Box.createVerticalStrut(12));
    }
}
