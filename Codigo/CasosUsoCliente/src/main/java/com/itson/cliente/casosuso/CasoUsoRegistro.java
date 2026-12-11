package com.itson.cliente.casosuso;

import com.itson.cliente.casosuso.dto.ConfiguracionDTO;
import com.itson.cliente.casosuso.dto.JugadorDTO;
import com.itson.cliente.casosuso.dto.PartidaDTO;
import com.itson.cliente.dominio.IDominio;
import com.itson.protocolo.dto.CartaDTO;
import com.itson.protocolo.dto.ConfiguracionPartidaDTO;
import com.itson.protocolo.dto.Mensaje;
import com.itson.protocolo.dto.RegistroDTO;
import com.itson.protocolo.mensajes.TipoMensaje;
import java.util.List;

// Caso de uso Registrarse como jugador (CU1) del cliente.
class CasoUsoRegistro implements ICasoUsoRegistroCliente {

    private final IDominio dominio;
    private final int idJugador;
    private final int puertoLocal;
    private IEmisorRed emisor;
    private IObservadorRegistro observador;
    private String nombrePendiente;
    private String avatarPendiente;
    private JugadorDTO jugadorLocal;

    CasoUsoRegistro(IDominio dominio, int idJugador, int puertoLocal) {
        this.dominio = dominio;
        this.idJugador = idJugador;
        this.puertoLocal = puertoLocal;
    }

    @Override
    public void setEmisor(IEmisorRed emisor) {
        this.emisor = emisor;
    }

    @Override
    public void setObservador(IObservadorRegistro observador) {
        this.observador = observador;
    }

    @Override
    public void registrarJugador(String nombre, String avatar) {
        String error = dominio.validarDatosRegistro(nombre, avatar);
        if (error != null) {
            observador.updateErrorRegistro(error);
            return;
        }
        nombrePendiente = nombre.strip();
        avatarPendiente = avatar;
        RegistroDTO registro = new RegistroDTO(nombrePendiente, avatarPendiente, new CartaDTO[0], puertoLocal);
        emisor.enviar(new Mensaje(TipoMensaje.VALIDAR_NOMBRE, idJugador, registro));
    }

    @Override
    public void configurarPartida(ConfiguracionDTO configuracion) {
        String error = dominio.validarConfiguracion(configuracion.numJugadores(),
                MapeadorDTO.aPuntajesDominio(configuracion.puntajes()));
        if (error != null) {
            observador.updateErrorConfiguracion(error);
            return;
        }
        emisor.enviar(new Mensaje(TipoMensaje.CONFIGURAR_PARTIDA, idJugador, MapeadorDTO.aProtocolo(configuracion)));
    }

    @Override
    public void nombreDisponibleRecibido() {
        jugadorLocal = crearJugadorLocal(true);
        observador.updateAnfitrionAsignado(jugadorLocal);
    }

    @Override
    public void partidaEnConfiguracionRecibida() {
        jugadorLocal = crearJugadorLocal(false);
        observador.updateJugadorRegistrado(jugadorLocal);
    }

    @Override
    public void nombreNoDisponibleRecibido(String mensaje) {
        observador.updateErrorRegistro(mensaje);
    }

    @Override
    public void partidaConfiguradaRecibida(ConfiguracionPartidaDTO configuracion) {
        observador.updatePartidaConfigurada(new PartidaDTO("ESPERA", jugadorLocal, List.of(jugadorLocal),
                MapeadorDTO.aDTO(configuracion)));
    }

    @Override
    public void errorConfiguracionRecibido(String mensaje) {
        observador.updateErrorConfiguracion(mensaje);
    }

    private JugadorDTO crearJugadorLocal(boolean esAnfitrion) {
        return MapeadorDTO.aJugadorDTO(
                dominio.crearJugadorLocal(idJugador, nombrePendiente, avatarPendiente), esAnfitrion);
    }
}
