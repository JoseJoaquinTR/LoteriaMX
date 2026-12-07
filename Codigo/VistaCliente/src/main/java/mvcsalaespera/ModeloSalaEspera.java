package mvcsalaespera;

import com.itson.cliente.casosuso.IObservadorSolicitud;
import com.itson.cliente.casosuso.ISolicitarInicio;
import com.itson.cliente.casosuso.dto.JugadorJuegoDTO;
import com.itson.cliente.casosuso.dto.NivelDTO;
import com.itson.cliente.casosuso.dto.TipoJugadaDTO;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ModeloSalaEspera implements IModeloSala, IObservadorSolicitud {

    private static final int MIN_JUGADORES = 2;
    private static final int MAX_JUGADORES = 3;

    private final ISolicitarInicio casosUso;
    private final JugadorJuegoDTO jugadorLocal;
    private final List<JugadorJuegoDTO> jugadores = new ArrayList<>();
    private IObservadorSala observador;

    private int idSolicitante;
    private int idJugadorAfectado;
    private int aceptados;
    private int total;
    private String mensaje;
    private boolean solicitudActiva;
    private boolean aceptada;
    private NivelDTO nivel;
    private final Map<TipoJugadaDTO, Integer> puntajes = new EnumMap<>(TipoJugadaDTO.class);

    public ModeloSalaEspera(ISolicitarInicio casosUso, JugadorJuegoDTO jugadorLocal) {
        this.casosUso = casosUso;
        this.jugadorLocal = jugadorLocal;
        jugadores.add(jugadorLocal);
    }

    // Al conectarse, la vista recibe los jugadores y ajustes actuales.
    public void agregarObserver(IObservadorSala observador) {
        this.observador = observador;
        notificarJugadores();
        observador.updateAjustes(this);
    }

    // Los jugadores de la sala (los manda quien la abre).
    public synchronized void setJugadores(List<JugadorJuegoDTO> jugadores) {
        this.jugadores.clear();
        this.jugadores.addAll(jugadores);
        notificarJugadores();
    }

    // Nivel y puntajes de la partida (los manda quien la abre).
    public synchronized void setAjustes(NivelDTO nivel, Map<TipoJugadaDTO, Integer> puntajes) {
        this.nivel = nivel;
        this.puntajes.clear();
        this.puntajes.putAll(puntajes);
        if (observador != null) {
            observador.updateAjustes(this);
        }
    }

    public synchronized void solicitarInicio() {
        solicitudActiva = true;
        idSolicitante = jugadorLocal.id();
        aceptados = 1;
        total = 0; // lo manda el servidor
        casosUso.solicitarInicio();
        notificarSolicitudEnviada();
    }

    public void responderSolicitud(boolean acepta) {
        casosUso.responderSolicitud(acepta);
    }

    @Override
    public synchronized void updateSolicitudRecibida(int idSolicitante, int total) {
        solicitudActiva = true;
        this.idSolicitante = idSolicitante;
        this.aceptados = 1;
        this.total = total;
        notificarConfirmacion();
    }

    @Override
    public synchronized void updateAceptacion(int idJugador, int aceptados, int total) {
        idJugadorAfectado = idJugador;
        this.aceptados = aceptados;
        this.total = total;
        notificarAceptacion();
    }

    @Override
    public synchronized void updateRechazo(int idJugador) {
        idJugadorAfectado = idJugador;
        cerrar(getJugador(idJugador).nombre() + " rechazó la solicitud");
    }

    @Override
    public synchronized void updateSolicitudAceptada() {
        aceptada = true;
        cerrar("¡Todos aceptaron la solicitud!");
    }

    @Override
    public synchronized void updateSolicitudRechazada() {
        cerrar("No se puede iniciar la partida");
    }

    private void cerrar(String mensaje) {
        solicitudActiva = false;
        this.mensaje = mensaje;
        notificarSolicitudCerrada();
        notificarMensaje();
    }

    public void notificarSolicitudEnviada() {
        if (observador != null) {
            observador.updateSolicitudEnviada(this);
        }
    }

    public void notificarConfirmacion() {
        if (observador != null) {
            observador.updateConfirmacion(this);
        }
    }

    public void notificarAceptacion() {
        if (observador != null) {
            observador.updateAceptacion(this);
        }
    }

    public void notificarSolicitudCerrada() {
        if (observador != null) {
            observador.updateSolicitudCerrada(this);
        }
    }

    public void notificarJugadores() {
        if (observador != null) {
            observador.updateJugadores(this);
        }
    }

    public void notificarMensaje() {
        if (observador != null) {
            observador.updateMensaje(this);
        }
    }

    @Override
    public JugadorJuegoDTO getJugadorLocal() {
        return jugadorLocal;
    }

    @Override
    public synchronized List<JugadorJuegoDTO> getJugadores() {
        return new ArrayList<>(jugadores);
    }

    // Si aun no se conoce (llega con el CU2), se nombra "JugadorN".
    @Override
    public synchronized JugadorJuegoDTO getJugador(int idJugador) {
        for (JugadorJuegoDTO jugador : jugadores) {
            if (jugador.id() == idJugador) {
                return jugador;
            }
        }
        return new JugadorJuegoDTO(idJugador, "Jugador" + idJugador, null, List.of());
    }

    @Override
    public int getIdSolicitante() {
        return idSolicitante;
    }

    @Override
    public int getIdJugadorAfectado() {
        return idJugadorAfectado;
    }

    @Override
    public int getAceptados() {
        return aceptados;
    }

    @Override
    public int getTotal() {
        return total;
    }

    @Override
    public String getMensaje() {
        return mensaje;
    }

    @Override
    public boolean isSolicitudAceptada() {
        return aceptada;
    }

    @Override
    public NivelDTO getNivel() {
        return nivel;
    }

    @Override
    public synchronized Map<TipoJugadaDTO, Integer> getPuntajes() {
        return new EnumMap<>(puntajes);
    }

    @Override
    public synchronized boolean puedeSolicitarInicio() {
        return !solicitudActiva && !aceptada && jugadores.size() >= MIN_JUGADORES && jugadores.size() <= MAX_JUGADORES;
    }
}
