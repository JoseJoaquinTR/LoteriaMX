package com.itson.griton.casosuso;

import com.itson.protocolo.dto.Mensaje;

public interface INotificadorCartas {

    void notificar(Mensaje m, String ip, int puerto);
}
