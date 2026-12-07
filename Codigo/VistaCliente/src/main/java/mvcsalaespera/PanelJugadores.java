package mvcsalaespera;

import com.itson.cliente.casosuso.dto.JugadorJuegoDTO;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;

// Todos los jugadores de la sala.
class PanelJugadores extends JComponent {

    private final List<JugadorJuegoDTO> jugadores = new ArrayList<>();

    void mostrar(List<JugadorJuegoDTO> jugadores) {
        this.jugadores.clear();
        this.jugadores.addAll(jugadores);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Estilo.suavizar(g);
        Estilo.texto(g2, "Jugadores:", Estilo.fuente(28), Estilo.CAFE_PUNTAJES, 10, 24);
        int y = 88;
        for (JugadorJuegoDTO jugador : jugadores) {
            Estilo.pintarAvatar(g2, jugador.avatar(), jugador.nombre(), 18, y - 30, 60);
            Estilo.texto(g2, jugador.nombre(), Estilo.fuente(24), Estilo.CAFE_NOMBRE, 100, y);
            y += 74;
        }
        g2.dispose();
    }
}
