package mvciniciarpartida;

import com.itson.cliente.casosuso.ICasoUsoIniciarPartida;
import com.itson.cliente.casosuso.IObservadorIniciarPartida;
import com.itson.cliente.casosuso.dto.JugadorJuegoDTO;
import com.itson.cliente.casosuso.dto.TableroJuegoDTO;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ModeloElegirTablero implements IModeloElegirTablero, IObservadorIniciarPartida {

    private final ICasoUsoIniciarPartida casoUso;
    private final List<ISubscriptor> subscriptores = new CopyOnWriteArrayList<>();
    private final List<TableroJuegoDTO> tablerosDisponibles = new ArrayList<>();
    private TableroJuegoDTO tableroSeleccionado;
    private TableroJuegoDTO tableroAsignado;
    private JugadorJuegoDTO jugadorLocal;
    private String mensaje;
    private boolean partidaIniciada;
    private EventoElegirTablero evento;

    public ModeloElegirTablero(ICasoUsoIniciarPartida casoUso) {
        this.casoUso = casoUso;
    }

    public void agregarSubscriptor(ISubscriptor subscriptor) {
        subscriptores.add(subscriptor);
    }

    public void quitarSubscriptor(ISubscriptor subscriptor) {
        subscriptores.remove(subscriptor);
    }

    // Volver a jugar: se elige tablero otra vez.
    public synchronized void reiniciar() {
        tablerosDisponibles.clear();
        tableroSeleccionado = null;
        tableroAsignado = null;
        jugadorLocal = null;
        mensaje = null;
        partidaIniciada = false;
    }

    private void notificarSubscriptores(EventoElegirTablero evento) {
        this.evento = evento;
        for (ISubscriptor subscriptor : subscriptores) {
            subscriptor.update(this);
        }
    }

    public synchronized void solicitarTablerosDisponibles() {
        casoUso.solicitarTablerosDisponibles();
    }

    public synchronized void seleccionarTablero(int numero) {
        if (tableroAsignado != null) {
            return;
        }
        for (TableroJuegoDTO tablero : tablerosDisponibles) {
            if (tablero.idTablero() == numero) {
                tableroSeleccionado = tablero;
                mensaje = null;
                notificarSubscriptores(EventoElegirTablero.TABLERO_SELECCIONADO);
                return;
            }
        }
    }

    public synchronized void confirmarTablero() {
        if (tableroAsignado != null) {
            return;
        }
        if (tableroSeleccionado == null) {
            mensaje = "Elige un tablero";
            notificarSubscriptores(EventoElegirTablero.TABLERO_INVALIDO);
            return;
        }
        casoUso.elegirTablero(tableroSeleccionado);
    }

    @Override
    public synchronized void tablerosDisponibles(List<TableroJuegoDTO> tableros) {
        tablerosDisponibles.clear();
        tablerosDisponibles.addAll(tableros);
        if (tableroSeleccionado != null && !contiene(tableroSeleccionado.idTablero())) {
            tableroSeleccionado = null;
        }
        notificarSubscriptores(EventoElegirTablero.TABLEROS_DISPONIBLES);
    }

    @Override
    public synchronized void tableroInvalido(TableroJuegoDTO tablero) {
        mensaje = "Carta invalida";
        notificarSubscriptores(EventoElegirTablero.TABLERO_INVALIDO);
    }

    @Override
    public synchronized void tableroAsignado(TableroJuegoDTO tablero, JugadorJuegoDTO jugadorLocal) {
        tableroAsignado = tablero;
        tableroSeleccionado = tablero;
        this.jugadorLocal = jugadorLocal;
        mensaje = null;
        notificarSubscriptores(EventoElegirTablero.TABLERO_ASIGNADO);
    }

    @Override
    public synchronized void tableroOcupado(TableroJuegoDTO tablero) {
        tablerosDisponibles.removeIf(t -> t.idTablero() == tablero.idTablero());
        tableroSeleccionado = null;
        mensaje = "Esa carta ya tiene dueño";
        notificarSubscriptores(EventoElegirTablero.TABLERO_OCUPADO);
        casoUso.solicitarTablerosDisponibles();
    }

    @Override
    public synchronized void esperarJugadores() {
        mensaje = "Esperando jugadores";
        notificarSubscriptores(EventoElegirTablero.ESPERAR_JUGADORES);
    }

    @Override
    public synchronized void partidaIniciada() {
        partidaIniciada = true;
        mensaje = null;
        notificarSubscriptores(EventoElegirTablero.PARTIDA_INICIADA);
    }

    private boolean contiene(int numero) {
        return tablerosDisponibles.stream().anyMatch(t -> t.idTablero() == numero);
    }

    @Override
    public EventoElegirTablero getEvento() {
        return evento;
    }

    @Override
    public synchronized List<TableroJuegoDTO> getTablerosDisponibles() {
        return new ArrayList<>(tablerosDisponibles);
    }

    @Override
    public synchronized TableroJuegoDTO getTableroSeleccionado() {
        return tableroSeleccionado;
    }

    @Override
    public synchronized TableroJuegoDTO getTableroAsignado() {
        return tableroAsignado;
    }

    public synchronized JugadorJuegoDTO getJugadorLocal() {
        return jugadorLocal;
    }

    @Override
    public synchronized String getMensaje() {
        return mensaje;
    }

    @Override
    public synchronized boolean isPartidaIniciada() {
        return partidaIniciada;
    }
}
