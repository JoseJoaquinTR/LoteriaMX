package com.itson.cliente.casosuso;

import com.itson.cliente.casosuso.dto.CartaJuegoDTO;
import com.itson.cliente.casosuso.dto.CasillaJuegoDTO;
import com.itson.cliente.casosuso.dto.JugadorJuegoDTO;
import com.itson.cliente.casosuso.dto.PosicionJuegoDTO;
import com.itson.cliente.casosuso.dto.ResultadoJugadaDTO;
import com.itson.cliente.casosuso.dto.ResultadoPartidaDTO;
import com.itson.cliente.casosuso.dto.TipoJugadaDTO;
import com.itson.cliente.dominio.CasillaInfo;
import com.itson.cliente.dominio.JugadorInfo;
import com.itson.cliente.dominio.ResultadoJugada;
import com.itson.cliente.dominio.TipoJugada;
import com.itson.protocolo.dto.CartaDTO;
import com.itson.protocolo.dto.FinPartidaDTO;
import com.itson.protocolo.dto.JugadorPartidaDTO;
import com.itson.protocolo.dto.PosicionDTO;
import com.itson.protocolo.dto.TipoPuntaje;
import java.util.ArrayList;
import java.util.List;

/**
 * Convierte entre los datos del dominio, los del protocolo de red y los que
 * recibe la vista.
 */
final class MapeadorDTO {

    private MapeadorDTO() {
    }

    static TipoJugada aTipoJugada(TipoJugadaDTO dto) {
        return TipoJugada.valueOf(dto.name());
    }

    static TipoJugada aTipoJugada(TipoPuntaje tipo) {
        return TipoJugada.valueOf(tipo.name());
    }

    static TipoPuntaje aTipoPuntaje(TipoJugada tipo) {
        return TipoPuntaje.valueOf(tipo.name());
    }

    static TipoJugadaDTO aDTO(TipoJugada tipo) {
        return TipoJugadaDTO.valueOf(tipo.name());
    }

    static TipoJugadaDTO aDTO(TipoPuntaje tipo) {
        return TipoJugadaDTO.valueOf(tipo.name());
    }

    static ResultadoJugadaDTO aDTO(ResultadoJugada resultado) {
        return ResultadoJugadaDTO.valueOf(resultado.name());
    }

    static CartaJuegoDTO aDTO(CartaDTO carta) {
        return new CartaJuegoDTO(carta.numero(), carta.nombre(), carta.imagen());
    }

    static JugadorJuegoDTO aDTO(JugadorInfo jugador) {
        List<CasillaJuegoDTO> casillas = new ArrayList<>();
        for (CasillaInfo casilla : jugador.casillas()) {
            CartaJuegoDTO carta = new CartaJuegoDTO(casilla.numeroCarta(), casilla.nombreCarta(), casilla.imagenCarta());
            casillas.add(new CasillaJuegoDTO(casilla.fila(), casilla.columna(), carta));
        }
        return new JugadorJuegoDTO(jugador.id(), jugador.nombre(), jugador.avatar(), casillas);
    }

    /**
     * Las 16 cartas del tablero, por filas, para enviarlas al servidor.
     */
    static CartaDTO[] aTablero(JugadorJuegoDTO jugador, int lado) {
        CartaDTO[] tablero = new CartaDTO[lado * lado];
        for (CasillaJuegoDTO casilla : jugador.casillas()) {
            CartaJuegoDTO carta = casilla.carta();
            tablero[casilla.fila() * lado + casilla.columna()] = new CartaDTO(carta.numero(), carta.nombre(), carta.imagen());
        }
        return tablero;
    }

    static JugadorJuegoDTO aDTO(JugadorPartidaDTO jugador, int lado) {
        List<CasillaJuegoDTO> casillas = new ArrayList<>();
        CartaDTO[] tablero = jugador.tablero();
        for (int i = 0; i < tablero.length; i++) {
            casillas.add(new CasillaJuegoDTO(i / lado, i % lado, aDTO(tablero[i])));
        }
        return new JugadorJuegoDTO(jugador.id(), jugador.nombre(), jugador.avatar(), casillas);
    }

    static ResultadoPartidaDTO aDTO(FinPartidaDTO fin) {
        List<PosicionJuegoDTO> posiciones = new ArrayList<>();
        for (PosicionDTO p : fin.posiciones()) {
            posiciones.add(new PosicionJuegoDTO(p.lugar(), p.idJugador(), p.nombre(), p.avatar(), p.puntos()));
        }
        return new ResultadoPartidaDTO(fin.idGanador(), posiciones);
    }
}
