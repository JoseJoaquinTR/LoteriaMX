package com.itson.adaptadorred.servidor;

import com.itson.protocolo.dto.Mensaje;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.UncheckedIOException;

/**
 * Pasa un Mensaje del protocolo a bytes y de bytes a Mensaje. Es un detalle del
 * adaptador: el caso de uso nunca ve bytes.
 */
class TraductorMensajes {

    private static final ObjectInputFilter FILTRO
            = ObjectInputFilter.Config.createFilter("com.itson.protocolo.**;java.lang.*;!*");

    byte[] traducirABytes(Mensaje m) {
        try (ByteArrayOutputStream salida = new ByteArrayOutputStream(); ObjectOutputStream objeto = new ObjectOutputStream(salida)) {
            objeto.writeObject(m);
            objeto.flush();
            return salida.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    Mensaje traducirAMensaje(byte[] datos) {
        try (ObjectInputStream objeto = new ObjectInputStream(new ByteArrayInputStream(datos))) {
            objeto.setObjectInputFilter(FILTRO);
            return (Mensaje) objeto.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalArgumentException(e);
        }
    }
}
