package com.itson.cliente.casosuso.dto;

import java.util.List;

public record PartidaDTO(String estado, JugadorDTO anfitrion, List<JugadorDTO> jugadores, ConfiguracionDTO configuracion) {
}
