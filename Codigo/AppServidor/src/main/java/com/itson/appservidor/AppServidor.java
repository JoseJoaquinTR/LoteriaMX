package com.itson.appservidor;

import com.itson.adaptadorred.servidor.EmisorRedServidor;
import com.itson.adaptadorred.servidor.ReceptorRedServidor;
import com.itson.componentecomunicacion.IDispatcher;
import com.itson.ensamblador.EnsambladorComunicacion;
import com.itson.griton.casosuso.FabricaCasoUsoGriton;
import com.itson.griton.casosuso.ICasoUsoGriton;
import com.itson.servidor.dominio.FabricaPartida;
import java.io.IOException;

public class AppServidor {

    private static final int PUERTO = 5000;
    private static final int PUERTO_CLIENTES = 6001;
    private static final int INTERVALO_MS = 4000;

    public static void main(String[] args) throws IOException, InterruptedException {
        ICasoUsoGriton casoUso = FabricaCasoUsoGriton.crear(FabricaPartida.crear());

        ReceptorRedServidor receptor = new ReceptorRedServidor();
        receptor.setJuego(casoUso);
        IDispatcher dispatcher = EnsambladorComunicacion.ensamblar(PUERTO, receptor);

        EmisorRedServidor emisorRed = new EmisorRedServidor();
        emisorRed.setDispatcher(dispatcher);
        emisorRed.setPuerto(PUERTO_CLIENTES);
        receptor.setEmisor(emisorRed);
        casoUso.setEmisor(emisorRed);

        System.out.println("Griton escuchando en el puerto " + PUERTO);
        System.out.println("Esperando jugadores...");
        while (!casoUso.hayJugadores()) {
            Thread.sleep(500);
        }

        boolean quedanCartas = true;
        while (quedanCartas) {
            System.out.println((INTERVALO_MS / 1000) + " segundos para la siguiente carta");
            Thread.sleep(INTERVALO_MS);
            quedanCartas = casoUso.gritarCarta();
        }

        System.out.println("Ya no quedan cartas. Se aviso fin de mazo.");
    }
}
