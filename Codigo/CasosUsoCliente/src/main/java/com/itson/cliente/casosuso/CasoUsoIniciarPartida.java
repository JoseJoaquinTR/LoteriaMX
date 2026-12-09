package com.itson.cliente.casosuso;

import com.itson.cliente.casosuso.dto.JugadorJuegoDTO;
import com.itson.cliente.casosuso.dto.TableroJuegoDTO;
import com.itson.cliente.dominio.IDominio;
import com.itson.protocolo.dto.ListaTablerosDTO;
import com.itson.protocolo.dto.Mensaje;
import com.itson.protocolo.dto.TableroDTO;
import com.itson.protocolo.mensajes.TipoMensaje;
import java.util.ArrayList;
import java.util.List;

public class CasoUsoIniciarPartida implements ICasoUsoIniciarPartida, IIniciarPartida {

    private final IDominio dominio;
    private final int jugadorLocal;
    private IEmisorRed emisorRed;
    private IObservadorIniciarPartida observador;

    public CasoUsoIniciarPartida(IDominio dominio, int jugadorLocal) {
        this.dominio = dominio;
        this.jugadorLocal = jugadorLocal;
    }

    public void setEmisorRed(IEmisorRed emisorRed) {
        this.emisorRed = emisorRed;
    }

    public void setObservador(IObservadorIniciarPartida observador) {
        this.observador = observador;
    }

    @Override
    public void solicitarTablerosDisponibles() {
        emisorRed.enviar(new Mensaje(TipoMensaje.SOLICITAR_TABLEROS_DISPONIBLES, jugadorLocal, null));
    }

    @Override
    public void elegirTablero(TableroJuegoDTO tablero) {
        if (!dominio.validarTableroSeleccionado(tablero.numerosCartas())) {
            observador.tableroInvalido(tablero);
            return;
        }
        emisorRed.enviar(new Mensaje(TipoMensaje.ELEGIR_TABLERO, jugadorLocal, aProtocolo(tablero)));
    }

    @Override
    public void tablerosDisponiblesRecibidos(ListaTablerosDTO tableros) {
        List<TableroJuegoDTO> lista = new ArrayList<>();
        for (TableroDTO tablero : tableros.tableros()) {
            lista.add(aVista(tablero));
        }
        observador.tablerosDisponibles(lista);
    }

    @Override
    public void tableroAsignadoRecibido(TableroDTO tablero) {
        JugadorJuegoDTO local = MapeadorDTO.aDTO(dominio.asignarTablero(tablero.numerosCartas()));
        observador.tableroAsignado(aVista(tablero), local);
    }

    @Override
    public void tableroOcupadoRecibido(TableroDTO tablero) {
        observador.tableroOcupado(aVista(tablero));
    }

    @Override
    public void esperarJugadoresRecibido() {
        observador.esperarJugadores();
    }

    @Override
    public void partidaIniciadaRecibida() {
        observador.partidaIniciada();
    }

    private static TableroJuegoDTO aVista(TableroDTO tablero) {
        return new TableroJuegoDTO(tablero.idTablero(), tablero.numerosCartas());
    }

    private static TableroDTO aProtocolo(TableroJuegoDTO tablero) {
        return new TableroDTO(tablero.idTablero(), tablero.numerosCartas());
    }
}
