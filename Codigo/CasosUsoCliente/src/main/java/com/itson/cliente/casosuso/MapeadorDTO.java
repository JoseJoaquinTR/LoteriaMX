package com.itson.cliente.casosuso;

import com.itson.cliente.casosuso.dto.CartaJuegoDTO;
import com.itson.cliente.casosuso.dto.CasillaJuegoDTO;
import com.itson.cliente.casosuso.dto.JugadorJuegoDTO;
import com.itson.cliente.casosuso.dto.ResultadoJugadaDTO;
import com.itson.cliente.casosuso.dto.TipoJugadaDTO;
import com.itson.cliente.dominio.CasillaInfo;
import com.itson.cliente.dominio.JugadorInfo;
import com.itson.cliente.dominio.ResultadoJugada;
import com.itson.cliente.dominio.TipoJugada;
import java.util.ArrayList;
import java.util.List;

final class MapeadorDTO {

    private MapeadorDTO() {
    }

    static TipoJugada aTipoJugada(TipoJugadaDTO dto) {
        return TipoJugada.valueOf(dto.name());
    }

    static TipoJugadaDTO aDTO(TipoJugada tipo) {
        return TipoJugadaDTO.valueOf(tipo.name());
    }

    static ResultadoJugadaDTO aDTO(ResultadoJugada resultado) {
        return ResultadoJugadaDTO.valueOf(resultado.name());
    }

    static JugadorJuegoDTO aDTO(JugadorInfo jugador) {
        List<CasillaJuegoDTO> casillas = new ArrayList<>();
        for (CasillaInfo casilla : jugador.casillas()) {
            CartaJuegoDTO carta = new CartaJuegoDTO(casilla.numeroCarta(), casilla.nombreCarta(), casilla.imagenCarta());
            casillas.add(new CasillaJuegoDTO(casilla.fila(), casilla.columna(), carta));
        }
        return new JugadorJuegoDTO(jugador.id(), jugador.nombre(), jugador.avatar(), casillas);
    }
}
