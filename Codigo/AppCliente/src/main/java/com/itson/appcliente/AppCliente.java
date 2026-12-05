package com.itson.appcliente;

import com.itson.adaptadorred.cliente.EmisorRedCliente;
import com.itson.adaptadorred.cliente.ReceptorRedCliente;
import com.itson.cliente.casosuso.FabricaCasoUsoCliente;
import com.itson.cliente.casosuso.ICasoUsoCliente;
import com.itson.cliente.casosuso.dto.JugadorJuegoDTO;
import com.itson.cliente.casosuso.dto.NivelDTO;
import com.itson.cliente.dominio.FabricaDominio;
import com.itson.componentecomunicacion.IDispatcher;
import com.itson.ensamblador.EnsambladorComunicacion;
import java.io.IOException;
import javax.swing.SwingUtilities;
import mvcjugarpartida.Controlador;
import mvcjugarpartida.FrmPartida;
import mvcjugarpartida.ModeloPartida;

/**
 * Raiz de composicion del cliente: crea los componentes y los conecta. No tiene
 * logica del juego.
 */
public class AppCliente {

    private static final NivelDTO NIVEL = NivelDTO.BASICO;
    private static final String IP_SERVIDOR = "127.0.0.1";
    private static final int PUERTO_SERVIDOR = 5000;
    private static final int ID_JUGADOR = 1;
    private static final int PUERTO_LOCAL = 6001;

    public static void main(String[] args) throws IOException {
        ICasoUsoCliente casoUso = FabricaCasoUsoCliente.crear(FabricaDominio.crear(), PUERTO_LOCAL);
        JugadorJuegoDTO jugadorLocal = casoUso.crearJugador(ID_JUGADOR, "Jugador" + ID_JUGADOR, "/avatars/image " + ID_JUGADOR + ".png");

        ModeloPartida modelo = new ModeloPartida(casoUso, jugadorLocal, NIVEL);
        casoUso.setObservador(modelo);

        ReceptorRedCliente receptor = new ReceptorRedCliente();
        receptor.setCasoUso(casoUso);
        IDispatcher dispatcher = EnsambladorComunicacion.ensamblar(PUERTO_LOCAL, receptor);

        EmisorRedCliente emisorRed = new EmisorRedCliente();
        emisorRed.setDispatcher(dispatcher);
        emisorRed.setIpServidor(IP_SERVIDOR);
        emisorRed.setPuerto(PUERTO_SERVIDOR);
        casoUso.setEmisorRed(emisorRed);

        Controlador controlador = new Controlador(modelo);

        SwingUtilities.invokeLater(() -> {
            FrmPartida frm = new FrmPartida(controlador, modelo);
            modelo.agregarObserver(frm);
            frm.setVisible(true);
            casoUso.unirseAPartida();
            System.out.println("Jugador " + ID_JUGADOR + " escuchando en el puerto " + PUERTO_LOCAL + ", servidor en " + IP_SERVIDOR + ":" + PUERTO_SERVIDOR);
        });
    }
}
