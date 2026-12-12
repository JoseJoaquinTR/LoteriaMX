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
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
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
 * Arranca con Registrarse como jugador (CU1). El numero de jugador se elige
 * solo: es un puerto libre (6000 + numero) de esta computadora.
 */
public class AppCliente {

    private static final NivelDTO NIVEL = NivelDTO.BASICO;
    private static final int PUERTO_SERVIDOR = 5000;
    private static final int PUERTO_BASE_LOCAL = 6000;
    private static final int MAX_ID_JUGADOR = 999;
    private static final int INTENTOS_PUERTO = 50;

    // La ventana de elegir tablero de la partida actual
    private static FrmElegirTablero frmElegirActual;

    // Argumentos: [ipServidor] [numeroJugador]
    public static void main(String[] args) throws IOException {
        String ipServidor = "127.0.0.1";
        Integer idElegido = null;
        for (String arg : args) {
            if (arg.matches("\\d+")) {
                idElegido = Integer.valueOf(arg);
            } else {
                ipServidor = arg;
            }
        }

        ReceptorRedCliente receptor = new ReceptorRedCliente();
        int[] idYPuerto = new int[2];
        IDispatcher dispatcher = abrirPuerto(receptor, idElegido, idYPuerto);
        int idJugador = idYPuerto[0];
        int puertoLocal = idYPuerto[1];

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

        receptor.setCasoUso(casoUso);
        receptor.setSolicitarInicio(solicitarInicio);
        receptor.setIniciarPartida(iniciarPartida);
        receptor.setRegistro(registro);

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

        // Al cerrar la aplicacion (Salir o la X) se avisa al servidor
        Runtime.getRuntime().addShutdownHook(new Thread(controladorIngreso::salirDePartida));

        // El nivel que se juega; el anfitrion lo cambia al configurar
        AtomicReference<NivelDTO> nivel = new AtomicReference<>(NIVEL);
        AtomicReference<ModeloSalaEspera> modeloSala = new AtomicReference<>();
        modeloElegir.agregarSubscriptor(modelo -> {
            if (modelo.getEvento() == EventoElegirTablero.TABLERO_ASIGNADO) {
                armarPartida(casoUso, modeloElegir.getJugadorLocal(), nivel.get(), () -> {
                    // Volver a jugar: la sala y la eleccion empiezan de nuevo
                    modeloSala.get().reiniciar();
                    modeloElegir.reiniciar();
                    controladorIngreso.regresarAPartida(modeloRegistro.getJugadorLocal());
                });
            }
        });

        SwingUtilities.invokeLater(() -> abrirRegistro(
                modeloRegistro, casoUso, solicitarInicio,
                modeloElegir, nivel, modeloSala, frmSalaIngreso));
        System.out.println("Jugador " + idJugador + " escuchando en el puerto " + puertoLocal + ", servidor en " + ipServidor + ":" + PUERTO_SERVIDOR);
    }

    // Abre un puerto libre; el numero de jugador es el puerto menos 6000.
    private static IDispatcher abrirPuerto(ReceptorRedCliente receptor, Integer idElegido, int[] idYPuerto) throws IOException {
        if (idElegido != null) {
            idYPuerto[0] = idElegido;
            idYPuerto[1] = PUERTO_BASE_LOCAL + idElegido;
            return EnsambladorComunicacion.ensamblar(idYPuerto[1], receptor);
        }
        // Al azar para que dos computadoras no elijan el mismo numero
        for (int intento = 0; intento < INTENTOS_PUERTO; intento++) {
            int id = ThreadLocalRandom.current().nextInt(1, MAX_ID_JUGADOR + 1);
            try {
                IDispatcher dispatcher = EnsambladorComunicacion.ensamblar(PUERTO_BASE_LOCAL + id, receptor);
                idYPuerto[0] = id;
                idYPuerto[1] = PUERTO_BASE_LOCAL + id;
                return dispatcher;
            } catch (IOException ocupado) {
                // Ese puerto ya lo usa otro jugador: se prueba otro
            }
        }
        throw new IOException("No hay un puerto libre para el jugador");
    }

    // Registrarse como jugador (CU1)
    private static void abrirRegistro(
            ModeloRegistro modeloRegistro,
            ICasoUsoCliente casoUso,
            ICasoUsoSolicitarInicio solicitarInicio,
            ModeloElegirTablero modeloElegir,
            AtomicReference<NivelDTO> nivel,
            AtomicReference<ModeloSalaEspera> modeloSala,
            mvcingreso.FrmSalaEspera frmSalaIngreso) {

        ControladorRegistro controlador = new ControladorRegistro(modeloRegistro);

        FrmRegistrarJugador frmRegistrar = new FrmRegistrarJugador(controlador);

        modeloRegistro.agregarObservador(frmRegistrar);
        modeloRegistro.agregarObservador(new FrmConfigurarPartida(controlador));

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
        // La ventana de la partida anterior ya no escucha
        if (frmElegirActual != null) {
            modeloElegir.quitarSubscriptor(frmElegirActual);
        }
        frmElegirActual = frmElegir;
        modeloElegir.agregarSubscriptor(frmElegir);
        modeloSala.setAlAceptarse(() -> SwingUtilities.invokeLater(() -> {
            sala.dispose();
            frmElegir.setVisible(true);
            controladorElegir.solicitarTablerosDisponibles();
        }));
    }

    private static void armarPartida(ICasoUsoCliente casoUso, JugadorJuegoDTO jugadorConTablero, NivelDTO nivel,
            Runnable alSiguientePartida) {
        ModeloPartida modelo = new ModeloPartida(casoUso, jugadorConTablero, nivel);
        modelo.setAlSiguientePartida(alSiguientePartida);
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
