package mvciniciarpartida;

import com.itson.cliente.casosuso.dto.TableroJuegoDTO;
import java.util.List;

public interface IModeloElegirTablero {

    EventoElegirTablero getEvento();

    List<TableroJuegoDTO> getTablerosDisponibles();

    TableroJuegoDTO getTableroSeleccionado();

    TableroJuegoDTO getTableroAsignado();

    String getMensaje();

    boolean isPartidaIniciada();
}
