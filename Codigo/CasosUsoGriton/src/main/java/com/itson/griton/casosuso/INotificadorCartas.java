/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.itson.griton.casosuso;

import com.itson.protocolo.dto.Mensaje;

/**
 *
 * @author Isaac
 */
public interface INotificadorCartas {

    void notificar(Mensaje m, String ip, int puerto);
}
