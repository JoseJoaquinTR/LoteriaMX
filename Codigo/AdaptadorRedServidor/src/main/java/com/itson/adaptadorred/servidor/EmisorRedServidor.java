package com.itson.adaptadorred.servidor;

import com.itson.componentecomunicacion.IDispatcher;
import com.itson.griton.casosuso.IEmisorRedServidor;
import com.itson.protocolo.dto.Mensaje;
import com.itson.protocolo.traduccion.TraductorMensajes;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class EmisorRedServidor implements IEmisorRedServidor {

    private final TraductorMensajes traductor = new TraductorMensajes();
    private final Map<Integer, String> ipsJugadores = new ConcurrentHashMap<>();
    private IDispatcher dispatcher;
    private int puertoBase;

    public void setDispatcher(IDispatcher dispatcher) {
        this.dispatcher = dispatcher;
    }

    public void setPuertoBase(int puertoBase) {
        this.puertoBase = puertoBase;
    }

    @Override
    public void registrarIp(int idJugador, String ip) {
        ipsJugadores.put(idJugador, ip);
    }

    @Override
    public void quitarIp(int idJugador) {
        ipsJugadores.remove(idJugador);
    }

    @Override
    public void enviarATodos(Mensaje m) {
        byte[] datos = traductor.traducirABytes(m);
        ipsJugadores.forEach((id, ip) -> dispatcher.enviar(datos, ip, puertoBase + id));
    }

    @Override
    public void enviarATodosExcepto(Mensaje m, int idJugador) {
        byte[] datos = traductor.traducirABytes(m);
        ipsJugadores.forEach((id, ip) -> {
            if (id != idJugador) {
                dispatcher.enviar(datos, ip, puertoBase + id);

            }
        });
    }

    @Override
    public void notificar(Mensaje m, String ip, int puerto) {
        dispatcher.enviar(traductor.traducirABytes(m), ip, puerto);
    }

    @Override
    public void enviarA(Mensaje m, int idJugador) {
        String ip = ipsJugadores.get(idJugador);
        if (ip != null) {
            dispatcher.enviar(traductor.traducirABytes(m), ip, puertoBase + idJugador);
        }
    }
}
