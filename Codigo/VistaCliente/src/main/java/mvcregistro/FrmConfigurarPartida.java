package mvcregistro;

import com.itson.cliente.casosuso.dto.ConfiguracionDTO;
import com.itson.cliente.casosuso.dto.NivelDTO;
import com.itson.cliente.casosuso.dto.TipoJugadaDTO;
import java.awt.GridLayout;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

public class FrmConfigurarPartida extends VistaBase {

    // En el mismo orden que NivelDTO
    private final JComboBox<String> cmbNivel = new JComboBox<>(new String[]{"Principiante", "Intermedio", "Experto"});
    private final JComboBox<Integer> cmbJugadores = new JComboBox<>(new Integer[]{2, 3, 4});
    private final Map<TipoJugadaDTO, JCheckBox> activos = new EnumMap<>(TipoJugadaDTO.class);
    private final Map<TipoJugadaDTO, JSpinner> valores = new EnumMap<>(TipoJugadaDTO.class);

    public FrmConfigurarPartida(ControladorRegistro controlador) {
        super(controlador, "CONFIGURAR PARTIDA");
        JPanel campos = new JPanel(new GridLayout(0, 2, 12, 8));
        campos.setOpaque(false);
        campos.add(etiqueta("Dificultad"));
        campos.add(cmbNivel);
        campos.add(etiqueta("Número de jugadores"));
        cmbJugadores.setSelectedItem(4);
        campos.add(cmbJugadores);
        agregarPuntaje(campos, TipoJugadaDTO.LLENA, "Llena", 1000);
        agregarPuntaje(campos, TipoJugadaDTO.CHORRO, "Chorro", 100);
        agregarPuntaje(campos, TipoJugadaDTO.CUATRO_ESQUINAS, "4 esquinas", 300);
        agregarPuntaje(campos, TipoJugadaDTO.CENTRO, "Centro", 300);
        // La Llena termina la partida, siempre se juega
        activos.get(TipoJugadaDTO.LLENA).setEnabled(false);

        JButton btnCrear = boton("Crear partida");
        btnCrear.addActionListener(e -> configurarPartida());

        agregar(campos);
        agregar(btnCrear);
    }

    private JLabel etiqueta(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(fuente(16));
        etiqueta.setForeground(CAFE);
        return etiqueta;
    }

    private void agregarPuntaje(JPanel panel, TipoJugadaDTO tipo, String nombre, int valor) {
        JCheckBox activo = new JCheckBox(nombre, true);
        activo.setFont(fuente(16));
        activo.setForeground(CAFE);
        activo.setOpaque(false);
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(valor, 1, 100000, 50));
        activo.addItemListener(e -> spinner.setEnabled(activo.isSelected()));
        activos.put(tipo, activo);
        valores.put(tipo, spinner);
        panel.add(activo);
        panel.add(spinner);
    }

    private void configurarPartida() {
        mostrarMensaje(null);
        Map<TipoJugadaDTO, Integer> puntajes = new EnumMap<>(TipoJugadaDTO.class);
        activos.forEach((tipo, activo) -> {
            if (activo.isSelected()) {
                puntajes.put(tipo, (Integer) valores.get(tipo).getValue());
            }
        });
        NivelDTO nivel = NivelDTO.values()[cmbNivel.getSelectedIndex()];
        controlador.configurarPartida(new ConfiguracionDTO(nivel, (Integer) cmbJugadores.getSelectedItem(), puntajes));
    }

    @Override
    public void actualizar(IModeloRegistro modelo) {
        switch (modelo.getEstadoVista()) {
            case CONFIGURAR_PARTIDA ->
                mostrar();
            case REGISTRO, SALA_ESPERA, SOLICITAR_UNIRSE ->
                ocultar();
            case ERROR -> {
                if (isVisible()) {
                    mostrarMensaje(modelo.getMensaje());
                }
            }
        }
    }
}
