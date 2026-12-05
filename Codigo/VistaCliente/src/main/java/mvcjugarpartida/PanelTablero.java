package mvcjugarpartida;

import com.itson.cliente.casosuso.dto.CasillaJuegoDTO;
import com.itson.cliente.casosuso.dto.JugadorJuegoDTO;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.JPanel;

/**
 * PanelTablero: cuadricula de 16 cartas de un jugador. 
 */
class PanelTablero extends JPanel {

    private static final int TAMANO = 4;

    private final JugadorJuegoDTO jugador;
    private final IModelo modelo;
    private final int anchoCelda;
    private final int altoCelda;
    private final int separacion;
    private final Consumer<CasillaJuegoDTO> alSeleccionar;

    PanelTablero(JugadorJuegoDTO jugador, IModelo modelo, int anchoCelda, int altoCelda, int separacion, Consumer<CasillaJuegoDTO> alSeleccionar) {
        this.jugador = jugador;
        this.modelo = modelo;
        this.anchoCelda = anchoCelda;
        this.altoCelda = altoCelda;
        this.separacion = separacion;
        this.alSeleccionar = alSeleccionar;
        setOpaque(false);
        setPreferredSize(new Dimension(
                TAMANO * anchoCelda + (TAMANO - 1) * separacion,
                TAMANO * altoCelda + (TAMANO - 1) * separacion));
        setMaximumSize(getPreferredSize());

        if (alSeleccionar != null) {
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    int columna = e.getX() / (anchoCelda + separacion);
                    int fila = e.getY() / (altoCelda + separacion);
                    if (fila < TAMANO && columna < TAMANO) {
                        seleccionarCasilla(fila, columna);
                    }
                }
            });
        }
    }

    /**
     * Interaccion del usuario: clic sobre una casilla del tablero.
     */
    void seleccionarCasilla(int fila, int columna) {
        alSeleccionar.accept(jugador.buscarCasilla(fila, columna));
    }

    void actualizarCasilla() {
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = FrmPartida.suavizar(g);
        for (int fila = 0; fila < TAMANO; fila++) {
            for (int columna = 0; columna < TAMANO; columna++) {
                CasillaJuegoDTO casilla = jugador.buscarCasilla(fila, columna);
                int x = columna * (anchoCelda + separacion);
                int y = fila * (altoCelda + separacion);
                FrmPartida.pintarCarta(g2, casilla.carta(), x, y, anchoCelda, altoCelda);
                if (modelo.estaCasillaMarcada(jugador.id(), fila, columna)) {
                    FrmPartida.pintarFrijol(g2, x, y, anchoCelda, altoCelda);
                }
            }
        }
        g2.dispose();
    }
}
