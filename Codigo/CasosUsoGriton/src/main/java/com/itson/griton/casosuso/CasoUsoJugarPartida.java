package com.itson.griton.casosuso;

import com.itson.protocolo.dto.CartaDTO;
import com.itson.protocolo.dto.CasillaDTO;
import com.itson.protocolo.dto.JugadaDTO;
import com.itson.protocolo.dto.Mensaje;
import com.itson.protocolo.dto.RegistroDTO;
import com.itson.protocolo.mensajes.TipoMensaje;
import com.itson.servidor.dominio.Carta;
import com.itson.servidor.dominio.Destinatario;
import com.itson.servidor.dominio.IPartida;
import com.itson.servidor.dominio.TipoJugada;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Caso de uso Jugar partida del Griton. Aqui vive el temporizador: cuando se
 * registra el primer jugador empieza a gritar una carta cada cierto intervalo
 * hasta que el mazo se acaba.
 */
class CasoUsoJugarPartida implements ICasoUsoGriton {

    private static final int ID_GRITON = -1;

    private final IPartida partida;
    private final int intervaloSegundos;
    private INotificadorCartas notificador;
    private ScheduledExecutorService temporizador;

    CasoUsoJugarPartida(IPartida partida, int intervaloSegundos) {
        this.partida = partida;
        this.intervaloSegundos = intervaloSegundos;
    }

    @Override
    public void setNotificador(INotificadorCartas notificador) {
        this.notificador = notificador;
    }

    @Override
    public void jugadorRegistrado(int idJugador, String ip, RegistroDTO registro) {
        partida.registrarJugador(idJugador, registro.nombre(), registro.avatar(), ip, registro.puerto());
        iniciarTemporizador();
    }

    @Override
    public void casillaMarcadaRecibida(int idJugador, CasillaDTO casilla) {
        partida.registrarMarca(idJugador, casilla.fila(), casilla.columna());
        reenviarAJugadores(new Mensaje(TipoMensaje.MARCAR_CASILLA, idJugador, casilla), idJugador);
    }

    @Override
    public void jugadaReclamadaRecibida(int idJugador, JugadaDTO jugada) {
        partida.registrarJugada(idJugador, TipoJugada.valueOf(jugada.tipo()));
        reenviarAJugadores(new Mensaje(TipoMensaje.RECLAMAR_JUGADA, idJugador, jugada), idJugador);
    }

    @Override
    public synchronized void detener() {
        if (temporizador != null) {
            temporizador.shutdownNow();
        }
    }

    private synchronized void iniciarTemporizador() {
        if (temporizador != null) {
            return;
        }
        temporizador = Executors.newSingleThreadScheduledExecutor(tarea -> {
            Thread hilo = new Thread(tarea, "Temporizador-Griton");
            hilo.setDaemon(true);
            return hilo;
        });
        temporizador.scheduleWithFixedDelay(this::gritarCarta, intervaloSegundos, intervaloSegundos, TimeUnit.SECONDS);
    }

    private void gritarCarta() {
        try {
            Carta carta = partida.gritarCarta();
            if (carta == null) {
                reenviarAJugadores(new Mensaje(TipoMensaje.FIN_MAZO, ID_GRITON, null), ID_GRITON);
                detener();
                return;
            }
            CartaDTO dto = new CartaDTO(carta.getNumero(), carta.getNombre(), carta.getImagen());
            reenviarAJugadores(new Mensaje(TipoMensaje.CARTA_CANTADA, ID_GRITON, dto), ID_GRITON);
        } catch (RuntimeException e) {
            // Un error en un tick no debe detener el temporizador
            System.err.println("Error al gritar carta: " + e.getMessage());
        }
    }

    private void reenviarAJugadores(Mensaje m, int idExcluido) {
        for (Destinatario destino : partida.getDestinatarios(idExcluido)) {
            notificador.notificar(m, destino.ip(), destino.puerto());
        }
    }
}
