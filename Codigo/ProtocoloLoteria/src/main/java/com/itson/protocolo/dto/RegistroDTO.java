package com.itson.protocolo.dto;

import java.io.Serializable;

public record RegistroDTO(int puerto, String nombre, String avatar) implements Serializable {
}
