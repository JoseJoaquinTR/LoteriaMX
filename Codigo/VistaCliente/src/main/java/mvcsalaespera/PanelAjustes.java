package mvcsalaespera;

import com.itson.cliente.casosuso.dto.NivelDTO;
import com.itson.cliente.casosuso.dto.TipoJugadaDTO;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.*;

// Ajustes de la partida: nivel, numero de jugadores y puntajes (solo lectura).
class PanelAjustes extends JPanel {

    private static final Color FONDO_NIVEL = new Color(0xCFC9E0);
    private static final Color TEXTO_NIVEL = new Color(0x6E6290);
    private static final Color FONDO_NUMERO = new Color(0xDCD6D4);
    private static final Color TEXTO_NUMERO = new Color(0x6E6E6E);

    private final Map<TipoJugadaDTO, JRadioButton> radios = new EnumMap<>(TipoJugadaDTO.class);
    private final Map<TipoJugadaDTO, JLabel> valores = new EnumMap<>(TipoJugadaDTO.class);
    private NivelDTO nivel;
    private int numJugadores;

    PanelAjustes() {
        super(null);
        setOpaque(false);
        agregarPuntaje(TipoJugadaDTO.LLENA, "Llena", 30, 190);
        agregarPuntaje(TipoJugadaDTO.CUATRO_ESQUINAS, "4 esquinas", 200, 190);
        agregarPuntaje(TipoJugadaDTO.CHORRO, "Chorro", 30, 260);
        agregarPuntaje(TipoJugadaDTO.CENTRO, "Centro", 200, 260);
    }

    // Radio como los de Jugar, pero no se puede cambiar
    private void agregarPuntaje(TipoJugadaDTO tipo, String nombre, int x, int y) {
        JRadioButton radio = new JRadioButton(nombre) {
            @Override
            protected void processMouseEvent(MouseEvent e) {
            }
        };
        radio.setOpaque(false);
        radio.setFocusable(false);
        radio.setFont(Estilo.fuente(20));
        radio.setForeground(Estilo.NARANJA_OPCION);
        radio.setIconTextGap(14);
        radio.setBounds(x, y, 170, 30);
        JLabel valor = new JLabel();
        valor.setFont(Estilo.fuente(14));
        valor.setForeground(Estilo.CAFE_PUNTAJES);
        valor.setBounds(x + 4, y + 30, 160, 20);
        radios.put(tipo, radio);
        valores.put(tipo, valor);
        add(radio);
        add(valor);
    }

    void mostrarAjustes(NivelDTO nivel, Map<TipoJugadaDTO, Integer> puntajes) {
        this.nivel = nivel;
        radios.forEach((tipo, radio) -> {
            Integer valor = puntajes.get(tipo);
            radio.setSelected(valor != null);
            valores.get(tipo).setText("Valor: " + (valor == null ? "-" : valor));
        });
        repaint();
    }

    void mostrarNumJugadores(int numJugadores) {
        this.numJugadores = numJugadores;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Estilo.suavizar(g);
        Estilo.textoCentrado(g2, "Ajustes de la partida:", Estilo.fuente(28), Estilo.CAFE_PUNTAJES, getWidth(), 24);
        if (nivel != null) {
            chip(g2, textoNivel(nivel), FONDO_NIVEL, TEXTO_NIVEL, getWidth() / 2 - 175);
        }
        if (numJugadores > 0) {
            chip(g2, numJugadores + (numJugadores == 1 ? " Jugador" : " Jugadores"), FONDO_NUMERO, TEXTO_NUMERO, getWidth() / 2 + 15);
        }
        Estilo.textoCentrado(g2, "Puntajes", Estilo.fuente(26), Estilo.CAFE_PUNTAJES, getWidth(), 160);
        g2.dispose();
    }

    private void chip(Graphics2D g, String texto, Color fondo, Color letra, int x) {
        g.setColor(fondo);
        g.fillRoundRect(x, 64, 160, 40, 8, 8);
        g.setFont(Estilo.fuente(20));
        int ancho = g.getFontMetrics().stringWidth(texto);
        Estilo.texto(g, texto, Estilo.fuente(20), letra, x + (160 - ancho) / 2, 84);
    }

    private static String textoNivel(NivelDTO nivel) {
        return switch (nivel) {
            case BASICO ->
                "Principiante";
            case INTERMEDIO ->
                "Intermedio";
            case EXPERTO ->
                "Experto";
        };
    }
}
