package mvcsalaespera;

public interface IObservadorSala {

    void updateSolicitudEnviada(IModeloSala modelo);

    void updateConfirmacion(IModeloSala modelo);

    void updateAceptacion(IModeloSala modelo);

    void updateSolicitudCerrada(IModeloSala modelo);

    void updateMensaje(IModeloSala modelo);

    void updateJugadores(IModeloSala modelo);

    void updateAjustes(IModeloSala modelo);
}
