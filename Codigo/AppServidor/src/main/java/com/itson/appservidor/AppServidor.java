package com.itson.appservidor;

import com.itson.adaptadorred.servidor.comun.EmisorRedServidor;
import com.itson.adaptadorred.servidor.jugarpartida.ReceptorRedServidor;
import com.itson.ensamblador.EnsambladorComunicacion;
import com.itson.griton.casosuso.CasoUsoJugarPartida;
import com.itson.servidor.dominio.entidades.Partida;
import java.io.IOException;

public class AppServidor {

    private static final int PUERTO = 5000;
    private static final int INTERVALO_MS = 4000;

    public static void main(String[] args) throws IOException, InterruptedException {
        CasoUsoJugarPartida casoUso = new CasoUsoJugarPartida();
        casoUso.setPartida(new Partida());

        ReceptorRedServidor receptor = new ReceptorRedServidor();
        receptor.setJuego(casoUso);
        var dispatcher = EnsambladorComunicacion.ensamblar(PUERTO, receptor);

        EmisorRedServidor emisorRed = new EmisorRedServidor();
        emisorRed.setDispatcher(dispatcher);
        casoUso.setNotificador(emisorRed);

        System.out.println("Griton escuchando en el puerto " + PUERTO);
        System.out.println("Esperando jugadores...");
        while (!casoUso.hayJugadores()) {
            Thread.sleep(500);
        }

        while (casoUso.hayCartas()) {
            System.out.println((INTERVALO_MS / 1000) + " segundos para la siguiente carta");
            Thread.sleep(INTERVALO_MS);
            casoUso.gritarCarta();
        }

        System.out.println("Ya no quedan cartas. Avisando fin de mazo...");
        casoUso.gritarCarta();
    }
}
