package com.itson.cliente.casosuso;

import com.itson.cliente.casosuso.dto.CartaJuegoDTO;
import com.itson.cliente.casosuso.dto.CasillaJuegoDTO;
import com.itson.cliente.casosuso.dto.JugadorJuegoDTO;
import com.itson.cliente.casosuso.dto.ResultadoJugadaDTO;
import com.itson.cliente.casosuso.dto.TipoJugadaDTO;
import com.itson.cliente.dominio.entidades.Carta;
import com.itson.cliente.dominio.entidades.Casilla;
import com.itson.cliente.dominio.entidades.Jugador;
import com.itson.cliente.dominio.entidades.Puntaje;
import com.itson.cliente.dominio.entidades.Tablero;
import com.itson.cliente.dominio.enums.ResultadoJugada;
import com.itson.cliente.dominio.enums.TipoJugada;
import java.util.ArrayList;
import java.util.List;

final class MapeadorDTO {

    private MapeadorDTO() {
    }

    static Carta aCarta(CartaJuegoDTO dto) {
        return new Carta(dto.numero(), dto.nombre(), dto.imagen());
    }

    static Casilla aCasilla(CasillaJuegoDTO dto) {
        Carta carta = null;
        if (dto.carta() != null) {
            carta = aCarta(dto.carta());
        }
        return new Casilla(dto.fila(), dto.columna(), carta);
    }

    static Jugador aJugador(JugadorJuegoDTO dto) {
        List<Casilla> casillas = new ArrayList<>();
        for (CasillaJuegoDTO casilla : dto.casillas()) {
            casillas.add(aCasilla(casilla));
        }
        return new Jugador(dto.id(), dto.nombre(), dto.avatar(), new Tablero(casillas), new Puntaje());
    }

    static CartaJuegoDTO aDTO(Carta carta) {
        return new CartaJuegoDTO(carta.getNumero(), carta.getNombre(), carta.getImagen());
    }

    static TipoJugadaDTO aDTO(TipoJugada tipo) {
        return TipoJugadaDTO.valueOf(tipo.name());
    }

    static ResultadoJugadaDTO aDTO(ResultadoJugada resultado) {
        return ResultadoJugadaDTO.valueOf(resultado.name());
    }

    static JugadorJuegoDTO aDTO(Jugador jugador) {
        List<CasillaJuegoDTO> casillas = new ArrayList<>();
        for (Casilla casilla : jugador.getTablero().getCasillas()) {
            casillas.add(new CasillaJuegoDTO(casilla.getFila(), casilla.getColumna(), aDTO(casilla.getCarta())));
        }
        return new JugadorJuegoDTO(jugador.getId(), jugador.getNombre(), jugador.getAvatar(), casillas);
    }
}
