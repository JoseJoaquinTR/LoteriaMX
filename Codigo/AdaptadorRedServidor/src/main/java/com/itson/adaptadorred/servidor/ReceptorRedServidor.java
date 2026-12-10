package com.itson.adaptadorred.servidor;

import com.itson.componentecomunicacion.IReceptorExterno;
import com.itson.griton.casosuso.ICasoUsoRegistroGriton;
import com.itson.griton.casosuso.IGestionIngreso;
import com.itson.griton.casosuso.IIniciarPartidaGriton;
import com.itson.protocolo.dto.ConfiguracionPartidaDTO;
import com.itson.griton.casosuso.IJuegoGriton;
import com.itson.griton.casosuso.ISolicitarInicioGriton;
import com.itson.protocolo.dto.CasillaDTO;
import com.itson.protocolo.dto.JugadaDTO;
import com.itson.protocolo.dto.Mensaje;
import com.itson.protocolo.dto.RegistroDTO;
import com.itson.protocolo.dto.RespuestaIngresoDTO;
import com.itson.protocolo.dto.SolicitudDTO;
import com.itson.protocolo.dto.TableroDTO;
import com.itson.protocolo.traduccion.TraductorMensajes;

public class ReceptorRedServidor implements IReceptorExterno {

    private final TraductorMensajes traductor = new TraductorMensajes();
    private IJuegoGriton juego;
    private ISolicitarInicioGriton griton;
    private IIniciarPartidaGriton iniciarPartida;
    private EmisorRedServidor emisor;
    private ICasoUsoRegistroGriton registro;
    private IGestionIngreso gestionIngreso;

    public void setJuego(IJuegoGriton juego) {
        this.juego = juego;
    }

    public void setGriton(ISolicitarInicioGriton griton) {
        this.griton = griton;
    }

    public void setIniciarPartida(IIniciarPartidaGriton iniciarPartida) {
        this.iniciarPartida = iniciarPartida;
    }

    public void setEmisor(EmisorRedServidor emisor) {
        this.emisor = emisor;
    }

    public void setRegistro(ICasoUsoRegistroGriton registro) {
        this.registro = registro;
    }

    public void setGestionIngreso(IGestionIngreso gestionIngreso) {
        this.gestionIngreso = gestionIngreso;
    }

    @Override
    public void recibir(byte[] datos, String ipOrigen) {
        Mensaje m = traductor.traducirAMensaje(datos);

        switch (m.getTipo()) {
            case VALIDAR_NOMBRE -> {
                // Solo el anfitrion entra a la lista de avisos
                if (registro.validarNombre(m.getIdJugador(), ipOrigen,
                        (RegistroDTO) m.getContenido())) {
                    emisor.registrarIp(m.getIdJugador(), ipOrigen);
                }
            }
            case CONFIGURAR_PARTIDA -> {
                if (registro.configurarPartida(m.getIdJugador(),
                        (ConfiguracionPartidaDTO) m.getContenido())) {
                    griton.jugadoresActualizados(m.getIdJugador());
                }
            }
            case REGISTRAR_JUGADOR -> {
                if (!registro.hayCupo(m.getIdJugador())) {
                    break;
                }
                emisor.registrarIp(m.getIdJugador(), ipOrigen);
                juego.jugadorRegistrado(m.getIdJugador(),
                        (RegistroDTO) m.getContenido());

                // Compatibilidad con el registro directo
                griton.jugadoresActualizados(m.getIdJugador());
            }
            case MARCAR_CASILLA ->
                juego.casillaMarcadaRecibida(m.getIdJugador(),
                        (CasillaDTO) m.getContenido());

            case RECLAMAR_JUGADA ->
                juego.jugadaReclamadaRecibida(m.getIdJugador(),
                        (JugadaDTO) m.getContenido());

            case SOLICITAR_INICIO ->
                griton.solicitarInicio(m.getIdJugador());

            case RESPONDER_SOLICITUD ->
                griton.responderSolicitud(m.getIdJugador(),
                        ((SolicitudDTO) m.getContenido()).isAcepta());

            case SOLICITAR_TABLEROS_DISPONIBLES ->
                iniciarPartida.tablerosDisponiblesSolicitados(
                        m.getIdJugador());

            case ELEGIR_TABLERO ->
                iniciarPartida.tableroElegido(m.getIdJugador(),
                        (TableroDTO) m.getContenido());

            // Solicitar unirse a una partida (CU2)
            case SOLICITUD_INGRESO -> {
                gestionIngreso.solicitarIngreso(
                        m.getIdJugador(),
                        (RegistroDTO) m.getContenido(),
                        ipOrigen);
            }

            case RESPUESTA_SOLICITUD -> {
                if (gestionIngreso.esAnfitrion(m.getIdJugador())) {
                    RespuestaIngresoDTO respuesta
                            = (RespuestaIngresoDTO) m.getContenido();

                    gestionIngreso.responderSolicitud(
                            respuesta.idJugador(),
                            respuesta.acepta());
                }
            }

            default -> {
            }
        }
    }
}
