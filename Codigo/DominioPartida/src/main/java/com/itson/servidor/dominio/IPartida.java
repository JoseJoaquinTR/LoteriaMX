package com.itson.servidor.dominio;

import com.itson.servidor.dominio.entidades.Carta;
import com.itson.servidor.dominio.entidades.Jugador;
import com.itson.servidor.dominio.entidades.Mazo;
import com.itson.servidor.dominio.enums.TipoJugada;
import java.util.List;

public interface IPartida {

    Jugador registrarJugador(int id, String nombre, String avatar, String ip, int puerto);

    void registrarCartaGritada(Carta carta);

    void registrarMarca(int idJugador, int fila, int columna);

    void registrarMarca(int idJugador, TipoJugada tipo);

    Mazo getMazo();

    boolean hayJugadores();

    List<Jugador> getJugadores();
}
