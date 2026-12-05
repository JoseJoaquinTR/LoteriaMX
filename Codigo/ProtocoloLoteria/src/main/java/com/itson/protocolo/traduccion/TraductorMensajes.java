package com.itson.protocolo.traduccion;

import com.itson.protocolo.dto.Mensaje;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.UncheckedIOException;

/**
 * Pasa un Mensaje del protocolo a bytes y de bytes a Mensaje. Lo usan los
 * adaptadores de red del cliente y del servidor; los casos de uso nunca ven
 * bytes. Solo acepta clases del protocolo al leer.
 */
public class TraductorMensajes {

    private static final ObjectInputFilter FILTRO
            = ObjectInputFilter.Config.createFilter("com.itson.protocolo.**;java.lang.*;!*");

    public byte[] traducirABytes(Mensaje m) {
        try (ByteArrayOutputStream salida = new ByteArrayOutputStream(); ObjectOutputStream objeto = new ObjectOutputStream(salida)) {
            objeto.writeObject(m);
            objeto.flush();
            return salida.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public Mensaje traducirAMensaje(byte[] datos) {
        try (ObjectInputStream objeto = new ObjectInputStream(new ByteArrayInputStream(datos))) {
            objeto.setObjectInputFilter(FILTRO);
            return (Mensaje) objeto.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalArgumentException(e);
        }
    }
}
