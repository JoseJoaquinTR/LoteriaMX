package com.itson.appservidor;

import com.itson.adaptadorred.servidor.EmisorRedServidor;
import com.itson.adaptadorred.servidor.ReceptorRedServidor;
import com.itson.componentecomunicacion.IDispatcher;
import com.itson.ensamblador.EnsambladorComunicacion;

import com.itson.griton.casosuso.CasoUsoIniciarPartida;
import com.itson.griton.casosuso.FabricaCasoUsoGriton;
import com.itson.griton.casosuso.ICasoUsoGriton;
import com.itson.griton.casosuso.ICasoUsoRegistroGriton;
import com.itson.griton.casosuso.ICasoUsoSolicitarInicioGriton;
import com.itson.griton.casosuso.IGestionIngreso;
import com.itson.servidor.dominio.FabricaPartida;
import com.itson.servidor.dominio.IPartida;

import java.io.IOException;

/**
 * Raiz de composicion del servidor: crea los componentes, los conecta y lleva
 * el ritmo del Griton (una carta cada INTERVALO_MS). No tiene logica del juego.
 * Al terminar una partida sigue escuchando para la siguiente.
 */
public class AppServidor {

    private static final int PUERTO = 5000;
    private static final int PUERTO_BASE_CLIENTES = 6000;
    private static final int INTERVALO_MS = 4000;

    public static void main(String[] args) throws IOException, InterruptedException {
        IPartida partida = FabricaPartida.crear();
        ICasoUsoGriton casoUso = FabricaCasoUsoGriton.crear(partida);
        ICasoUsoSolicitarInicioGriton solicitarInicio = FabricaCasoUsoGriton.crearSolicitarInicio(partida);
        CasoUsoIniciarPartida iniciarPartida = new CasoUsoIniciarPartida(partida);

        ReceptorRedServidor receptor = new ReceptorRedServidor();
        receptor.setJuego(casoUso);
        receptor.setGriton(solicitarInicio);
        receptor.setIniciarPartida(iniciarPartida);
        ICasoUsoRegistroGriton registro = FabricaCasoUsoGriton.crearRegistro(partida);
        receptor.setRegistro(registro);
        IDispatcher dispatcher = EnsambladorComunicacion.ensamblar(PUERTO, receptor);

        EmisorRedServidor emisorRed = new EmisorRedServidor();
        emisorRed.setDispatcher(dispatcher);
        emisorRed.setPuertoBase(PUERTO_BASE_CLIENTES);
        receptor.setEmisor(emisorRed);
        casoUso.setEmisor(emisorRed);
        solicitarInicio.setEmisor(emisorRed);
        iniciarPartida.setEmisor(emisorRed);
        registro.setEmisor(emisorRed);
        // Solicitar unirse a una partida (CU2)
        IGestionIngreso gestionIngreso = FabricaCasoUsoGriton.crearGestionIngreso(partida, emisorRed);

        receptor.setGestionIngreso(gestionIngreso);
        solicitarInicio.setObservador(() -> System.out.println("Todos aceptaron, esperando que elijan tablero..."));

        System.out.println("Griton escuchando en el puerto " + PUERTO);
        while (true) {
            System.out.println("Esperando que se acepte una solicitud de inicio y que todos elijan tablero...");
            while (!partida.todosTienenTablero()) {
                Thread.sleep(500);
            }

            casoUso.iniciarJuego();
            while (true) {
                System.out.println((INTERVALO_MS / 1000) + " segundos para la siguiente carta");
                Thread.sleep(INTERVALO_MS);
                if (!casoUso.gritarCarta()) {
                    break;
                }
            }
            System.out.println("La partida termino. Se envio el resultado; los jugadores pueden volver a jugar.");
        }
    }
}
