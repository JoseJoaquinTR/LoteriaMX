package mvcregistro;

import java.awt.Image;
import java.net.URL;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JToggleButton;

public class FrmRegistrarJugador extends VistaBase {

    private static final int NUM_AVATARES = 5;

    private final JTextField txtNombre = new JTextField(15);
    private final ButtonGroup avatares = new ButtonGroup();
    private final JPanel panelAvatares = new JPanel();
    private final JButton btnJugar = boton("Jugar");
    private boolean puedeSolicitarUnirse;

    public FrmRegistrarJugador(ControladorRegistro controlador) {
        super(controlador, "REGISTRO");
        JLabel lblNombre = new JLabel("Nombre:");
        lblNombre.setFont(fuente(20));
        lblNombre.setForeground(CAFE);
        txtNombre.setFont(fuente(18));
        txtNombre.setMaximumSize(txtNombre.getPreferredSize());

        panelAvatares.setOpaque(false);
        for (int i = 1; i <= NUM_AVATARES; i++) {
            panelAvatares.add(crearAvatar(i));
        }

        btnJugar.addActionListener(e -> accion());

        agregar(lblNombre);
        agregar(txtNombre);
        agregar(panelAvatares);
        agregar(btnJugar);
    }

    private JToggleButton crearAvatar(int numero) {
        String ruta = "/avatars/image " + numero + ".png";
        JToggleButton avatar = new JToggleButton();
        URL url = getClass().getResource(ruta);
        if (url == null) {
            avatar.setText("Avatar " + numero);
        } else {
            Image imagen = new ImageIcon(url).getImage().getScaledInstance(64, 64, Image.SCALE_SMOOTH);
            avatar.setIcon(new ImageIcon(imagen));
        }
        avatar.setActionCommand(ruta);
        avatar.setBorder(BorderFactory.createLineBorder(FONDO, 4));
        avatar.setContentAreaFilled(false);
        avatar.setFocusPainted(false);
        avatar.addItemListener(e -> avatar.setBorder(
                BorderFactory.createLineBorder(avatar.isSelected() ? VERDE : FONDO, 4)));
        avatares.add(avatar);
        return avatar;
    }

    private void accion() {
        mostrarMensaje(null);
        if (puedeSolicitarUnirse) {
            controlador.solicitarUnirse();
            return;
        }
        String avatar = avatares.getSelection() == null ? null : avatares.getSelection().getActionCommand();
        controlador.registrarJugador(txtNombre.getText(), avatar);
    }

    public void cambiarBotonASolicitarUnirse() {
        puedeSolicitarUnirse = true;
        btnJugar.setText("Solicitar unirse");
        txtNombre.setEnabled(false);
        panelAvatares.setEnabled(false);
        avatares.getElements().asIterator().forEachRemaining(a -> a.setEnabled(false));
        pack();
    }

    @Override
    public void actualizar(IModeloRegistro modelo) {
        switch (modelo.getEstadoVista()) {
            case REGISTRO ->
                mostrar();
            case CONFIGURAR_PARTIDA, SALA_ESPERA ->
                ocultar();
            case SOLICITAR_UNIRSE -> {
                cambiarBotonASolicitarUnirse();
                mostrarMensaje(modelo.getMensaje());
            }
            case ERROR -> {
                if (isVisible()) {
                    mostrarMensaje(modelo.getMensaje());
                }
            }
        }
    }
}
