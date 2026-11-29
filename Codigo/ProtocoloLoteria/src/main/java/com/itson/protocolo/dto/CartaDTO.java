package com.itson.protocolo.dto;

import java.io.Serializable;

public record CartaDTO(int numero, String nombre, String imagen) implements Serializable {
}
