package com.itson.adaptadorred.cliente;

import com.itson.cliente.casosuso.IIniciarPartida;
import com.itson.cliente.casosuso.IJugarPartida;
import com.itson.cliente.casosuso.IRegistrarJugador;
import com.itson.protocolo.dto.ConfiguracionPartidaDTO;
import com.itson.cliente.casosuso.ISolicitarInicio;
import com.itson.componentecomunicacion.IReceptorExterno;
import com.itson.protocolo.dto.CartaDTO;
import com.itson.protocolo.dto.CasillaDTO;
import com.itson.protocolo.dto.FinPartidaDTO;
import com.itson.protocolo.dto.InicioJuegoDTO;
import com.itson.protocolo.dto.JugadaDTO;
import com.itson.protocolo.dto.JugadoresSalaDTO;
import com.itson.protocolo.dto.ListaTablerosDTO;
import com.itson.protocolo.dto.Mensaje;
import com.itson.protocolo.dto.SolicitudDTO;
import com.itson.protocolo.dto.TableroDTO;
import com.itson.protocolo.traduccion.TraductorMensajes;

public class ReceptorRedCliente implements IReceptorExterno {

    private final TraductorMensajes traductor = new TraductorMensajes();
    private IJugarPartida casoUso;
    private ISolicitarInicio solicitarInicio;
    private IIniciarPartida iniciarPartida;
    private IRegistrarJugador registro;

    public void setCasoUso(IJugarPartida casoUso) {
        this.casoUso = casoUso;
    }

    public void setSolicitarInicio(ISolicitarInicio solicitarInicio) {
        this.solicitarInicio = solicitarInicio;
    }

    public void setIniciarPartida(IIniciarPartida iniciarPartida) {
        this.iniciarPartida = iniciarPartida;
    }

    public void setRegistro(IRegistrarJugador registro) {
        this.registro = registro;
    }

    @Override
    public void recibir(byte[] datos, String ipOrigen) {
        Mensaje m = traductor.traducirAMensaje(datos);
        switch (m.getTipo()) {
            case NOMBRE_DISPONIBLE ->
                registro.nombreDisponibleRecibido();
            case PARTIDA_EN_CONFIGURACION ->
                registro.partidaEnConfiguracionRecibida();
            case NOMBRE_NO_DISPONIBLE ->
                registro.nombreNoDisponibleRecibido((String) m.getContenido());
            case PARTIDA_CONFIGURADA ->
                registro.partidaConfiguradaRecibida((ConfiguracionPartidaDTO) m.getContenido());
            case ERROR_CONFIGURACION ->
                registro.errorConfiguracionRecibido((String) m.getContenido());
            case INICIO_JUEGO ->
                casoUso.juegoIniciado((InicioJuegoDTO) m.getContenido());
            case CARTA_CANTADA ->
                casoUso.cartaRecibida((CartaDTO) m.getContenido());
            case MARCAR_CASILLA ->
                casoUso.casillaMarcadaRecibida(m.getIdJugador(), (CasillaDTO) m.getContenido());
            case RECLAMAR_JUGADA ->
                casoUso.jugadaReclamadaRecibida(m.getIdJugador(), (JugadaDTO) m.getContenido());
            case JUGADA_RECHAZADA ->
                casoUso.jugadaRechazadaRecibida((JugadaDTO) m.getContenido());
            case FIN_PARTIDA ->
                casoUso.partidaTerminada((FinPartidaDTO) m.getContenido());
            case SOLICITUD_INICIO ->
                solicitarInicio.solicitudRecibida(m.getIdJugador(), ((SolicitudDTO) m.getContenido()).getTotal());
            case ACEPTACION -> {
                SolicitudDTO avance = (SolicitudDTO) m.getContenido();
                solicitarInicio.aceptacionRecibida(m.getIdJugador(), avance.getAceptados(), avance.getTotal());
            }
            case RECHAZO ->
                solicitarInicio.rechazoRecibido(m.getIdJugador());
            case SOLICITUD_ACEPTADA ->
                solicitarInicio.solicitudAceptada();
            case SOLICITUD_RECHAZADA ->
                solicitarInicio.solicitudRechazada();
            case JUGADORES_SALA ->
                solicitarInicio.jugadoresSalaRecibidos((JugadoresSalaDTO) m.getContenido());
            case TABLEROS_DISPONIBLES ->
                iniciarPartida.tablerosDisponiblesRecibidos((ListaTablerosDTO) m.getContenido());
            case TABLERO_ASIGNADO ->
                iniciarPartida.tableroAsignadoRecibido((TableroDTO) m.getContenido());
            case TABLERO_OCUPADO ->
                iniciarPartida.tableroOcupadoRecibido((TableroDTO) m.getContenido());
            case ESPERAR_JUGADORES ->
                iniciarPartida.esperarJugadoresRecibido();
            case INICIAR_PARTIDA ->
                iniciarPartida.partidaIniciadaRecibida();
            default -> {
            }
        }
    }
}
