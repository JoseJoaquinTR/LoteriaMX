package mvcsalaespera;

import java.awt.*;
import javax.swing.*;

// Base de los dialogos de la sala, con el mismo fondo que Resultados.
abstract class DialogoSala extends JDialog {

    protected final JPanel contenido = new JPanel(null);

    protected DialogoSala(Frame duenio, String titulo, int ancho, int alto) {
        super(duenio, titulo, false);
        JPanel fondo = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Estilo.suavizar(g);
                g2.setColor(Estilo.FONDO);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
                g2.dispose();
            }
        };
        fondo.setOpaque(false);
        contenido.setOpaque(false);
        fondo.add(contenido);

        JPanel base = new JPanel(new BorderLayout());
        base.setBackground(Estilo.FONDO);
        base.add(fondo);
        setContentPane(base);
        setResizable(false);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        cambiarTamano(ancho, alto);
    }

    protected void cambiarTamano(int ancho, int alto) {
        contenido.setPreferredSize(new Dimension(ancho, alto));
        pack();
    }

    protected void mostrarSobreSala() {
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }
}
