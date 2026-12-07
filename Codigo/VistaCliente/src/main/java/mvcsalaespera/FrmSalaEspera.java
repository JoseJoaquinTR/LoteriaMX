package mvcsalaespera;

import com.itson.cliente.casosuso.dto.JugadorJuegoDTO;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class FrmSalaEspera extends JFrame implements IObservadorSala {

    private final ControladorSalaEspera controlador;
    private final DlgSolicitudEnviada dlgEnviada;
    private final DlgConfirmacionSolicitud dlgConfirmacion;
    private final DlgMensaje dlgMensaje;
    private final PanelJugadores panelJugadores = new PanelJugadores();
    private final PanelAjustes panelAjustes = new PanelAjustes();
    private final JButton btnIniciar = Estilo.boton("Iniciar", Estilo.VERDE, Color.BLACK, 24);
    private boolean mensajeConOk;

    public FrmSalaEspera(ControladorSalaEspera controlador) {
        super("Lotería Mexicana");
        this.controlador = controlador;
        this.dlgEnviada = new DlgSolicitudEnviada(this);
        this.dlgConfirmacion = new DlgConfirmacionSolicitud(this, controlador);
        this.dlgMensaje = new DlgMensaje(this);
        construir();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void construir() {
        JPanel fondo = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Estilo.suavizar(g);
                g2.setColor(Estilo.FONDO);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
                Estilo.textoCentrado(g2, "SALA DE ESPERA", Estilo.fuente(46), Estilo.TITULO, getWidth(), 48);
                g2.dispose();
            }
        };
        fondo.setOpaque(false);
        fondo.setPreferredSize(new Dimension(982, 548));

        panelJugadores.setBounds(110, 120, 300, 340);
        panelAjustes.setBounds(470, 120, 400, 340);

        JButton btnSalir = Estilo.boton("Salir", Estilo.ROJO_SALIR, Color.WHITE, 24);
        btnSalir.setBounds(24, 492, 90, 40);
        btnSalir.addActionListener(e -> System.exit(0));

        btnIniciar.setBounds(852, 492, 106, 40);
        btnIniciar.setEnabled(false);
        btnIniciar.addActionListener(e -> solicitarInicio());

        fondo.add(panelJugadores);
        fondo.add(panelAjustes);
        fondo.add(btnSalir);
        fondo.add(btnIniciar);

        JPanel base = new JPanel(new BorderLayout());
        base.setBackground(Estilo.FONDO);
        base.add(fondo);
        setContentPane(base);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }

    public void solicitarInicio() {
        controlador.solicitarInicio();
    }

    // Las notificaciones llegan de hilos de red, se pinta en el hilo de Swing.
    @Override
    public void updateSolicitudEnviada(IModeloSala modelo) {
        // El dialogo muestra solo a los demas
        List<JugadorJuegoDTO> otros = new ArrayList<>(modelo.getJugadores());
        otros.removeIf(j -> j.id() == modelo.getJugadorLocal().id());
        SwingUtilities.invokeLater(() -> {
            btnIniciar.setEnabled(false);
            dlgMensaje.dispose();
            dlgEnviada.mostrar(otros);
        });
    }

    @Override
    public void updateConfirmacion(IModeloSala modelo) {
        JugadorJuegoDTO solicitante = modelo.getJugador(modelo.getIdSolicitante());
        int aceptados = modelo.getAceptados();
        int total = modelo.getTotal();
        SwingUtilities.invokeLater(() -> {
            btnIniciar.setEnabled(false);
            dlgMensaje.dispose();
            dlgConfirmacion.mostrar(solicitante, aceptados, total);
        });
    }

    @Override
    public void updateAceptacion(IModeloSala modelo) {
        String nombre = modelo.getJugador(modelo.getIdJugadorAfectado()).nombre();
        int aceptados = modelo.getAceptados();
        int total = modelo.getTotal();
        SwingUtilities.invokeLater(() -> {
            dlgEnviada.marcarAceptado(nombre, aceptados, total);
            dlgConfirmacion.actualizar(aceptados, total);
        });
    }

    @Override
    public void updateSolicitudCerrada(IModeloSala modelo) {
        boolean puede = modelo.puedeSolicitarInicio();
        SwingUtilities.invokeLater(() -> {
            dlgEnviada.dispose();
            dlgConfirmacion.dispose();
            btnIniciar.setEnabled(puede);
        });
    }

    @Override
    public void updateMensaje(IModeloSala modelo) {
        String mensaje = modelo.getMensaje();
        boolean conOk = !modelo.isSolicitudAceptada();
        SwingUtilities.invokeLater(() -> {
            mensajeConOk = conOk;
            mostrarMensaje(mensaje);
        });
    }

    @Override
    public void updateJugadores(IModeloSala modelo) {
        List<JugadorJuegoDTO> jugadores = modelo.getJugadores();
        boolean puede = modelo.puedeSolicitarInicio();
        SwingUtilities.invokeLater(() -> {
            panelJugadores.mostrar(jugadores);
            panelAjustes.mostrarNumJugadores(jugadores.size());
            btnIniciar.setEnabled(puede);
        });
    }

    @Override
    public void updateAjustes(IModeloSala modelo) {
        var nivel = modelo.getNivel();
        var puntajes = modelo.getPuntajes();
        SwingUtilities.invokeLater(() -> panelAjustes.mostrarAjustes(nivel, puntajes));
    }

    public void mostrarMensaje(String mensaje) {
        dlgMensaje.mostrar(mensaje, mensajeConOk);
    }
}
