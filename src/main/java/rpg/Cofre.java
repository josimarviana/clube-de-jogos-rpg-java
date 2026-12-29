package rpg;

/** O cofre do arraial. Quem monta o jogo decide se ele é só de uma mesa ou de várias. */
class Cofre {
    static final int CHEIO = 100;
    private int ouro;

    Cofre(int ouro) { deixarCom(ouro); }

    /** A página da campanha pode dizer quanto há no cofre quando a sala começa. */
    final void deixarCom(int ouro) {
        if (ouro < 0) throw new IllegalArgumentException("cofre com ouro negativo: " + ouro);
        this.ouro = ouro;
    }

    int ouro() { return ouro; }

    void guardar(int quanto) { ouro += quanto; }

    /** O ouro da noite. Devolve true só na vez em que o cofre esvazia. */
    boolean acenderLamparinas() {
        if (ouro == 0) return false;
        ouro--;
        return ouro == 0;
    }

    Cofre copia() { return new Cofre(ouro); }
}
