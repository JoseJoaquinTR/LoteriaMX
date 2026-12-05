package com.itson.servidor.dominio;

/**
 * Las 54 cartas de la loteria. El numero de una carta es su posicion + 1.
 */
final class CatalogoCartas {

    static final String[] NOMBRES = {
        "El Gallo", "El Diablito", "La Dama", "El Catrin", "El Paraguas", "La Sirena",
        "La Escalera", "La Botella", "El Barril", "El Arbol", "El Melon", "El Valiente",
        "El Gorrito", "La Muerte", "La Pera", "La Bandera", "El Bandolon", "El Violoncello",
        "La Garza", "El Pajaro", "La Mano", "La Bota", "La Luna", "El Cotorro",
        "El Borracho", "El Negrito", "El Corazon", "La Sandia", "El Tambor", "El Camaron",
        "Las Jaras", "El Musico", "La Arana", "El Soldado", "La Estrella", "El Cazo",
        "El Mundo", "El Apache", "El Nopal", "El Alacran", "La Rosa", "La Calavera",
        "La Campana", "El Cantarito", "El Venado", "El Sol", "La Corona", "La Chalupa",
        "El Pino", "El Pescado", "La Palma", "La Maceta", "El Arpa", "La Rana"};

    private CatalogoCartas() {
    }

    static boolean existe(int numero) {
        return numero >= 1 && numero <= NOMBRES.length;
    }

    static Carta carta(int numero) {
        return new Carta(numero, NOMBRES[numero - 1], null);
    }
}
