package mvcsalaespera;

import com.itson.cliente.casosuso.dto.JugadorJuegoDTO;
import java.awt.*;
import javax.swing.*;

// Le pregunta a los demas jugadores si aceptan iniciar.
public class DlgConfirmacionSolicitud extends DialogoSala {

    private static final int ANCHO = 520;
    private final ControladorSalaEspera controlador;
    private JugadorJuegoDTO solicitante;
    private int aceptados;
    private int total;

    public DlgConfirmacionSolicitud(Frame duenio, ControladorSalaEspera controlador) {
        super(duenio, "Solicitud de inicio", ANCHO, 210);
        this.controlador = controlador;
        JComponent texto = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                pintar(Estilo.suavizar(g));
            }
        };
        texto.setBounds(0, 0, ANCHO, 140);

        JButton rechazar = Estilo.boton("Rechazar", Estilo.ROJO_SALIR, Color.WHITE, 22);
        rechazar.setBounds(40, 150, 140, 40);
        rechazar.addActionListener(e -> responderSolicitud(false));
        JButton aceptar = Estilo.boton("Aceptar", Estilo.VERDE, Color.BLACK, 22);
        aceptar.setBounds(ANCHO - 180, 150, 140, 40);
        aceptar.addActionListener(e -> responderSolicitud(true));

        contenido.add(texto);
        contenido.add(rechazar);
        contenido.add(aceptar);
    }

    private void pintar(Graphics2D g) {
        if (solicitante != null) {
            Estilo.pintarAvatar(g, solicitante.avatar(), solicitante.nombre(), 40, 24, 64);
            Estilo.texto(g, solicitante.nombre(), Estilo.fuente(26), Estilo.CAFE_NOMBRE, 124, 42);
            Estilo.texto(g, "Quiere iniciar la partida", Estilo.fuente(24), Estilo.CAFE_PUNTAJES, 124, 78);
            Estilo.textoCentrado(g, aceptados + "/" + total + " han aceptado...", Estilo.fuente(14), Estilo.CAFE_PUNTAJES, ANCHO, 118);
        }
        g.dispose();
    }

    public void mostrar(JugadorJuegoDTO solicitante, int aceptados, int total) {
        this.solicitante = solicitante;
        actualizar(aceptados, total);
        mostrarSobreSala();
    }

    public void actualizar(int aceptados, int total) {
        this.aceptados = aceptados;
        this.total = total;
        repaint();
    }

    public void responderSolicitud(boolean acepta) {
        dispose();
        controlador.responderSolicitud(acepta);
    }
}
