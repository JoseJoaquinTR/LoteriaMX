package com.itson.appcliente;

import com.itson.adaptadorred.cliente.EmisorRedCliente;
import com.itson.adaptadorred.cliente.ReceptorRedCliente;
import com.itson.cliente.casosuso.FabricaCasoUsoCliente;
import com.itson.cliente.casosuso.ICasoUsoCliente;
import com.itson.cliente.casosuso.ICasoUsoSolicitarInicio;
import com.itson.cliente.casosuso.dto.JugadorJuegoDTO;
import com.itson.cliente.casosuso.dto.NivelDTO;
import com.itson.cliente.casosuso.dto.TipoJugadaDTO;
import com.itson.cliente.dominio.FabricaDominio;
import com.itson.componentecomunicacion.IDispatcher;
import com.itson.ensamblador.EnsambladorComunicacion;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.Map;
import javax.swing.SwingUtilities;
import mvcjugarpartida.Controlador;
import mvcjugarpartida.FrmPartida;
import mvcjugarpartida.ModeloPartida;
import mvcsalaespera.ControladorSalaEspera;
import mvcsalaespera.FrmSalaEspera;
import mvcsalaespera.ModeloSalaEspera;

/**
 * Raiz de composicion del cliente: crea los componentes y los conecta. No tiene
 * logica del juego.
 */
public class AppCliente {

    private static final NivelDTO NIVEL = NivelDTO.BASICO;
    private static final int PUERTO_SERVIDOR = 5000;
    private static final int PUERTO_LOCAL = 6001;
    // Puntajes de Jugar, hasta que el CU1 los mande
    private static final Map<TipoJugadaDTO, Integer> PUNTAJES = Map.of(
            TipoJugadaDTO.LLENA, 1000,
            TipoJugadaDTO.CHORRO, 100,
            TipoJugadaDTO.CUATRO_ESQUINAS, 300,
            TipoJugadaDTO.CENTRO, 300);

    // args: id del jugador (por defecto 1) e IP del servidor (por defecto 127.0.0.1)
    public static void main(String[] args) throws IOException {
        int idJugador = args.length > 0 ? Integer.parseInt(args[0]) : 1;
        String ipServidor = args.length > 1 ? args[1] : "127.0.0.1";
        ICasoUsoCliente casoUso = FabricaCasoUsoCliente.crear(FabricaDominio.crear());
        JugadorJuegoDTO jugadorLocal = casoUso.crearJugador(idJugador, "Jugador" + idJugador, "/avatars/image " + idJugador + ".png");

        ModeloPartida modelo = new ModeloPartida(casoUso, jugadorLocal, NIVEL);
        casoUso.setObservador(modelo);

        // Solicitar inicio (CU3)
        ICasoUsoSolicitarInicio solicitarInicio = FabricaCasoUsoCliente.crearSolicitarInicio(idJugador);
        ModeloSalaEspera modeloSala = new ModeloSalaEspera(solicitarInicio, jugadorLocal);
        solicitarInicio.setObservador(modeloSala);

        ReceptorRedCliente receptor = new ReceptorRedCliente();
        receptor.setCasoUso(casoUso);
        receptor.setSolicitarInicio(solicitarInicio);
        IDispatcher dispatcher = EnsambladorComunicacion.ensamblar(PUERTO_LOCAL, receptor);

        EmisorRedCliente emisorRed = new EmisorRedCliente();
        emisorRed.setDispatcher(dispatcher);
        emisorRed.setIpServidor(ipServidor);
        emisorRed.setPuerto(PUERTO_SERVIDOR);
        casoUso.setEmisorRed(emisorRed);
        solicitarInicio.setEmisor(emisorRed);

        Controlador controlador = new Controlador(modelo);

        SwingUtilities.invokeLater(() -> {
            FrmSalaEspera sala = new FrmSalaEspera(new ControladorSalaEspera(modeloSala));
            modeloSala.agregarObserver(sala);
            modeloSala.setAjustes(NIVEL, PUNTAJES);
            sala.setVisible(true);

            // La partida se abre con INICIO_JUEGO y cierra la sala
            FrmPartida frm = new FrmPartida(controlador, modelo);
            modelo.agregarObserver(frm);
            frm.addWindowListener(new WindowAdapter() {
                @Override
                public void windowOpened(WindowEvent e) {
                    sala.dispose();
                }
            });
            casoUso.unirseAPartida();
            System.out.println("Jugador " + idJugador + " escuchando en el puerto " + PUERTO_LOCAL + ", servidor en " + ipServidor + ":" + PUERTO_SERVIDOR);
        });
    }
}
