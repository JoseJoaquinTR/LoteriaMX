package mvcjugarpartida.modelo;

import com.itson.cliente.casosuso.ICasoUso;
import com.itson.cliente.casosuso.IObservadorPartida;
import com.itson.cliente.casosuso.dto.CartaJuegoDTO;
import com.itson.cliente.casosuso.dto.CasillaJuegoDTO;
import com.itson.cliente.casosuso.dto.JugadorJuegoDTO;
import com.itson.cliente.casosuso.dto.NivelDTO;
import com.itson.cliente.casosuso.dto.ResultadoJugadaDTO;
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

    public ModeloPartida(ICasoUso casoUso, JugadorJuegoDTO jugadorLocal, NivelDTO nivel) {
        this.casoUso = casoUso;
        this.jugadorLocal = jugadorLocal;
        this.nivel = nivel;
    }

    public void agregarObserver(IObservador observador) {
        this.observador = observador;
    }

    public void agregarJugadorRemoto(JugadorJuegoDTO jugador) {
        jugadoresRemotos.put(jugador.id(), jugador);
        idJugadorAfectado = jugador.id();
        notificarTableroJugador();
    }

    private void notificarCarta() {
        if (observador != null) {
            observador.updateCarta(this);
        }
    }

    private void notificarHistorial() {
        if (observador != null) {
            observador.updateHistorial(this);
        }
    }

    private void notificarCasilla() {
        if (observador != null) {
            observador.updateCasilla(this);
        }
    }

    private void notificarJugada() {
        if (observador != null) {
            observador.updateJugada(this);
        }
    }

    private void notificarTableroJugador() {
        if (observador != null) {
            observador.updateTableroJugador(this);
        }
    }

    private void notificarMensaje() {
        if (observador != null) {
            observador.updateMensaje(this);
        }
    }

    @Override
    public void cartaGritada(CartaJuegoDTO cartaRecibida) {
        mensaje = null;
        casoUso.guardarCartaHistorial(cartaRecibida);
        cartaActual = cartaRecibida;
        historialCartas.add(cartaRecibida);
        notificarCarta();
        notificarHistorial();
    }

    @Override
    public void noCarta() {
        mensaje = "Ya no quedan cartas en el mazo";
        cartaActual = null;
        notificarMensaje();
    }

    public void marcarCasilla(CasillaJuegoDTO casillaSeleccionada) {
        mensaje = null;
        if (casoUso.marcarCasilla(casillaSeleccionada)) {
            casillasMarcadas.add(new MarcaCasilla(jugadorLocal.id(), casillaSeleccionada.fila(), casillaSeleccionada.columna()));
            casillaMarcada = casillaSeleccionada;
            idJugadorAfectado = jugadorLocal.id();
            notificarCasilla();
        } else {
            casillaMarcada = null;
            mensaje = "Esa casilla no corresponde a ninguna carta gritada, o ya esta marcada";
            notificarMensaje();
        }
    }

    public void marcarJugada(TipoJugadaDTO tipo) {
        mensaje = null;
        jugadaActual = tipo;
        ResultadoJugadaDTO resultadoJugada = casoUso.marcarJugada(tipo);
        idJugadorAfectado = jugadorLocal.id();
        switch (resultadoJugada) {
            case VALIDA -> {
                jugadasMarcadas.add(new MarcaJugada(jugadorLocal.id(), tipo));
                notificarJugada();
            }
            case NO_VALIDA -> {
                mensaje = "Ese puntaje no esta realmente completo";
                notificarMensaje();
            }
            case NO_DISPONIBLE -> {
                mensaje = "Ese puntaje ya fue reclamado antes";
                notificarMensaje();
            }
        }
    }

    @Override
    public void casillaMarcada(int idJugadorRemoto, CasillaJuegoDTO casillaRemota) {
        if (!jugadoresRemotos.containsKey(idJugadorRemoto)) {
            return;
        }
        casillasMarcadas.add(new MarcaCasilla(idJugadorRemoto, casillaRemota.fila(), casillaRemota.columna()));
        idJugadorAfectado = idJugadorRemoto;
        mensaje = null;
        notificarTableroJugador();
    }

    @Override
    public void jugadaMarcada(int idJugadorRemoto, TipoJugadaDTO tipoRemoto) {
        if (!jugadoresRemotos.containsKey(idJugadorRemoto)) {
            return;
        }
        jugadasMarcadas.add(new MarcaJugada(idJugadorRemoto, tipoRemoto));
        idJugadorAfectado = idJugadorRemoto;
        mensaje = null;
        notificarTableroJugador();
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
