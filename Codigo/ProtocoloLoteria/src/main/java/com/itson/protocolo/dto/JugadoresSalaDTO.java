package com.itson.protocolo.dto;

import java.io.Serializable;

// Jugadores que estan en la sala de espera.
public record JugadoresSalaDTO(JugadorPartidaDTO[] jugadores) implements Serializable {
}
