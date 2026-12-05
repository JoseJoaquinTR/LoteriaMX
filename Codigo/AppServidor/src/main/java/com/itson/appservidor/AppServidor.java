package com.itson.appservidor;

import com.itson.adaptadorred.servidor.EmisorRedServidor;
import com.itson.adaptadorred.servidor.ReceptorRedServidor;
import com.itson.componentecomunicacion.IDispatcher;
import com.itson.ensamblador.EnsambladorComunicacion;
import com.itson.griton.casosuso.FabricaCasoUsoGriton;
import com.itson.griton.casosuso.ICasoUsoGriton;
import com.itson.servidor.dominio.FabricaPartida;
import java.io.IOException;
import java.util.concurrent.CountDownLatch;

/**
 * Raiz de composicion del servidor: crea los componentes y los conecta. El
 * temporizador del Griton vive en el caso de uso; aqui solo se deja el proceso
 * corriendo.
 */
public class AppServidor {

    private static final int PUERTO = 5000;
    private static final int INTERVALO_SEGUNDOS = 4;

    public static void main(String[] args) throws IOException, InterruptedException {
        ICasoUsoGriton casoUso = FabricaCasoUsoGriton.crear(FabricaPartida.crear(), INTERVALO_SEGUNDOS);

        ReceptorRedServidor receptor = new ReceptorRedServidor();
        receptor.setJuego(casoUso);
        IDispatcher dispatcher = EnsambladorComunicacion.ensamblar(PUERTO, receptor);

        EmisorRedServidor emisorRed = new EmisorRedServidor();
        emisorRed.setDispatcher(dispatcher);
        casoUso.setNotificador(emisorRed);

        System.out.println("Griton escuchando en el puerto " + PUERTO + ". Esperando jugadores...");
        new CountDownLatch(1).await();
    }
}
