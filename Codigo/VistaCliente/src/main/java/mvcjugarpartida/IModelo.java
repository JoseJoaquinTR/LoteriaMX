package mvcjugarpartida;

import com.itson.cliente.casosuso.dto.CartaJuegoDTO;
import com.itson.cliente.casosuso.dto.CasillaJuegoDTO;
import com.itson.cliente.casosuso.dto.JugadorJuegoDTO;
import com.itson.cliente.casosuso.dto.NivelDTO;
import com.itson.cliente.casosuso.dto.ResultadoPartidaDTO;
import com.itson.cliente.casosuso.dto.TipoJugadaDTO;
import java.util.Collection;
import java.util.List;

/**
 * Interfaz segregada de ModeloPartida: solo lo que la vista necesita
 */
public interface IModelo {

    public EventoModelo getEvento();

    public CartaJuegoDTO getCarta();

    public CasillaJuegoDTO getCasillaMarcada();

    public TipoJugadaDTO getJugada();

    public List<CartaJuegoDTO> getHistorial();

    public NivelDTO getNivel();

    public JugadorJuegoDTO getJugadorLocal();

    public Collection<JugadorJuegoDTO> getJugadoresRemotos();

    public JugadorJuegoDTO getJugadorRemoto(int idJugador);

    public boolean estaCasillaMarcada(int idJugador, int fila, int columna);

    public boolean estaJugadaMarcada(int idJugador, TipoJugadaDTO tipo);

    public int getIdJugadorAfectado();

    public String getMensaje();

    /**
     * Quien gano y la tabla de posiciones; null mientras la partida sigue.
     */
    public ResultadoPartidaDTO getResultado();
}
