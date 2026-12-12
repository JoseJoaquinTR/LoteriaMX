package mvcjugarpartida;

import com.itson.cliente.casosuso.ICasoUso;
import com.itson.cliente.casosuso.IObservadorPartida;
import com.itson.cliente.casosuso.dto.CartaJuegoDTO;
import com.itson.cliente.casosuso.dto.CasillaJuegoDTO;
import com.itson.cliente.casosuso.dto.JugadorJuegoDTO;
import com.itson.cliente.casosuso.dto.NivelDTO;
import com.itson.cliente.casosuso.dto.ResultadoJugadaDTO;
import com.itson.cliente.casosuso.dto.ResultadoPartidaDTO;
import com.itson.cliente.casosuso.dto.TipoJugadaDTO;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class ModeloPartida implements IModelo, IObservadorPartida {

    private final ICasoUso casoUso;
    private IObservador observador;

    private final JugadorJuegoDTO jugadorLocal;
    private final NivelDTO nivel;

    private final Map<Integer, JugadorJuegoDTO> jugadoresRemotos = Collections.synchronizedMap(new LinkedHashMap<>());
    private final List<CartaJuegoDTO> historialCartas = new CopyOnWriteArrayList<>();
    private final Set<MarcaCasilla> casillasMarcadas = ConcurrentHashMap.newKeySet();
    private final Set<MarcaJugada> jugadasMarcadas = ConcurrentHashMap.newKeySet();
    private record MarcaCasilla(int idJugador, int fila, int columna) {
    }

    private record MarcaJugada(int idJugador, TipoJugadaDTO tipo) {
    }

    private CartaJuegoDTO cartaActual;
    private CasillaJuegoDTO casillaMarcada;
    private TipoJugadaDTO jugadaActual;
    private int idJugadorAfectado;
    private String mensaje;
    private ResultadoPartidaDTO resultado;
    private EventoModelo evento;
    private Runnable alSiguientePartida;

    public ModeloPartida(ICasoUso casoUso, JugadorJuegoDTO jugadorLocal, NivelDTO nivel) {
        this.casoUso = casoUso;
        this.jugadorLocal = jugadorLocal;
        this.nivel = nivel;
    }

    public void agregarObserver(IObservador observador) {
        this.observador = observador;
    }

    // Lo conecta quien arma la aplicacion: regresa a la sala.
    public void setAlSiguientePartida(Runnable alSiguientePartida) {
        this.alSiguientePartida = alSiguientePartida;
    }

    public void siguientePartida() {
        if (alSiguientePartida != null) {
            alSiguientePartida.run();
        }
    }

    public synchronized void agregarJugadorRemoto(JugadorJuegoDTO jugador) {
        jugadoresRemotos.put(jugador.id(), jugador);
        idJugadorAfectado = jugador.id();
        notificar(EventoModelo.TABLERO_REMOTO);
    }

    private void notificar(EventoModelo evento) {
        this.evento = evento;
        if (observador != null) {
            observador.update(this);
        }
    }

    @Override
    public synchronized void jugadoresPartida(List<JugadorJuegoDTO> remotos) {
        for (JugadorJuegoDTO remoto : remotos) {
            agregarJugadorRemoto(remoto);
        }
        notificar(EventoModelo.JUEGO_INICIADO);
    }

    @Override
    public synchronized void cartaGritada(CartaJuegoDTO cartaRecibida) {
        mensaje = null;
        cartaActual = cartaRecibida;
        historialCartas.add(cartaRecibida);
        notificar(EventoModelo.CARTA_GRITADA);
    }

    @Override
    public synchronized void jugadaRechazada(TipoJugadaDTO tipo) {
        jugadasMarcadas.remove(new MarcaJugada(jugadorLocal.id(), tipo));
        jugadaActual = tipo;
        idJugadorAfectado = jugadorLocal.id();
        notificar(EventoModelo.JUGADA_MARCADA);
        mensaje = "Ese puntaje ya lo gano otro jugador";
        notificar(EventoModelo.MENSAJE);
    }

    @Override
    public synchronized void partidaTerminada(ResultadoPartidaDTO resultado) {
        this.resultado = resultado;
        mensaje = null;
        notificar(EventoModelo.FIN_PARTIDA);
    }

    public synchronized void marcarCasilla(CasillaJuegoDTO casillaSeleccionada) {
        mensaje = null;
        if (casoUso.marcarCasilla(casillaSeleccionada)) {
            casillasMarcadas.add(new MarcaCasilla(jugadorLocal.id(), casillaSeleccionada.fila(), casillaSeleccionada.columna()));
            casillaMarcada = casillaSeleccionada;
            idJugadorAfectado = jugadorLocal.id();
            notificar(EventoModelo.CASILLA_MARCADA);
        } else {
            casillaMarcada = null;
            mensaje = "Esa casilla no corresponde a ninguna carta gritada, o ya esta marcada";
            notificar(EventoModelo.MENSAJE);
        }
    }

    public synchronized void marcarJugada(TipoJugadaDTO tipo) {
        mensaje = null;
        jugadaActual = tipo;
        ResultadoJugadaDTO resultadoJugada = casoUso.marcarJugada(tipo);
        idJugadorAfectado = jugadorLocal.id();
        switch (resultadoJugada) {
            case VALIDA -> {
                jugadasMarcadas.add(new MarcaJugada(jugadorLocal.id(), tipo));
                notificar(EventoModelo.JUGADA_MARCADA);
            }
            case NO_VALIDA -> {
                mensaje = "Ese puntaje no esta realmente completo";
                notificar(EventoModelo.MENSAJE);
            }
            case NO_DISPONIBLE -> {
                mensaje = "Ese puntaje ya fue reclamado antes";
                notificar(EventoModelo.MENSAJE);
            }
        }
    }

    @Override
    public synchronized void casillaMarcada(int idJugadorRemoto, CasillaJuegoDTO casillaRemota) {
        if (!jugadoresRemotos.containsKey(idJugadorRemoto)) {
            return;
        }
        casillasMarcadas.add(new MarcaCasilla(idJugadorRemoto, casillaRemota.fila(), casillaRemota.columna()));
        idJugadorAfectado = idJugadorRemoto;
        mensaje = null;
        notificar(EventoModelo.TABLERO_REMOTO);
    }

    @Override
    public synchronized void jugadaMarcada(int idJugadorRemoto, TipoJugadaDTO tipoRemoto) {
        if (!jugadoresRemotos.containsKey(idJugadorRemoto)) {
            return;
        }
        jugadasMarcadas.add(new MarcaJugada(idJugadorRemoto, tipoRemoto));
        idJugadorAfectado = idJugadorRemoto;
        mensaje = null;
        notificar(EventoModelo.TABLERO_REMOTO);
    }

    @Override
    public boolean estaCasillaMarcada(int idJugador, int fila, int columna) {
        return casillasMarcadas.contains(new MarcaCasilla(idJugador, fila, columna));
    }

    @Override
    public boolean estaJugadaMarcada(int idJugador, TipoJugadaDTO tipo) {
        return jugadasMarcadas.contains(new MarcaJugada(idJugador, tipo));
    }

    @Override
    public EventoModelo getEvento() {
        return evento;
    }

    @Override
    public CartaJuegoDTO getCarta() {
        return cartaActual;
    }

    @Override
    public List<CartaJuegoDTO> getHistorial() {
        return new ArrayList<>(historialCartas);
    }

    @Override
    public CasillaJuegoDTO getCasillaMarcada() {
        return casillaMarcada;
    }

    @Override
    public TipoJugadaDTO getJugada() {
        return jugadaActual;
    }

    @Override
    public int getIdJugadorAfectado() {
        return idJugadorAfectado;
    }

    @Override
    public String getMensaje() {
        return mensaje;
    }

    @Override
    public ResultadoPartidaDTO getResultado() {
        return resultado;
    }

    @Override
    public JugadorJuegoDTO getJugadorLocal() {
        return jugadorLocal;
    }

    @Override
    public NivelDTO getNivel() {
        return nivel;
    }

    @Override
    public JugadorJuegoDTO getJugadorRemoto(int idJugador) {
        return jugadoresRemotos.get(idJugador);
    }

    @Override
    public Collection<JugadorJuegoDTO> getJugadoresRemotos() {
        synchronized (jugadoresRemotos) {
            return new ArrayList<>(jugadoresRemotos.values());
        }
    }
}
