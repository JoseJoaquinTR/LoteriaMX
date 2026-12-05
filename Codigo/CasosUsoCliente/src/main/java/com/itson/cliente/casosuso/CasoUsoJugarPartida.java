package com.itson.cliente.casosuso;

import com.itson.cliente.casosuso.dto.CartaJuegoDTO;
import com.itson.cliente.casosuso.dto.CasillaJuegoDTO;
import com.itson.cliente.casosuso.dto.JugadorJuegoDTO;
import com.itson.cliente.casosuso.dto.ResultadoJugadaDTO;
import com.itson.cliente.casosuso.dto.TipoJugadaDTO;
import com.itson.cliente.dominio.IDominio;
import com.itson.cliente.dominio.ResultadoJugada;
import com.itson.cliente.dominio.TipoJugada;
import com.itson.protocolo.dto.CartaDTO;
import com.itson.protocolo.dto.CasillaDTO;
import com.itson.protocolo.dto.JugadaDTO;
import com.itson.protocolo.dto.Mensaje;
import com.itson.protocolo.dto.RegistroDTO;
import com.itson.protocolo.mensajes.TipoMensaje;

/**
 * Caso de uso Jugar partida del cliente. Coordina dominio, red y vista; no
 * tiene reglas del juego.
 */
class CasoUsoJugarPartida implements ICasoUsoCliente {

    private final IDominio dominio;
    private final int puertoLocal;
    private IEmisorRed emisorRed;
    private IObservadorPartida observador;
    private JugadorJuegoDTO jugadorLocal;

    CasoUsoJugarPartida(IDominio dominio, int puertoLocal) {
        this.dominio = dominio;
        this.puertoLocal = puertoLocal;
    }

    @Override
    public void setEmisorRed(IEmisorRed emisorRed) {
        this.emisorRed = emisorRed;
    }

    @Override
    public void setObservador(IObservadorPartida observador) {
        this.observador = observador;
    }

    @Override
    public JugadorJuegoDTO crearJugador(int id, String nombre, String avatar) {
        jugadorLocal = MapeadorDTO.aDTO(dominio.crearJugadorLocal(id, nombre, avatar));
        return jugadorLocal;
    }

    @Override
    public void unirseAPartida() {
        RegistroDTO registro = new RegistroDTO(puertoLocal, jugadorLocal.nombre(), jugadorLocal.avatar());
        emisorRed.enviar(new Mensaje(TipoMensaje.REGISTRAR_JUGADOR, jugadorLocal.id(), registro));
    }

    @Override
    public void guardarCartaHistorial(CartaJuegoDTO carta) {
        dominio.guardarCartaHistorial(carta.numero(), carta.nombre(), carta.imagen());
    }

    @Override
    public boolean marcarCasilla(CasillaJuegoDTO casilla) {
        if (!dominio.marcarCasilla(casilla.fila(), casilla.columna())) {
            return false;
        }
        CasillaDTO dto = new CasillaDTO(casilla.fila(), casilla.columna());
        emisorRed.enviar(new Mensaje(TipoMensaje.MARCAR_CASILLA, jugadorLocal.id(), dto));
        return true;
    }

    @Override
    public ResultadoJugadaDTO marcarJugada(TipoJugadaDTO tipo) {
        TipoJugada jugada = MapeadorDTO.aTipoJugada(tipo);
        ResultadoJugada resultado = dominio.reclamarJugada(jugada);
        if (resultado == ResultadoJugada.VALIDA) {
            emisorRed.enviar(new Mensaje(TipoMensaje.RECLAMAR_JUGADA, jugadorLocal.id(), new JugadaDTO(jugada.name())));
        }
        return MapeadorDTO.aDTO(resultado);
    }

    @Override
    public void cartaRecibida(CartaDTO carta) {
        observador.cartaGritada(new CartaJuegoDTO(carta.numero(), carta.nombre(), carta.imagen()));
    }

    @Override
    public void finDeMazoRecibido() {
        observador.noCarta();
    }

    @Override
    public void casillaMarcadaRecibida(int idJugador, CasillaDTO casilla) {
        if (idJugador != jugadorLocal.id()) {
            observador.casillaMarcada(idJugador, new CasillaJuegoDTO(casilla.fila(), casilla.columna(), null));
        }
    }

    @Override
    public void jugadaReclamadaRecibida(int idJugador, JugadaDTO jugada) {
        if (idJugador != jugadorLocal.id()) {
            observador.jugadaMarcada(idJugador, TipoJugadaDTO.valueOf(jugada.tipo()));
        }
    }
}
