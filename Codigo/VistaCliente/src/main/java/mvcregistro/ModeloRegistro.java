package mvcregistro;

import com.itson.cliente.casosuso.ICasoUsoRegistro;
import com.itson.cliente.casosuso.IObservadorRegistro;
import com.itson.cliente.casosuso.dto.ConfiguracionDTO;
import com.itson.cliente.casosuso.dto.JugadorDTO;
import com.itson.cliente.casosuso.dto.PartidaDTO;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.swing.SwingUtilities;
import mvcingreso.ControladorIngreso;

public class ModeloRegistro implements IModeloRegistro, IObservadorRegistro {

    private final ICasoUsoRegistro casoUso;
    private final List<IObservadorRegistroVista> observadores = new CopyOnWriteArrayList<>();
    private EstadoVistaRegistro estadoVista = EstadoVistaRegistro.REGISTRO;
    private JugadorDTO jugadorLocal;
    private PartidaDTO partida;
    private String mensaje;
    private ControladorIngreso controladorIngreso;

    public ModeloRegistro(ICasoUsoRegistro casoUso) {
        this.casoUso = casoUso;
    }

    public void agregarObservador(IObservadorRegistroVista observador) {
        observadores.add(observador);
    }

    public void registrarJugador(String nombre, String avatar) {
        casoUso.registrarJugador(nombre, avatar);
    }

    public void configurarPartida(ConfiguracionDTO configuracion) {
        casoUso.configurarPartida(configuracion);
    }

    public void solicitarUnirse() {
        controladorIngreso.solicitarIngreso(jugadorLocal);
    }

    @Override
    public synchronized void updateAnfitrionAsignado(JugadorDTO jugador) {
        jugadorLocal = jugador;
        cambiar(EstadoVistaRegistro.CONFIGURAR_PARTIDA, null);
    }

    @Override
    public synchronized void updateJugadorRegistrado(JugadorDTO jugador) {
        jugadorLocal = jugador;
        cambiar(EstadoVistaRegistro.SOLICITAR_UNIRSE, null);
    }

    @Override
    public synchronized void updatePartidaConfigurada(PartidaDTO partida) {
        this.partida = partida;
        cambiar(EstadoVistaRegistro.SALA_ESPERA, null);
    }

    @Override
    public void updateErrorRegistro(String mensaje) {
        cambiar(EstadoVistaRegistro.ERROR, mensaje);
    }

    @Override
    public void updateErrorConfiguracion(String mensaje) {
        cambiar(EstadoVistaRegistro.ERROR, mensaje);
    }

    private synchronized void cambiar(EstadoVistaRegistro estado, String mensaje) {
        this.estadoVista = estado;
        this.mensaje = mensaje;
        // Las respuestas llegan en el hilo de red; las vistas se avisan en el de Swing
        SwingUtilities.invokeLater(() -> observadores.forEach(o -> o.actualizar(this)));
    }

    @Override
    public synchronized EstadoVistaRegistro getEstadoVista() {
        return estadoVista;
    }

    @Override
    public synchronized JugadorDTO getJugadorLocal() {
        return jugadorLocal;
    }

    @Override
    public synchronized PartidaDTO getPartida() {
        return partida;
    }

    @Override
    public synchronized String getMensaje() {
        return mensaje;
    }

    public void setControladorIngreso(ControladorIngreso controladorIngreso) {
        this.controladorIngreso = controladorIngreso;
    }

    public void mostrarResultadoIngreso(String mensaje) {
        cambiar(EstadoVistaRegistro.SOLICITAR_UNIRSE, mensaje);
    }

}
