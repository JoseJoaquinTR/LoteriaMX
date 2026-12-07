package mvcsalaespera;

import java.awt.*;
import javax.swing.*;

// Avisos de la sala: quien rechazo, no se puede iniciar o todos aceptaron.
class DlgMensaje extends DialogoSala {

    private static final int ANCHO = 520;
    private final JButton ok = Estilo.boton("Ok", Estilo.CAFE_PUNTAJES, Color.WHITE, 22);
    private final JComponent texto = new JComponent() {
        @Override
        protected void paintComponent(Graphics g) {
            pintar(Estilo.suavizar(g));
        }
    };
    private String mensaje;

    DlgMensaje(Frame duenio) {
        super(duenio, "Solicitud de inicio", ANCHO, 150);
        ok.setBounds(ANCHO - 120, 98, 80, 38);
        ok.addActionListener(e -> dispose());
        contenido.add(ok);
        contenido.add(texto);
    }

    private void pintar(Graphics2D g) {
        if (mensaje != null) {
            Estilo.textoCentrado(g, mensaje, Estilo.fuente(28), Estilo.TITULO, ANCHO, ok.isVisible() ? 50 : texto.getHeight() / 2);
        }
        g.dispose();
    }

    // Sin Ok se queda hasta que inicie la partida
    void mostrar(String mensaje, boolean conOk) {
        this.mensaje = mensaje;
        ok.setVisible(conOk);
        int alto = conOk ? 150 : 120;
        texto.setBounds(0, 0, ANCHO, alto);
        cambiarTamano(ANCHO, alto);
        repaint();
        mostrarSobreSala();
    }
}
