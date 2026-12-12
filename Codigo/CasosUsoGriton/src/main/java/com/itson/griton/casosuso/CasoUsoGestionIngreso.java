/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.itson.griton.casosuso;

import com.itson.protocolo.dto.*;
import com.itson.protocolo.mensajes.TipoMensaje;
import com.itson.servidor.dominio.IPartida;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author Isaac
 */
public class CasoUsoGestionIngreso implements IGestionIngreso {

    private static final int ID_GRITON = -1;

    private final IPartida partida;
    private final IEmisorRedServidor notificador;
    private final Map<Integer, ContextoPendiente> contextosPendientes = new HashMap<>();

    private record ContextoPendiente(RegistroDTO datosJugador, String ipOrigen) {

    }

    public CasoUsoGestionIngreso(IPartida partida, IEmisorRedServidor notificador) {
        this.partida = partida;
        this.notificador = notificador;
    }

    @Override
    public synchronized void solicitarIngreso(int idJugador, RegistroDTO datosJugador, String ipOrigen) {

        if (!partida.validarNombreDisponible(datosJugador.nombre()) || !partida.registrarSolicitudIngreso(idJugador)) {

            notificador.notificar(prepararAvisoPartidaNoDisponible(), ipOrigen, datosJugador.puerto());
            return;
        }

        guardarContextoPendiente(idJugador, datosJugador, ipOrigen);

        notificador.notificar(prepararConfirmacionSolicitud(), ipOrigen, datosJugador.puerto());

        notificador.enviarA(prepararAvisoAnfitrion(idJugador, datosJugador), partida.getIdAnfitrion());
    }

    @Override
    public synchronized void responderSolicitud(int idJugador, boolean acepta) {

        ContextoPendiente contexto = contextosPendientes.get(idJugador);

        if (contexto == null) {
            return;
        }

        RegistroDTO datosJugador = contexto.datosJugador();

        if (!acepta) {
            partida.rechazarSolicitudIngreso(idJugador);

            notificador.notificar(prepararAvisoRechazo(idJugador),
                    contexto.ipOrigen(), datosJugador.puerto());

            limpiarContextoPendiente(idJugador);
            return;
        }

        boolean ingresoPermitido;

        synchronized (partida) {
            ingresoPermitido = partida.aceptarSolicitudIngreso(idJugador) && partida.validarNombreDisponible(datosJugador.nombre());

            if (ingresoPermitido) {
                partida.agregarJugador(idJugador, datosJugador.nombre(), datosJugador.avatar(), datosJugador.puerto());
            }
        }

        if (!ingresoPermitido) {

            notificador.notificar(prepararAvisoIngresoNoPermitido(), contexto.ipOrigen(), datosJugador.puerto());

            limpiarContextoPendiente(idJugador);
            return;
        }

        notificador.registrarIp(idJugador, contexto.ipOrigen());

        JugadoresSalaDTO listaJugadores = new JugadoresSalaDTO(MapeadorDTO.aDTO(partida.obtenerJugadores()).jugadores());

        notificador.notificar(prepararAvisoIngresoAceptado(listaJugadores), contexto.ipOrigen(), datosJugador.puerto());

        notificador.enviarATodos(prepararActualizacionJugadores(listaJugadores));

        limpiarContextoPendiente(idJugador);

        iniciarSiEstaCompleta();
    }

    @Override
    public synchronized boolean regresarJugador(int idJugador, RegistroDTO datosJugador, String ipOrigen) {
        if (!partida.regresarJugador(idJugador, datosJugador.nombre(), datosJugador.avatar())) {
            notificador.notificar(prepararAvisoPartidaNoDisponible(), ipOrigen, datosJugador.puerto());
            return false;
        }
        notificador.registrarIp(idJugador, ipOrigen);
        JugadoresSalaDTO listaJugadores = new JugadoresSalaDTO(MapeadorDTO.aDTO(partida.obtenerJugadores()).jugadores());
        notificador.enviarA(prepararAvisoIngresoAceptado(listaJugadores), idJugador);
        notificador.enviarATodosExcepto(prepararActualizacionJugadores(listaJugadores), idJugador);
        iniciarSiEstaCompleta();
        return true;
    }

    @Override
    public synchronized void jugadorSalio(int idJugador) {
        int anfitrionAntes = partida.getIdAnfitrion();
        boolean estaba = partida.quitarJugador(idJugador);
        notificador.quitarIp(idJugador);
        contextosPendientes.remove(idJugador);
        if (!estaba) {
            return;
        }
        JugadoresSalaDTO listaJugadores = new JugadoresSalaDTO(MapeadorDTO.aDTO(partida.obtenerJugadores()).jugadores());
        notificador.enviarATodos(prepararActualizacionJugadores(listaJugadores));
        // El nuevo anfitrion recibe las solicitudes que nadie contesto
        if (partida.getIdAnfitrion() != anfitrionAntes) {
            contextosPendientes.forEach((id, contexto)
                    -> notificador.enviarA(prepararAvisoAnfitrion(id, contexto.datosJugador()), partida.getIdAnfitrion()));
        }
    }

    // Inicio automatico con los cuatro jugadores.
    private void iniciarSiEstaCompleta() {
        if (partida.iniciarSiEstaCompleta()) {
            notificador.enviarATodos(new Mensaje(TipoMensaje.SOLICITUD_ACEPTADA, ID_GRITON, null));
        }
    }

    private Mensaje prepararAvisoPartidaNoDisponible() {
        return new Mensaje(TipoMensaje.PARTIDA_NO_DISPONIBLE, ID_GRITON, null);
    }

    private void guardarContextoPendiente(int idJugador, RegistroDTO datosJugador, String ipOrigen) {

        contextosPendientes.put(idJugador, new ContextoPendiente(datosJugador, ipOrigen));
    }

    private Mensaje prepararConfirmacionSolicitud() {
        return new Mensaje(TipoMensaje.SOLICITUD_ENVIADA, ID_GRITON, null);
    }

    private Mensaje prepararAvisoAnfitrion(int idJugador, RegistroDTO datosJugador) {

        return new Mensaje(TipoMensaje.AVISO_SOLICITUD_INGRESO, idJugador, datosJugador);
    }

    private Mensaje prepararAvisoRechazo(int idJugador) {
        return new Mensaje(TipoMensaje.SOLICITUD_RECHAZADA, ID_GRITON, new RespuestaIngresoDTO(idJugador, false));
    }

    private void limpiarContextoPendiente(int idJugador) {
        contextosPendientes.remove(idJugador);
    }

    private Mensaje prepararAvisoIngresoNoPermitido() {
        return new Mensaje(TipoMensaje.INGRESO_NO_PERMITIDO, ID_GRITON, null);
    }

    private Mensaje prepararAvisoIngresoAceptado(JugadoresSalaDTO listaJugadores) {

        PuntajeDTO[] puntajes = partida.obtenerPuntajes().stream().map(j -> new PuntajeDTO(TipoPuntaje.valueOf(j.tipo().name()), j.puntaje())).toArray(PuntajeDTO[]::new);

        ConfiguracionPartidaDTO configuracion = new ConfiguracionPartidaDTO(partida.getDificultad(), partida.getMaxJugadores(), puntajes);

        IngresoAceptadoDTO datosPartida = new IngresoAceptadoDTO(configuracion, listaJugadores);

        return new Mensaje(TipoMensaje.INGRESO_ACEPTADO, ID_GRITON, datosPartida);
    }

    private Mensaje prepararActualizacionJugadores(JugadoresSalaDTO listaJugadores) {

        return new Mensaje(TipoMensaje.JUGADORES_ACTUALIZADOS, ID_GRITON, listaJugadores);
    }

    @Override
    public boolean esAnfitrion(int idJugador) {
        return partida.esAnfitrion(idJugador);
    }

}
