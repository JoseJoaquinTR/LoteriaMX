package com.itson.griton.casosuso;

import com.itson.protocolo.dto.ConfiguracionPartidaDTO;
import com.itson.protocolo.dto.Mensaje;
import com.itson.protocolo.dto.PuntajeDTO;
import com.itson.protocolo.dto.RegistroDTO;
import com.itson.protocolo.mensajes.TipoMensaje;
import com.itson.servidor.dominio.IPartida;
import com.itson.servidor.dominio.Jugada;
import com.itson.servidor.dominio.TipoJugada;
import java.util.ArrayList;
import java.util.List;

// Caso de uso Registrarse como jugador (CU1) del Griton. Las reglas las decide la Partida.
class CasoUsoRegistroGriton implements ICasoUsoRegistroGriton {

    private static final int ID_GRITON = -1;

    private final IPartida partida;
    private IEmisorRedServidor emisor;

    CasoUsoRegistroGriton(IPartida partida) {
        this.partida = partida;
    }

    @Override
    public void setEmisor(IEmisorRedServidor emisor) {
        this.emisor = emisor;
    }

    // Se contesta directo a ip y puerto: quien pregunta puede no estar en la partida.
    @Override
    public synchronized boolean validarNombre(int idJugador, String ip, RegistroDTO registro) {
        if (!partida.validarNombreDisponible(registro.nombre())) {
            responder(TipoMensaje.NOMBRE_NO_DISPONIBLE, "Ese nombre no está disponible", ip, registro.puerto());
            return false;
        }
        if (partida.existeAnfitrion()) {
            // Aqui engancha el CU2: todavia no se agrega a la partida
            responder(TipoMensaje.PARTIDA_EN_CONFIGURACION, null, ip, registro.puerto());
            return false;
        }
        if (!partida.registrarAnfitrion(idJugador, registro.nombre(), registro.avatar(), registro.puerto())) {
            responder(TipoMensaje.NOMBRE_NO_DISPONIBLE, "La partida ya comenzó", ip, registro.puerto());
            return false;
        }
        responder(TipoMensaje.NOMBRE_DISPONIBLE, null, ip, registro.puerto());
        return true;
    }

    @Override
    public synchronized boolean configurarPartida(int idJugador, ConfiguracionPartidaDTO configuracion) {
        if (!partida.esAnfitrion(idJugador)) {
            return false;
        }
        List<Jugada> jugadas = new ArrayList<>();
        for (PuntajeDTO puntaje : configuracion.puntajes()) {
            jugadas.add(new Jugada(TipoJugada.valueOf(puntaje.tipo().name()), puntaje.valor()));
        }
        String error = partida.configurarPartida(configuracion.dificultad(), configuracion.maxJugadores(), jugadas);
        if (error != null) {
            emisor.enviarA(new Mensaje(TipoMensaje.ERROR_CONFIGURACION, ID_GRITON, error), idJugador);
            return false;
        }
        emisor.enviarA(new Mensaje(TipoMensaje.PARTIDA_CONFIGURADA, ID_GRITON, configuracion), idJugador);
        return true;
    }

    @Override
    public boolean hayCupo(int idJugador) {
        return partida.hayCupo(idJugador);
    }

    private void responder(TipoMensaje tipo, String contenido, String ip, int puerto) {
        emisor.notificar(new Mensaje(tipo, ID_GRITON, contenido), ip, puerto);
    }
}
