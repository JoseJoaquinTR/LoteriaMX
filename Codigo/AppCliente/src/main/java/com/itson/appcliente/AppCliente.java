package com.itson.appcliente;

import com.itson.adaptadorred.cliente.comun.EmisorRedCliente;
import com.itson.adaptadorred.cliente.jugarpartida.ReceptorRedCliente;
import com.itson.cliente.casosuso.CasoUsoJugarPartida;
import com.itson.cliente.casosuso.dto.JugadorJuegoDTO;
import com.itson.cliente.casosuso.dto.NivelDTO;
import com.itson.cliente.dominio.reglas.DominioLoteria;
import com.itson.ensamblador.EnsambladorComunicacion;
import java.io.IOException;
import javax.swing.SwingUtilities;
import mvcjugarpartida.controlador.Controlador;
import mvcjugarpartida.modelo.ModeloPartida;
import mvcjugarpartida.vista.FrmPartida;

public class AppCliente {

    private static final NivelDTO NIVEL = NivelDTO.BASICO;
    private static final String IP_SERVIDOR = "127.0.0.1";
    private static final int PUERTO_SERVIDOR = 5000;
    private static final int ID_JUGADOR = 1;
    private static final int PUERTO_LOCAL = 6001;

    public static void main(String[] args) throws IOException {
        CasoUsoJugarPartida casoUso = new CasoUsoJugarPartida();
        casoUso.setDominio(new DominioLoteria());

        JugadorJuegoDTO jugadorLocal = casoUso.crearJugador(ID_JUGADOR, "Jugador" + ID_JUGADOR, "/avatars/image " + ID_JUGADOR + ".png");
        casoUso.setJugadorLocal(jugadorLocal);
        casoUso.setPuertoLocal(PUERTO_LOCAL);

        ModeloPartida modelo = new ModeloPartida(casoUso, jugadorLocal, NIVEL);
        casoUso.setObservador(modelo);

        ReceptorRedCliente receptor = new ReceptorRedCliente();
        receptor.setCasoUso(casoUso);
        var dispatcher = EnsambladorComunicacion.ensamblar(PUERTO_LOCAL, receptor);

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
