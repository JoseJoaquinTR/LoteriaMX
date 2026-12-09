package com.itson.protocolo.dto;

import java.io.Serializable;

public record TableroDTO(int idTablero, int[] numerosCartas) implements Serializable {
}
