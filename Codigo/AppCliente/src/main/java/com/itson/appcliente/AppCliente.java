package com.itson.appcliente;

import com.itson.adaptadorred.cliente.EmisorRedCliente;
import com.itson.adaptadorred.cliente.ReceptorRedCliente;
import com.itson.cliente.casosuso.CasoUsoIniciarPartida;
import com.itson.cliente.casosuso.FabricaCasoUsoCliente;
import com.itson.cliente.casosuso.ICasoUsoCliente;
import com.itson.cliente.casosuso.ICasoUsoSolicitarInicio;
import com.itson.cliente.casosuso.dto.JugadorJuegoDTO;
import com.itson.cliente.casosuso.dto.NivelDTO;
import com.itson.cliente.casosuso.dto.TipoJugadaDTO;
import com.itson.cliente.dominio.FabricaDominio;
import com.itson.cliente.dominio.IDominio;
import com.itson.componentecomunicacion.IDispatcher;
import com.itson.ensamblador.EnsambladorComunicacion;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import javax.swing.SwingUtilities;
import mvcjugarpartida.Controlador;
import mvcjugarpartida.FrmPartida;
import mvcjugarpartida.ModeloPartida;
import mvciniciarpartida.ControladorElegirTablero;
import mvciniciarpartida.EventoElegirTablero;
import mvciniciarpartida.FrmElegirTablero;
import mvciniciarpartida.ModeloElegirTablero;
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
    private static final int PUERTO_BASE_LOCAL = 6000;
    // Puntajes de Jugar, hasta que el CU1 los mande
    private static final Map<TipoJugadaDTO, Integer> PUNTAJES = Map.of(
            TipoJugadaDTO.LLENA, 1000,
            TipoJugadaDTO.CHORRO, 100,
            TipoJugadaDTO.CUATRO_ESQUINAS, 300,
            TipoJugadaDTO.CENTRO, 300);

    // id del jugador (por defecto 1) e IP del servidor (por defecto 127.0.0.1)
    public static void main(String[] args) throws IOException {
        int id = 1;

        System.out.println("Ingresa numero de jugador prueba: ");

        id = new Scanner(System.in).nextInt();

        int idJugador = id;
        if (args.length > 0) {
            idJugador = Integer.parseInt(args[0]);
        }
        String ipServidor = "127.0.0.1";
        if (args.length > 1) {
            ipServidor = args[1];
        }
        int puertoLocal = PUERTO_BASE_LOCAL + idJugador;

        IDominio dominio = FabricaDominio.crear();
        ICasoUsoCliente casoUso = FabricaCasoUsoCliente.crear(dominio);
        JugadorJuegoDTO jugadorLocal = casoUso.crearJugador(idJugador, "Jugador" + idJugador, "/avatars/image " + idJugador + ".png");

        // Solicitar inicio (CU3)
        ICasoUsoSolicitarInicio solicitarInicio = FabricaCasoUsoCliente.crearSolicitarInicio(idJugador);
        ModeloSalaEspera modeloSala = new ModeloSalaEspera(solicitarInicio, jugadorLocal);
        solicitarInicio.setObservador(modeloSala);

        CasoUsoIniciarPartida iniciarPartida = new CasoUsoIniciarPartida(dominio, idJugador);
        ModeloElegirTablero modeloElegir = new ModeloElegirTablero(iniciarPartida);
        iniciarPartida.setObservador(modeloElegir);

        ReceptorRedCliente receptor = new ReceptorRedCliente();
        receptor.setCasoUso(casoUso);
        receptor.setSolicitarInicio(solicitarInicio);
        receptor.setIniciarPartida(iniciarPartida);
        IDispatcher dispatcher = EnsambladorComunicacion.ensamblar(puertoLocal, receptor);

        EmisorRedCliente emisorRed = new EmisorRedCliente();
        emisorRed.setDispatcher(dispatcher);
        emisorRed.setIpServidor(ipServidor);
        emisorRed.setPuerto(PUERTO_SERVIDOR);
        casoUso.setEmisorRed(emisorRed);
        solicitarInicio.setEmisor(emisorRed);
        iniciarPartida.setEmisorRed(emisorRed);

        SwingUtilities.invokeLater(() -> {
            FrmSalaEspera sala = new FrmSalaEspera(new ControladorSalaEspera(modeloSala));
            modeloSala.agregarObserver(sala);
            modeloSala.setJugadores(List.of(
                    new JugadorJuegoDTO(1, "Jugador1", "/avatars/image 1.png", List.of()),
                    new JugadorJuegoDTO(2, "Jugador2", "/avatars/image 2.png", List.of())));
            modeloSala.setAjustes(NIVEL, PUNTAJES);
            sala.setVisible(true);

            ControladorElegirTablero controladorElegir = new ControladorElegirTablero(modeloElegir);
            FrmElegirTablero frmElegir = new FrmElegirTablero(controladorElegir);
            modeloElegir.agregarSubscriptor(frmElegir);
            modeloSala.setAlAceptarse(() -> SwingUtilities.invokeLater(() -> {
                sala.dispose();
                frmElegir.setVisible(true);
                controladorElegir.solicitarTablerosDisponibles();
            }));

            casoUso.unirseAPartida();

        });
        System.out.println("Jugador " + idJugador + " escuchando en el puerto " + puertoLocal + ", servidor en " + ipServidor + ":" + PUERTO_SERVIDOR);
        modeloElegir.agregarSubscriptor(modelo -> {
            if (modelo.getEvento() == EventoElegirTablero.TABLERO_ASIGNADO) {
                armarPartida(casoUso, modeloElegir.getJugadorLocal());
            }
        });
    }

    private static void armarPartida(ICasoUsoCliente casoUso, JugadorJuegoDTO jugadorConTablero) {
        ModeloPartida modelo = new ModeloPartida(casoUso, jugadorConTablero, NIVEL);
        casoUso.setObservador(modelo);
        Controlador controlador = new Controlador(modelo);
        try {
            SwingUtilities.invokeAndWait(() -> {
                FrmPartida frm = new FrmPartida(controlador, modelo);
                modelo.agregarObserver(frm);
            });
        } catch (InterruptedException | InvocationTargetException e) {
            throw new IllegalStateException(e);
        }
    }
}
