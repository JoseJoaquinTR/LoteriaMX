package mvcjugarpartida;

import com.itson.cliente.casosuso.dto.JugadorJuegoDTO;
import com.itson.cliente.casosuso.dto.TipoJugadaDTO;
import java.awt.*;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.*;

/**
 * PanelJugador: avatar, nombre y lista de puntajes de un jugador. 
 */
class PanelJugador extends JPanel {

    private static final TipoJugadaDTO[] ORDEN_LOCAL = {
        TipoJugadaDTO.LLENA, TipoJugadaDTO.CHORRO, TipoJugadaDTO.CUATRO_ESQUINAS, TipoJugadaDTO.CENTRO};
    private static final TipoJugadaDTO[] ORDEN_REMOTO = {
        TipoJugadaDTO.CHORRO, TipoJugadaDTO.CUATRO_ESQUINAS, TipoJugadaDTO.CENTRO, TipoJugadaDTO.LLENA};

    private final JugadorJuegoDTO jugador;
    private final IModelo modelo;
    private final Consumer<TipoJugadaDTO> alMarcar;
    private final Map<TipoJugadaDTO, JRadioButton> opciones = new EnumMap<>(TipoJugadaDTO.class);

    PanelJugador(JugadorJuegoDTO jugador, IModelo modelo, Consumer<TipoJugadaDTO> alMarcar) {
        this.jugador = jugador;
        this.modelo = modelo;
        this.alMarcar = alMarcar;
        boolean local = alMarcar != null;
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        int diametroAvatar = 34;
        int tamanoNombre = 14;
        int tamanoOpcion = 13;
        int separacionEncabezado = 8;
        int espacioAntesOpciones = 8;
        int separacionIcono = 14;
        int margenVertical = 2;
        int margenIzquierdo = 14;
        Color colorNombre = FrmPartida.CAFE_NOMBRE;
        TipoJugadaDTO[] orden = ORDEN_REMOTO;
        if (local) {
            diametroAvatar = 64;
            tamanoNombre = 30;
            tamanoOpcion = 20;
            separacionEncabezado = 18;
            espacioAntesOpciones = 12;
            separacionIcono = 26;
            margenVertical = 3;
            margenIzquierdo = 40;
            colorNombre = FrmPartida.NARANJA_NOMBRE;
            orden = ORDEN_LOCAL;
        }

        JPanel encabezado = new JPanel(new FlowLayout(FlowLayout.LEFT, separacionEncabezado, 0));
        encabezado.setOpaque(false);
        encabezado.add(new Avatar(diametroAvatar));
        JLabel nombre = new JLabel(jugador.nombre());
        nombre.setFont(FrmPartida.fuente(tamanoNombre));
        nombre.setForeground(colorNombre);
        encabezado.add(nombre);
        encabezado.setAlignmentX(LEFT_ALIGNMENT);
        encabezado.setMaximumSize(encabezado.getPreferredSize());
        add(encabezado);

        if (local) {
            add(Box.createVerticalStrut(14));
            JLabel titulo = new JLabel("Puntajes");
            titulo.setFont(FrmPartida.fuente(26));
            titulo.setForeground(FrmPartida.CAFE_PUNTAJES);
            titulo.setBorder(BorderFactory.createEmptyBorder(0, diametroAvatar + 18, 0, 0));
            titulo.setAlignmentX(LEFT_ALIGNMENT);
            add(titulo);
        }
        add(Box.createVerticalStrut(espacioAntesOpciones));

        // Sin ButtonGroup: un jugador puede tener varias jugadas marcadas
        for (TipoJugadaDTO tipo : orden) {
            JRadioButton opcion = new JRadioButton(texto(tipo));
            opcion.setOpaque(false);
            opcion.setFocusPainted(false);
            opcion.setFont(FrmPartida.fuente(tamanoOpcion));
            opcion.setForeground(FrmPartida.NARANJA_OPCION);
            opcion.setIconTextGap(separacionIcono);
            opcion.setBorder(BorderFactory.createEmptyBorder(margenVertical, margenIzquierdo, margenVertical, 6));
            opcion.setAlignmentX(LEFT_ALIGNMENT);
            if (local) {
                opcion.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            } else {
                opcion.setFocusable(false);
            }
            // El clic cambia el radio por si solo; despues se deja como diga el Puntaje
            opcion.addActionListener(e -> {
                if (local) {
                    marcarJugada(tipo);
                }
                actualizarJugada();
            });
            opciones.put(tipo, opcion);
            add(opcion);
        }
        actualizarJugada();
    }

    /**
     * Interaccion del usuario: clic sobre una jugada (Llena, Chorro...).
     */
    void marcarJugada(TipoJugadaDTO tipo) {
        alMarcar.accept(tipo);
    }

    /**
     * Marca los radios segun las jugadas que el jugador ya tiene en su
     * Puntaje.
     */
    void actualizarJugada() {
        opciones.forEach((tipo, opcion) -> opcion.setSelected(modelo.estaJugadaMarcada(jugador.id(), tipo)));
    }

    private static String texto(TipoJugadaDTO tipo) {
        return switch (tipo) {
            case LLENA -> "Llena";
            case CHORRO -> "Chorro";
            case CUATRO_ESQUINAS -> "4 esquinas";
            case CENTRO -> "Centro";
        };
    }

    private class Avatar extends JComponent {

        private final int diametro;

        Avatar(int diametro) {
            this.diametro = diametro;
            setPreferredSize(new Dimension(diametro, diametro));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = FrmPartida.suavizar(g);
            FrmPartida.pintarAvatar(g2, jugador.avatar(), jugador.nombre(), 0, 0, diametro);
            g2.dispose();
        }
    }
}
