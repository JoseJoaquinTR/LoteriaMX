package mvcjugarpartida;

/**
 * Observador del modelo. Un solo metodo: el evento que cambio se consulta con
 * modelo.getEvento().
 */
public interface IObservador {

    void update(IModelo modelo);
}
