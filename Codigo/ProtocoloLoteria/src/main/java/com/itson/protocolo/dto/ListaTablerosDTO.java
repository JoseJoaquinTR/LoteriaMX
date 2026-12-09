package com.itson.protocolo.dto;

import java.io.Serializable;

public record ListaTablerosDTO(TableroDTO[] tableros) implements Serializable {
}
