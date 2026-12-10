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
import com.itson.cliente.casosuso.dto.ConfiguracionDTO;
import com.itson.cliente.casosuso.dto.JugadorDTO;
import com.itson.cliente.casosuso.dto.NivelDTO;
import com.itson.protocolo.dto.ConfiguracionPartidaDTO;
import com.itson.protocolo.dto.PuntajeDTO;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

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

    static JugadorJuegoDTO aDTO(JugadorPartidaDTO jugador, int lado) {
        List<CasillaJuegoDTO> casillas = new ArrayList<>();
        CartaDTO[] tablero = jugador.tablero();
        for (int i = 0; i < tablero.length; i++) {
            casillas.add(new CasillaJuegoDTO(i / lado, i % lado, aDTO(tablero[i])));
        }
        return new JugadorJuegoDTO(jugador.id(), jugador.nombre(), jugador.avatar(), casillas);
    }

    // Registrarse como jugador (CU1)

    static JugadorDTO aJugadorDTO(JugadorInfo jugador, boolean esAnfitrion) {
        return new JugadorDTO(jugador.id(), jugador.nombre(), jugador.avatar(), esAnfitrion);
    }

    static Map<TipoJugada, Integer> aPuntajesDominio(Map<TipoJugadaDTO, Integer> puntajes) {
        Map<TipoJugada, Integer> resultado = new EnumMap<>(TipoJugada.class);
        puntajes.forEach((tipo, valor) -> resultado.put(aTipoJugada(tipo), valor));
        return resultado;
    }

    static ConfiguracionPartidaDTO aProtocolo(ConfiguracionDTO configuracion) {
        PuntajeDTO[] puntajes = configuracion.puntajes().entrySet().stream()
                .map(e -> new PuntajeDTO(TipoPuntaje.valueOf(e.getKey().name()), e.getValue()))
                .toArray(PuntajeDTO[]::new);
        return new ConfiguracionPartidaDTO(configuracion.dificultad().name(), configuracion.numJugadores(), puntajes);
    }

    static ConfiguracionDTO aDTO(ConfiguracionPartidaDTO configuracion) {
        Map<TipoJugadaDTO, Integer> puntajes = new EnumMap<>(TipoJugadaDTO.class);
        for (PuntajeDTO puntaje : configuracion.puntajes()) {
            puntajes.put(aDTO(puntaje.tipo()), puntaje.valor());
        }
        return new ConfiguracionDTO(NivelDTO.valueOf(configuracion.dificultad()), configuracion.maxJugadores(), puntajes);
    }

    static ResultadoPartidaDTO aDTO(FinPartidaDTO fin) {
        List<PosicionJuegoDTO> posiciones = new ArrayList<>();
        for (PosicionDTO p : fin.posiciones()) {
            posiciones.add(new PosicionJuegoDTO(p.lugar(), p.idJugador(), p.nombre(), p.avatar(), p.puntos()));
        }
        return new ResultadoPartidaDTO(fin.idGanador(), posiciones);
    }
}
