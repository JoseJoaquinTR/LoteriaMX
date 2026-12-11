package mvcregistro;

import com.itson.cliente.casosuso.dto.JugadorDTO;
import com.itson.cliente.casosuso.dto.PartidaDTO;

// Lo que la vista puede leer del modelo.
public interface IModeloRegistro {

    EstadoVistaRegistro getEstadoVista();

    JugadorDTO getJugadorLocal();

    PartidaDTO getPartida();

    String getMensaje();
}
