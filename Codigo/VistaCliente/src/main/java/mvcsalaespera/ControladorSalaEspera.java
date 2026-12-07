package mvcsalaespera;

public class ControladorSalaEspera {

    private final ModeloSalaEspera modelo;

    public ControladorSalaEspera(ModeloSalaEspera modelo) {
        this.modelo = modelo;
    }

    public void solicitarInicio() {
        modelo.solicitarInicio();
    }

    public void responderSolicitud(boolean acepta) {
        modelo.responderSolicitud(acepta);
    }
}
