package com.itson.appcliente;

import com.itson.adaptadorred.cliente.EmisorRedCliente;
import com.itson.adaptadorred.cliente.ReceptorRedCliente;
import com.itson.cliente.casosuso.CasoUsoIniciarPartida;
import com.itson.cliente.casosuso.FabricaCasoUsoCliente;
import com.itson.cliente.casosuso.ICasoUsoCliente;
import com.itson.cliente.casosuso.ICasoUsoRegistroCliente;
import com.itson.cliente.casosuso.ICasoUsoSolicitarInicio;
import com.itson.cliente.casosuso.dto.ConfiguracionDTO;
import com.itson.cliente.casosuso.dto.JugadorDTO;
import com.itson.cliente.casosuso.dto.JugadorJuegoDTO;
import com.itson.cliente.casosuso.dto.NivelDTO;
import com.itson.cliente.casosuso.dto.TipoJugadaDTO;
import com.itson.cliente.dominio.FabricaDominio;
import com.itson.cliente.dominio.IDominio;
import com.itson.componentecomunicacion.IDispatcher;
import com.itson.ensamblador.EnsambladorComunicacion;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.SwingUtilities;
import mvcjugarpartida.Controlador;
import mvcjugarpartida.FrmPartida;
import mvcjugarpartida.ModeloPartida;
import mvciniciarpartida.ControladorElegirTablero;
import mvciniciarpartida.EventoElegirTablero;
import mvciniciarpartida.FrmElegirTablero;
import mvciniciarpartida.ModeloElegirTablero;
import mvcregistro.ControladorRegistro;
import mvcregistro.EstadoVistaRegistro;
import mvcregistro.FrmConfigurarPartida;
import mvcregistro.FrmRegistrarJugador;
import mvcregistro.ModeloRegistro;
import mvcsalaespera.ControladorSalaEspera;
import mvcsalaespera.FrmSalaEspera;
import mvcsalaespera.ModeloSalaEspera;
import com.itson.cliente.casosuso.CasoUsoSolicitarIngreso;
import mvcingreso.ModeloIngreso;
import mvcingreso.ControladorIngreso;
import mvcingreso.FrmRegistro;

/**
 * Raiz de composicion del cliente: crea los componentes y los conecta. No tiene
 * logica del juego.
 *
 * Arranca con Registrarse como jugador (CU1). Con --prueba se registra solo
 * como "JugadorN" y abre la sala de espera, para probar CU3 y CU4.
 */
public class AppCliente {

    private static final NivelDTO NIVEL = NivelDTO.BASICO;
    private static final int PUERTO_SERVIDOR = 5000;
    private static final int PUERTO_BASE_LOCAL = 6000;
    // Puntajes del modo de prueba (los de TipoJugada del servidor)
    private static final Map<TipoJugadaDTO, Integer> PUNTAJES = Map.of(
            TipoJugadaDTO.LLENA, 1000,
            TipoJugadaDTO.CHORRO, 100,
            TipoJugadaDTO.CUATRO_ESQUINAS, 300,
            TipoJugadaDTO.CENTRO, 300);

    // Argumentos: [id] [ipServidor] [--prueba]
    public static void main(String[] args) throws IOException {
        List<String> parametros = new ArrayList<>(Arrays.asList(args));
        boolean prueba = parametros.remove("--prueba");

        int idJugador;
        if (!parametros.isEmpty()) {
            idJugador = Integer.parseInt(parametros.get(0));
        } else {
            System.out.println("Ingresa numero de jugador prueba: ");
            idJugador = new Scanner(System.in).nextInt();
        }
        String ipServidor = parametros.size() > 1 ? parametros.get(1) : "127.0.0.1";
        int puertoLocal = PUERTO_BASE_LOCAL + idJugador;

        IDominio dominio = FabricaDominio.crear();
        ICasoUsoCliente casoUso = FabricaCasoUsoCliente.crear(dominio);
        ICasoUsoRegistroCliente registro = FabricaCasoUsoCliente.crearRegistro(dominio, idJugador, puertoLocal);
        ModeloRegistro modeloRegistro = new ModeloRegistro(registro);
        registro.setObservador(modeloRegistro);

        // Solicitar inicio (CU3)
        ICasoUsoSolicitarInicio solicitarInicio = FabricaCasoUsoCliente.crearSolicitarInicio(idJugador);

        CasoUsoIniciarPartida iniciarPartida = new CasoUsoIniciarPartida(dominio, idJugador);
        ModeloElegirTablero modeloElegir = new ModeloElegirTablero(iniciarPartida);
        iniciarPartida.setObservador(modeloElegir);

        ReceptorRedCliente receptor = new ReceptorRedCliente();
        receptor.setCasoUso(casoUso);
        receptor.setSolicitarInicio(solicitarInicio);
        receptor.setIniciarPartida(iniciarPartida);
        receptor.setRegistro(registro);
        IDispatcher dispatcher = EnsambladorComunicacion.ensamblar(puertoLocal, receptor);

        EmisorRedCliente emisorRed = new EmisorRedCliente();
        emisorRed.setDispatcher(dispatcher);
        emisorRed.setIpServidor(ipServidor);
        emisorRed.setPuerto(PUERTO_SERVIDOR);
        casoUso.setEmisorRed(emisorRed);
        registro.setEmisor(emisorRed);
        solicitarInicio.setEmisor(emisorRed);
        iniciarPartida.setEmisorRed(emisorRed);

        // Solicitar unirse a una partida (CU2)
        CasoUsoSolicitarIngreso casoUsoIngreso = FabricaCasoUsoCliente.crearSolicitarIngreso(dominio, emisorRed, idJugador, puertoLocal);

        ModeloIngreso modeloIngreso = new ModeloIngreso(casoUsoIngreso);

        ControladorIngreso controladorIngreso = new ControladorIngreso(modeloIngreso);

        FrmRegistro frmIngreso = new FrmRegistro(controladorIngreso, modeloIngreso, modeloRegistro);

        mvcingreso.FrmSalaEspera frmSalaIngreso = new mvcingreso.FrmSalaEspera(controladorIngreso, modeloIngreso);

        modeloIngreso.registrarObservador(frmIngreso);
        modeloIngreso.registrarObservador(frmSalaIngreso);

        casoUsoIngreso.setObservadorIngreso(modeloIngreso);
        casoUsoIngreso.setObservadorSalaEspera(modeloIngreso);

        modeloRegistro.setControladorIngreso(controladorIngreso);
        receptor.setRecepcionIngreso(casoUsoIngreso);

        // El nivel que se juega; el anfitrion lo cambia al configurar
        AtomicReference<NivelDTO> nivel = new AtomicReference<>(NIVEL);
        modeloElegir.agregarSubscriptor(modelo -> {
            if (modelo.getEvento() == EventoElegirTablero.TABLERO_ASIGNADO) {
                armarPartida(casoUso, modeloElegir.getJugadorLocal(), nivel.get());
            }
        });

        if (prueba) {
            JugadorJuegoDTO jugadorLocal = casoUso.crearJugador(idJugador, "Jugador" + idJugador, "/avatars/image " + idJugador + ".png");
            ModeloSalaEspera modeloSala = new ModeloSalaEspera(solicitarInicio, jugadorLocal);
            solicitarInicio.setObservador(modeloSala);
            SwingUtilities.invokeLater(() -> {
                abrirSala(modeloSala, modeloElegir, NIVEL, PUNTAJES);
                casoUso.unirseAPartida();
            });
        } else {
            SwingUtilities.invokeLater(() -> abrirRegistro(
                    modeloRegistro, casoUso, solicitarInicio,
                    modeloElegir, nivel, frmSalaIngreso));
        }
        System.out.println("Jugador " + idJugador + " escuchando en el puerto " + puertoLocal + ", servidor en " + ipServidor + ":" + PUERTO_SERVIDOR);
    }

    // Registrarse como jugador (CU1)
    private static void abrirRegistro(
            ModeloRegistro modeloRegistro,
            ICasoUsoCliente casoUso,
            ICasoUsoSolicitarInicio solicitarInicio,
            ModeloElegirTablero modeloElegir,
            AtomicReference<NivelDTO> nivel,
            mvcingreso.FrmSalaEspera frmSalaIngreso) {

        ControladorRegistro controlador = new ControladorRegistro(modeloRegistro);

        FrmRegistrarJugador frmRegistrar = new FrmRegistrarJugador(controlador);

        modeloRegistro.agregarObservador(frmRegistrar);
        modeloRegistro.agregarObservador(new FrmConfigurarPartida(controlador));

        AtomicReference<ModeloSalaEspera> modeloSala = new AtomicReference<>();

        modeloRegistro.agregarObservador(modelo -> {

            if (modelo.getEstadoVista()
                    == EstadoVistaRegistro.CONFIGURAR_PARTIDA) {

                JugadorDTO jugador = modelo.getJugadorLocal();

                modeloSala.set(new ModeloSalaEspera(
                        solicitarInicio,
                        casoUso.crearJugador(
                                jugador.id(),
                                jugador.nombre(),
                                jugador.avatar())));

                solicitarInicio.setObservador(modeloSala.get());
                frmSalaIngreso.setModeloSala(modeloSala.get());

            } else if (modelo.getEstadoVista() == EstadoVistaRegistro.SALA_ESPERA) {

                ConfiguracionDTO configuracion = modelo.getPartida().configuracion();

                // Si es un jugador invitado, se crea su sala.
                if (modeloSala.get() == null) {

                    JugadorDTO jugador = modelo.getJugadorLocal();

                    modeloSala.set(new ModeloSalaEspera(solicitarInicio, casoUso.crearJugador(
                            jugador.id(),
                            jugador.nombre(),
                            jugador.avatar())));

                    solicitarInicio.setObservador(modeloSala.get());
                    frmSalaIngreso.setModeloSala(modeloSala.get());
                }

                List<JugadorJuegoDTO> jugadores = modelo.getPartida().jugadores()
                        .stream()
                        .map(j -> new JugadorJuegoDTO(
                        j.id(),
                        j.nombre(),
                        j.avatar(),
                        List.of()))
                        .toList();

                modeloSala.get().setJugadores(jugadores);

                nivel.set(configuracion.dificultad());

                abrirSala(
                        modeloSala.get(),
                        modeloElegir,
                        configuracion.dificultad(),
                        configuracion.puntajes());
            }
        });

        frmRegistrar.mostrar();
    }

    private static void abrirSala(ModeloSalaEspera modeloSala, ModeloElegirTablero modeloElegir,
            NivelDTO nivel, Map<TipoJugadaDTO, Integer> puntajes) {
        FrmSalaEspera sala = new FrmSalaEspera(new ControladorSalaEspera(modeloSala));
        modeloSala.agregarObserver(sala);
        modeloSala.setAjustes(nivel, puntajes);
        sala.setVisible(true);

        ControladorElegirTablero controladorElegir = new ControladorElegirTablero(modeloElegir);
        FrmElegirTablero frmElegir = new FrmElegirTablero(controladorElegir);
        modeloElegir.agregarSubscriptor(frmElegir);
        modeloSala.setAlAceptarse(() -> SwingUtilities.invokeLater(() -> {
            sala.dispose();
            frmElegir.setVisible(true);
            controladorElegir.solicitarTablerosDisponibles();
        }));
    }

    private static void armarPartida(ICasoUsoCliente casoUso, JugadorJuegoDTO jugadorConTablero, NivelDTO nivel) {
        ModeloPartida modelo = new ModeloPartida(casoUso, jugadorConTablero, nivel);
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
