package mvcregistro;

import com.itson.cliente.casosuso.dto.ConfiguracionDTO;

public class ControladorRegistro {

    private final ModeloRegistro modelo;

    public ControladorRegistro(ModeloRegistro modelo) {
        this.modelo = modelo;
    }

    public void registrarJugador(String nombre, String avatar) {
        modelo.registrarJugador(nombre, avatar);
    }

    public void configurarPartida(ConfiguracionDTO configuracion) {
        modelo.configurarPartida(configuracion);
    }

    public void solicitarUnirse() {
        modelo.solicitarUnirse();
    }
}
