package rpg;

/** Os números de um tipo de guardião: uma linha de campanha/tipos.txt. */
record Ficha(String tipo, String molde, int vida, int passo,
             String arma, int menor, int maior, int ouro) {
    static final String SEM_ARMA = "-";

    Ficha {
        if (vida <= 0) throw new IllegalArgumentException(tipo + " nasceria com " + vida + " de vida");
        if (passo < 0 || menor < 0 || ouro < 0) throw new IllegalArgumentException("número negativo em " + tipo);
        if (menor > maior) throw new IllegalArgumentException(tipo + " tiraria de " + menor + " a " + maior);
    }

    /** Por exemplo: goblin;comum;12;1;adaga;2;5;5 */
    static Ficha de(String linha) {
        String[] c = linha.split(";", -1);
        if (c.length != 8) throw new IllegalArgumentException("esperava 8 colunas, vieram " + c.length);
        return new Ficha(c[0], c[1], numero(c[2]), numero(c[3]),
                c[4], numero(c[5]), numero(c[6]), numero(c[7]));
    }

    private static int numero(String texto) {
        try {
            return Integer.parseInt(texto.strip());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("não é um número: " + texto);
        }
    }
}
