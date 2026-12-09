package mvcsalaespera;

import com.itson.cliente.casosuso.dto.JugadorJuegoDTO;
import com.itson.cliente.casosuso.dto.NivelDTO;
import com.itson.cliente.casosuso.dto.TipoJugadaDTO;
import java.util.List;
import java.util.Map;

// Lo que la vista puede leer del modelo de la sala.
public interface IModeloSala {

    EventoSala getEvento();

    JugadorJuegoDTO getJugadorLocal();

    List<JugadorJuegoDTO> getJugadores();

    JugadorJuegoDTO getJugador(int idJugador);

    int getIdSolicitante();

    int getIdJugadorAfectado();

    int getAceptados();

    int getTotal();

    String getMensaje();

    boolean isSolicitudAceptada();

    // Con 2 o 3 jugadores, sin solicitud activa ni aceptada, con 4 se omite.
    boolean puedeSolicitarInicio();

    NivelDTO getNivel();

    // Valor de cada puntaje activo, los que no estan no se juegan.
    Map<TipoJugadaDTO, Integer> getPuntajes();
}
