package mvciniciarpartida;

public class ControladorElegirTablero {

    private final ModeloElegirTablero modelo;

    public ControladorElegirTablero(ModeloElegirTablero modelo) {
        this.modelo = modelo;
    }

    public void solicitarTablerosDisponibles() {
        modelo.solicitarTablerosDisponibles();
    }

    public void seleccionarTablero(int numero) {
        modelo.seleccionarTablero(numero);
    }

    public void confirmarTablero() {
        modelo.confirmarTablero();
    }
}
