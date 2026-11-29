package mvcjugarpartida.vista;

import com.itson.cliente.casosuso.dto.CartaJuegoDTO;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;

/**
 * PanelCarta: ultima carta gritada.
 */
class PanelCarta extends JPanel {

    private CartaJuegoDTO carta;

    PanelCarta(int ancho, int alto) {
        setOpaque(false);
        setPreferredSize(new Dimension(ancho, alto));
    }

    void actualizarCarta(CartaJuegoDTO carta) {
        this.carta = carta;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (carta == null) {
            return;
        }
        Graphics2D g2 = FrmPartida.suavizar(g);
        FrmPartida.pintarCarta(g2, carta, 0, 0, getWidth(), getHeight());
        g2.dispose();
    }
}
