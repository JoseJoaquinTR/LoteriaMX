package mvcsalaespera;

import com.itson.cliente.casosuso.dto.JugadorJuegoDTO;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.*;

// Lo ve el solicitante: quien ya acepto y quien sigue pendiente.
public class DlgSolicitudEnviada extends DialogoSala {

    private static final int ANCHO = 520;
    private final List<JugadorJuegoDTO> jugadores = new ArrayList<>();
    private final Set<String> aceptados = new HashSet<>();
    private final JComponent lista = new JComponent() {
        @Override
        protected void paintComponent(Graphics g) {
            pintar(Estilo.suavizar(g));
        }
    };

    public DlgSolicitudEnviada(Frame duenio) {
        super(duenio, "Solicitud enviada", ANCHO, 280);
        contenido.add(lista);
    }

    private void pintar(Graphics2D g) {
        Estilo.textoCentrado(g, "Solicitud enviada", Estilo.fuente(34), Estilo.TITULO, ANCHO, 40);
        int y = 112;
        for (JugadorJuegoDTO jugador : jugadores) {
            Estilo.pintarAvatar(g, jugador.avatar(), jugador.nombre(), 40, y - 28, 56);
            Estilo.texto(g, jugador.nombre(), Estilo.fuente(22), Estilo.CAFE_NOMBRE, 116, y);
            boolean acepto = aceptados.contains(jugador.nombre());
            Estilo.texto(g, acepto ? "Aceptado" : "Pendiente...", Estilo.fuente(18), acepto ? Estilo.VERDE : Estilo.CAFE_PUNTAJES, 350, y);
            y += 72;
        }
        g.dispose();
    }

    // Recibe a los demas jugadores, todos empiezan pendientes
    public void mostrar(List<JugadorJuegoDTO> jugadores) {
        this.jugadores.clear();
        this.jugadores.addAll(jugadores);
        aceptados.clear();
        int alto = Math.max(280, 90 + this.jugadores.size() * 72);
        lista.setBounds(0, 0, ANCHO, alto);
        cambiarTamano(ANCHO, alto);
        mostrarSobreSala();
    }

    public void marcarAceptado(String nombre, int aceptados, int total) {
        this.aceptados.add(nombre);
        repaint();
    }
}
