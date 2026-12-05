package mvcjugarpartida;

import com.itson.cliente.casosuso.dto.PosicionJuegoDTO;
import com.itson.cliente.casosuso.dto.ResultadoPartidaDTO;
import java.awt.*;
import java.util.List;
import javax.swing.*;

/**
 * Pantalla de fin de partida: el ganador y la tabla de posiciones. Solo dibuja
 * lo que trae el resultado; no calcula puntos ni lugares. El acomodo depende
 * del numero de jugadores: con 2, el 1.o al centro y el 2.o a un lado; con 3,
 * podio (2.o, 1.o, 3.o); con 4, el mismo podio y el 4.o abajo.
 */
public class FrmResultados extends JDialog {

    private static final Color TITULO = new Color(0x8B2A1A);
    private static final Color NOMBRE = new Color(0x1FB5AC);
    private static final Color VERDE = new Color(0x2DC653);

    /**
     * @param alSiguientePartida que hacer al pedir otra partida (lo conecta
     * quien implemente iniciar otra partida); si es null, solo se cierra esta
     * ventana
     */
    public FrmResultados(Frame duenio, ResultadoPartidaDTO resultado, Runnable alSiguientePartida) {
        super(duenio, "Resultados", false);
        JPanel fondo = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = FrmPartida.suavizar(g);
                g2.setColor(FrmPartida.FONDO);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
                g2.dispose();
            }
        };
        fondo.setOpaque(false);
        fondo.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        fondo.add(new PanelPodio(resultado.posiciones()), BorderLayout.CENTER);
        fondo.add(crearBotones(alSiguientePartida), BorderLayout.SOUTH);

        JPanel marco = new JPanel(new BorderLayout());
        marco.setBackground(FrmPartida.MARCO);
        marco.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        marco.add(fondo);
        setContentPane(marco);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack();
        setLocationRelativeTo(duenio);
    }

    private JPanel crearBotones(Runnable alSiguientePartida) {
        JPanel botones = new JPanel();
        botones.setOpaque(false);
        botones.setLayout(new BoxLayout(botones, BoxLayout.Y_AXIS));
        JButton siguiente = crearBoton("Siguiente partida", VERDE, Color.BLACK);
        siguiente.addActionListener(e -> {
            dispose();
            if (alSiguientePartida != null) {
                alSiguientePartida.run();
            }
        });
        JButton salir = crearBoton("Salir", FrmPartida.ROJO_SALIR, Color.BLACK);
        salir.addActionListener(e -> System.exit(0));
        siguiente.setAlignmentX(CENTER_ALIGNMENT);
        salir.setAlignmentX(CENTER_ALIGNMENT);
        botones.add(siguiente);
        botones.add(Box.createVerticalStrut(6));
        botones.add(salir);
        return botones;
    }

    private static JButton crearBoton(String texto, Color fondo, Color letra) {
        JButton boton = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = FrmPartida.suavizar(g);
                g2.setColor(fondo);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        boton.setFont(FrmPartida.fuente(22));
        boton.setForeground(letra);
        boton.setContentAreaFilled(false);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(2, 14, 2, 14));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return boton;
    }

    /**
     * Dibuja el titulo y los lugares segun cuantos jugadores hay.
     */
    private static class PanelPodio extends JPanel {

        private static final int ANCHO = 760;
        private static final int ALTO_PODIO = 300;
        private static final int ALTO_CUARTO = 115;

        private final List<PosicionJuegoDTO> posiciones;

        PanelPodio(List<PosicionJuegoDTO> posiciones) {
            this.posiciones = posiciones;
            setOpaque(false);
            int alto = ALTO_PODIO + (posiciones.size() > 3 ? ALTO_CUARTO : 0);
            setPreferredSize(new Dimension(ANCHO, alto));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = FrmPartida.suavizar(g);
            int ancho = getWidth();
            g2.setFont(FrmPartida.fuente(46));
            g2.setColor(TITULO);
            String titulo = "GANADOR!!!";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(titulo, (ancho - fm.stringWidth(titulo)) / 2, fm.getAscent());

            int n = posiciones.size();
            if (n >= 1) {
                pintarLugar(g2, posiciones.get(0), ancho / 2, 70, 100);
            }
            if (n == 2) {
                pintarLugar(g2, posiciones.get(1), ancho * 4 / 5, 120, 76);
            }
            if (n >= 3) {
                pintarLugar(g2, posiciones.get(1), ancho * 4 / 5, 120, 76);
                pintarLugar(g2, posiciones.get(2), ancho / 5, 145, 66);
            }
            if (n >= 4) {
                pintarLugar(g2, posiciones.get(3), ancho / 2, ALTO_PODIO - 10, 50);
            }
            g2.dispose();
        }

        /**
         * Un lugar: numero, avatar, nombre y puntos, centrado en x.
         */
        private void pintarLugar(Graphics2D g2, PosicionJuegoDTO p, int x, int y, int diametro) {
            FrmPartida.pintarAvatar(g2, p.avatar(), p.nombre(), x - diametro / 2, y, diametro);

            g2.setColor(Color.BLACK);
            g2.setFont(FrmPartida.fuente(Math.max(18, diametro / 3)));
            String lugar = p.lugar() + ".º";
            FontMetrics fmLugar = g2.getFontMetrics();
            g2.drawString(lugar, x - diametro / 2 - fmLugar.stringWidth(lugar) - 6, y + fmLugar.getAscent());

            int tamanoNombre = Math.max(18, diametro * 3 / 10);
            g2.setFont(FrmPartida.fuente(tamanoNombre));
            g2.setColor(NOMBRE);
            FontMetrics fm = g2.getFontMetrics();
            int yNombre = y + diametro + fm.getAscent() + 4;
            g2.drawString(p.nombre(), x - fm.stringWidth(p.nombre()) / 2, yNombre);

            g2.setFont(FrmPartida.fuente(Math.max(14, tamanoNombre * 2 / 3)));
            g2.setColor(FrmPartida.CAFE_PUNTAJES);
            String puntos = "Puntaje: " + p.puntos();
            FontMetrics fmPuntos = g2.getFontMetrics();
            g2.drawString(puntos, x - fmPuntos.stringWidth(puntos) / 2, yNombre + fmPuntos.getAscent() + 4);
        }
    }
}
