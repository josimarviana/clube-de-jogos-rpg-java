package rpg;

/** Do que é feito o golpe. Cada um visita as seis matérias e diz o que faz em cada uma. */
enum Elemento implements Visitante<Efeito> {
    COMUM {
        @Override public Efeito comum() { return Efeito.NORMAL; }
        @Override public Efeito osso() { return Efeito.NADA; }
        @Override public Efeito pedra() { return Efeito.METADE; }
        @Override public Efeito ferro() { return Efeito.NORMAL; }
        @Override public Efeito fogo() { return Efeito.NORMAL; }
        @Override public Efeito gelo() { return Efeito.NORMAL; }
    },

    MAGIA {
        @Override public Efeito comum() { return Efeito.NORMAL; }
        @Override public Efeito osso() { return Efeito.NORMAL; }
        @Override public Efeito pedra() { return Efeito.NORMAL; }
        @Override public Efeito ferro() { return Efeito.METADE; }
        @Override public Efeito fogo() { return Efeito.NORMAL; }
        @Override public Efeito gelo() { return Efeito.NORMAL; }
    },

    FOGO {
        @Override public Efeito comum() { return Efeito.NORMAL; }
        @Override public Efeito osso() { return Efeito.NADA; }
        @Override public Efeito pedra() { return Efeito.METADE; }
        @Override public Efeito ferro() { return Efeito.DOBRO; }
        @Override public Efeito fogo() { return Efeito.NORMAL; }
        @Override public Efeito gelo() { return Efeito.DOBRO; }
    },

    GELO {
        @Override public Efeito comum() { return Efeito.NORMAL; }
        @Override public Efeito osso() { return Efeito.NADA; }
        @Override public Efeito pedra() { return Efeito.DOBRO; }
        @Override public Efeito ferro() { return Efeito.NORMAL; }
        @Override public Efeito fogo() { return Efeito.METADE; }
        @Override public Efeito gelo() { return Efeito.NORMAL; }
    },

    PEDRA {
        @Override public Efeito comum() { return Efeito.NORMAL; }
        @Override public Efeito osso() { return Efeito.NADA; }
        @Override public Efeito pedra() { return Efeito.METADE; }
        @Override public Efeito ferro() { return Efeito.NORMAL; }
        @Override public Efeito fogo() { return Efeito.DOBRO; }
        @Override public Efeito gelo() { return Efeito.METADE; }
    };
}
