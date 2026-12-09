package mvciniciarpartida;

import com.itson.cliente.casosuso.dto.CartaJuegoDTO;
import com.itson.cliente.casosuso.dto.TableroJuegoDTO;
import java.awt.*;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import javax.swing.*;
import mvcjugarpartida.FrmPartida;

public class FrmElegirTablero extends JFrame implements ISubscriptor {

    private static final Color FONDO = new Color(0xFDEAE6);
    private static final Color TITULO = new Color(0x8B2A1A);
    private static final Color NARANJA = new Color(0xF5A31A);
    private static final Color VERDE = new Color(0x2DC653);
    private static final Color CAFE = new Color(0xA67C62);
    private static final int TOTAL_TABLEROS = 54;
    private static final int LADO = 4;

    private final ControladorElegirTablero controlador;
    private final JButton[] botones = new JButton[TOTAL_TABLEROS + 1];
    private final JButton btnAleatorio = new JButton("Generar Tabla Aleatoria");
    private final JButton btnJugar = new JButton("¡JUGAR!");
    private final JLabel lblEstado = new JLabel(" ", SwingConstants.CENTER);
    private final PanelVistaPrevia vistaPrevia = new PanelVistaPrevia();
    private final Random azar = new Random();
    private List<TableroJuegoDTO> disponibles = List.of();

    public FrmElegirTablero(ControladorElegirTablero controlador) {
        super("Lotería Mexicana");
        this.controlador = controlador;
        construir();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void construir() {
        JPanel base = new JPanel(new BorderLayout(16, 12));
        base.setBackground(FONDO);
        base.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        JLabel titulo = new JLabel("ELEGIR TABLERO", SwingConstants.CENTER);
        titulo.setFont(new Font("Comic Sans MS", Font.BOLD, 40));
        titulo.setForeground(TITULO);
        base.add(titulo, BorderLayout.NORTH);

        JPanel rejilla = new JPanel(new GridLayout(0, 6, 6, 6));
        rejilla.setOpaque(false);
        for (int numero = 1; numero <= TOTAL_TABLEROS; numero++) {
            JButton boton = new JButton(String.valueOf(numero));
            boton.setFont(new Font("Comic Sans MS", Font.BOLD, 16));
            boton.setFocusPainted(false);
            boton.setEnabled(false);
            final int n = numero;
            boton.addActionListener(e -> controlador.seleccionarTablero(n));
            botones[numero] = boton;
            rejilla.add(boton);
        }
        JScrollPane lista = new JScrollPane(rejilla);
        lista.setBorder(BorderFactory.createEmptyBorder());
        lista.getViewport().setOpaque(false);
        lista.setOpaque(false);
        lista.setPreferredSize(new Dimension(380, 420));
        base.add(lista, BorderLayout.WEST);

        JPanel derecha = new JPanel(new BorderLayout(0, 12));
        derecha.setOpaque(false);
        derecha.add(vistaPrevia, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new GridLayout(3, 1, 0, 8));
        acciones.setOpaque(false);
        lblEstado.setFont(new Font("Comic Sans MS", Font.BOLD, 20));
        lblEstado.setForeground(TITULO);
        estilizar(btnAleatorio, NARANJA, Color.BLACK);
        estilizar(btnJugar, VERDE, Color.BLACK);
        btnAleatorio.setEnabled(false);
        btnJugar.setEnabled(false);
        btnAleatorio.addActionListener(e -> elegirAleatorio());
        btnJugar.addActionListener(e -> controlador.confirmarTablero());
        acciones.add(lblEstado);
        acciones.add(btnAleatorio);
        acciones.add(btnJugar);
        derecha.add(acciones, BorderLayout.SOUTH);
        base.add(derecha, BorderLayout.CENTER);
        JPanel centrado = new JPanel(new GridBagLayout());
        centrado.setBackground(FONDO);
        centrado.add(base);
        setContentPane(centrado);
        pack();
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    private static void estilizar(JButton boton, Color fondo, Color letra) {
        boton.setFont(new Font("Comic Sans MS", Font.BOLD, 20));
        boton.setBackground(fondo);
        boton.setForeground(letra);
        boton.setFocusPainted(false);
    }

    private void elegirAleatorio() {
        if (!disponibles.isEmpty()) {
            controlador.seleccionarTablero(disponibles.get(azar.nextInt(disponibles.size())).idTablero());
        }
    }

    @Override
    public void update(IModeloElegirTablero modelo) {
        EventoElegirTablero evento = modelo.getEvento();
        List<TableroJuegoDTO> tableros = modelo.getTablerosDisponibles();
        TableroJuegoDTO seleccionado = modelo.getTableroSeleccionado();
        boolean asignado = modelo.getTableroAsignado() != null;
        String mensaje = modelo.getMensaje();
        SwingUtilities.invokeLater(() -> {
            switch (evento) {
                case TABLEROS_DISPONIBLES, TABLERO_SELECCIONADO ->
                    mostrarTableros(tableros, seleccionado, asignado);
                case TABLERO_INVALIDO ->
                    mostrarAlerta(mensaje);
                case TABLERO_OCUPADO -> {
                    mostrarTableros(tableros, seleccionado, asignado);
                    mostrarAlerta(mensaje);
                }
                case TABLERO_ASIGNADO ->
                    mostrarAsignado(seleccionado);
                case ESPERAR_JUGADORES ->
                    mostrarEspera(mensaje);
                case PARTIDA_INICIADA ->
                    mostrarPartida();
            }
        });
    }

    private void mostrarTableros(List<TableroJuegoDTO> tableros, TableroJuegoDTO seleccionado, boolean asignado) {
        disponibles = tableros;
        Set<Integer> libres = new HashSet<>();
        for (TableroJuegoDTO tablero : tableros) {
            libres.add(tablero.idTablero());
        }
        for (int numero = 1; numero <= TOTAL_TABLEROS; numero++) {
            botones[numero].setEnabled(!asignado && libres.contains(numero));
            boolean resaltado = seleccionado != null && seleccionado.idTablero() == numero;
            botones[numero].setBackground(null);
            if (resaltado) {
                botones[numero].setBackground(NARANJA);
            }
        }
        vistaPrevia.mostrar(seleccionado);
        btnAleatorio.setEnabled(!asignado && !tableros.isEmpty());
        btnJugar.setEnabled(!asignado && seleccionado != null);
    }

    private void mostrarAlerta(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Elegir tablero", JOptionPane.WARNING_MESSAGE);
    }

    private void mostrarAsignado(TableroJuegoDTO tablero) {
        for (int numero = 1; numero <= TOTAL_TABLEROS; numero++) {
            botones[numero].setEnabled(false);
            botones[numero].setBackground(null);
            if (tablero != null && tablero.idTablero() == numero) {
                botones[numero].setBackground(NARANJA);
            }
        }
        vistaPrevia.mostrar(tablero);
        btnAleatorio.setEnabled(false);
        btnJugar.setEnabled(false);
    }

    private void mostrarEspera(String mensaje) {
        lblEstado.setText(mensaje);
    }

    private void mostrarPartida() {
        dispose();
    }

    private static class PanelVistaPrevia extends JPanel {

        private static final int ANCHO = 62;
        private static final int ALTO = 92;
        private static final int SEPARACION = 3;
        private TableroJuegoDTO tablero;

        PanelVistaPrevia() {
            setOpaque(false);
            setPreferredSize(new Dimension(LADO * ANCHO + (LADO - 1) * SEPARACION, LADO * ALTO + (LADO - 1) * SEPARACION));
        }

        void mostrar(TableroJuegoDTO tablero) {
            this.tablero = tablero;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (tablero == null) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            int[] numeros = tablero.numerosCartas();
            for (int i = 0; i < numeros.length; i++) {
                int x = (i % LADO) * (ANCHO + SEPARACION);
                int y = (i / LADO) * (ALTO + SEPARACION);
                FrmPartida.pintarCarta(g2, new CartaJuegoDTO(numeros[i], "Carta " + numeros[i], null), x, y, ANCHO, ALTO);
            }
            g2.dispose();
        }
    }
}
