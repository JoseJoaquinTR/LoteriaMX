package com.itson.griton.casosuso;

import com.itson.protocolo.dto.CartaDTO;
import com.itson.protocolo.dto.FinPartidaDTO;
import com.itson.protocolo.dto.InicioJuegoDTO;
import com.itson.protocolo.dto.JugadorPartidaDTO;
import com.itson.protocolo.dto.ListaTablerosDTO;
import com.itson.protocolo.dto.PosicionDTO;
import com.itson.protocolo.dto.TableroDTO;
import com.itson.protocolo.dto.TipoPuntaje;
import com.itson.servidor.dominio.Carta;
import com.itson.servidor.dominio.JugadorInfo;
import com.itson.servidor.dominio.Posicion;
import com.itson.servidor.dominio.ResultadoPartida;
import com.itson.servidor.dominio.TableroInfo;
import com.itson.servidor.dominio.TipoJugada;
import java.util.List;

/**
 * Convierte entre los datos del dominio del servidor y los del protocolo.
 */
final class MapeadorDTO {

    private MapeadorDTO() {
    }

    static TipoJugada aTipoJugada(TipoPuntaje tipo) {
        return TipoJugada.valueOf(tipo.name());
    }

    static CartaDTO aDTO(Carta carta) {
        return new CartaDTO(carta.getNumero(), carta.getNombre(), carta.getImagen());
    }

    static int[] aNumeros(CartaDTO[] tablero) {
        if (tablero == null) {
            return null;
        }
        int[] numeros = new int[tablero.length];
        for (int i = 0; i < tablero.length; i++) {
            numeros[i] = tablero[i].numero();
        }
        return numeros;
    }

    static InicioJuegoDTO aDTO(List<JugadorInfo> jugadores) {
        JugadorPartidaDTO[] dtos = new JugadorPartidaDTO[jugadores.size()];
        for (int i = 0; i < dtos.length; i++) {
            JugadorInfo jugador = jugadores.get(i);
            CartaDTO[] tablero = jugador.tablero().stream().map(MapeadorDTO::aDTO).toArray(CartaDTO[]::new);
            dtos[i] = new JugadorPartidaDTO(jugador.id(), jugador.nombre(), jugador.avatar(), tablero);
        }
        return new InicioJuegoDTO(dtos);
    }

    static FinPartidaDTO aDTO(ResultadoPartida resultado) {
        PosicionDTO[] posiciones = new PosicionDTO[resultado.posiciones().size()];
        for (int i = 0; i < posiciones.length; i++) {
            Posicion p = resultado.posiciones().get(i);
            posiciones[i] = new PosicionDTO(p.lugar(), p.idJugador(), p.nombre(), p.avatar(), p.puntos());
        }
        return new FinPartidaDTO(resultado.idGanador(), posiciones);
    }

    static ListaTablerosDTO aListaTableros(List<TableroInfo> tableros) {
        TableroDTO[] dtos = new TableroDTO[tableros.size()];
        for (int i = 0; i < dtos.length; i++) {
            TableroInfo tablero = tableros.get(i);
            int[] numeros = new int[tablero.numerosCartas().size()];
            for (int j = 0; j < numeros.length; j++) {
                numeros[j] = tablero.numerosCartas().get(j);
            }
            dtos[i] = new TableroDTO(tablero.idTablero(), numeros);
        }
        return new ListaTablerosDTO(dtos);
    }
}
