package com.itson.appcliente;

import java.io.IOException;
import java.util.Arrays;

// Modo de prueba: registro automatico, directo a la sala de espera (CU3 y CU4).
public class AppClientePrueba {

    public static void main(String[] args) throws IOException {
        String[] conBandera = Arrays.copyOf(args, args.length + 1);
        conBandera[args.length] = "--prueba";
        AppCliente.main(conBandera);
    }
}
