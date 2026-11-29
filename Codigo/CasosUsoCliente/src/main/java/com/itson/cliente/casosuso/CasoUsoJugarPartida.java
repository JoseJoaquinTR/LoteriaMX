package com.itson.cliente.casosuso;

import com.itson.cliente.casosuso.dto.CartaJuegoDTO;
import com.itson.cliente.casosuso.dto.CasillaJuegoDTO;
import com.itson.cliente.casosuso.dto.JugadorJuegoDTO;
import com.itson.cliente.casosuso.dto.ResultadoJugadaDTO;
import com.itson.cliente.casosuso.dto.TipoJugadaDTO;
import com.itson.cliente.dominio.entidades.Carta;
import com.itson.cliente.dominio.entidades.CatalogoCartas;
import com.itson.cliente.dominio.entidades.Casilla;
import com.itson.cliente.dominio.entidades.Jugador;
import com.itson.cliente.dominio.entidades.Puntaje;
import com.itson.cliente.dominio.entidades.Tablero;
import com.itson.cliente.dominio.enums.ResultadoJugada;
import com.itson.cliente.dominio.enums.TipoJugada;
import com.itson.cliente.dominio.reglas.IDominio;
import com.itson.protocolo.dto.CartaDTO;
import com.itson.protocolo.dto.CasillaDTO;
import com.itson.protocolo.dto.JugadaDTO;
import com.itson.protocolo.dto.Mensaje;
import com.itson.protocolo.dto.RegistroDTO;
import com.itson.protocolo.mensajes.TipoMensaje;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CasoUsoJugarPartida implements ICasoUso, IJugarPartida {

    private IDominio dominio;
    private IEmisorRed emisorRed;
    private IObservadorPartida observador;
    private JugadorJuegoDTO jugadorLocal;
    private int puertoLocal;

    public void setDominio(IDominio dominio) {
        this.dominio = dominio;
    }

    public void setEmisorRed(IEmisorRed emisorRed) {
        this.emisorRed = emisorRed;
    }

    public void setObservador(IObservadorPartida observador) {
        this.observador = observador;
    }

    public void setJugadorLocal(JugadorJuegoDTO jugadorLocal) {
        this.jugadorLocal = jugadorLocal;
        Jugador jugador = MapeadorDTO.aJugador(jugadorLocal);
        dominio.setJugadorLocal(jugador);
    }

    public void setPuertoLocal(int puertoLocal) {
        this.puertoLocal = puertoLocal;
    }

    public JugadorJuegoDTO crearJugador(int id, String nombre, String avatar) {
        List<Integer> numeros = new ArrayList<>();
        for (int n = 1; n <= CatalogoCartas.NOMBRES.length; n++) {
            numeros.add(n);
        }
        Collections.shuffle(numeros);
        List<Casilla> casillas = new ArrayList<>();
        for (int fila = 0; fila < 4; fila++) {
            for (int columna = 0; columna < 4; columna++) {
                int numero = numeros.get(fila * 4 + columna);
                casillas.add(new Casilla(fila, columna, new Carta(numero, CatalogoCartas.NOMBRES[numero - 1], null)));
            }
        }
        return MapeadorDTO.aDTO(new Jugador(id, nombre, avatar, new Tablero(casillas), new Puntaje()));
    }

    public void unirseAPartida() {
        RegistroDTO registro = new RegistroDTO(puertoLocal, jugadorLocal.nombre(), jugadorLocal.avatar());
        emisorRed.enviar(new Mensaje(TipoMensaje.REGISTRAR_JUGADOR, jugadorLocal.id(), registro));
    }

    @Override
    public void guardarCartaHistorial(CartaJuegoDTO carta) {
        dominio.guardarCartaHistorial(MapeadorDTO.aCarta(carta));
    }

    @Override
    public boolean marcarCasilla(CasillaJuegoDTO casilla) {
        Casilla marca = MapeadorDTO.aCasilla(casilla);
        if (!dominio.validarMarca(marca)) {
            return false;
        }
        dominio.aplicarMarca(marca);
        emisorRed.enviar(new Mensaje(TipoMensaje.MARCAR_CASILLA, jugadorLocal.id(), new CasillaDTO(casilla.fila(), casilla.columna())));
        return true;
    }

    @Override
    public ResultadoJugadaDTO marcarJugada(TipoJugadaDTO tipo) {
        TipoJugada jugada = TipoJugada.valueOf(tipo.name());
        ResultadoJugada resultado = dominio.validarMarca(jugada);
        if (resultado == ResultadoJugada.VALIDA) {
            dominio.aplicarMarca(jugada);
            emisorRed.enviar(new Mensaje(TipoMensaje.RECLAMAR_JUGADA, jugadorLocal.id(), new JugadaDTO(jugada.name())));
        }
        return MapeadorDTO.aDTO(resultado);
    }

    @Override
    public void cartaRecibida(CartaDTO carta) {
        observador.cartaGritada(new CartaJuegoDTO(carta.numero(), carta.nombre(), carta.imagen()));
    }

    @Override
    public void finDeMazoRecibido() {
        observador.noCarta();
    }

    @Override
    public void casillaMarcadaRecibida(int idJugador, CasillaDTO casilla) {
        if (idJugador != jugadorLocal.id()) {
            observador.casillaMarcada(idJugador, new CasillaJuegoDTO(casilla.fila(), casilla.columna(), null));
        }
    }

    @Override
    public void jugadaReclamadaRecibida(int idJugador, JugadaDTO jugada) {
        if (idJugador != jugadorLocal.id()) {
            observador.jugadaMarcada(idJugador, MapeadorDTO.aDTO(TipoJugada.valueOf(jugada.tipo())));
        }
    }
}
