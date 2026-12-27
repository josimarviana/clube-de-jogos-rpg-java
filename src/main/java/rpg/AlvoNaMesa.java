package rpg;

/** O alvo de verdade: muda as listas da mesa e conta no diário. */
class AlvoNaMesa implements Alvo {
    private final Jogo mesa;
    private final int alvo;

    AlvoNaMesa(Jogo mesa, int alvo) {
        this.mesa = mesa;
        this.alvo = alvo;
    }

    @Override public void envenenar(int rodadas) {
        if (mesa.veneno.get(alvo) > 0) return;
        mesa.veneno.set(alvo, rodadas);
        mesa.diario.dizer(mesa.nome.get(alvo) + " está com veneno");
    }

    @Override public void desequilibrar() {
        mesa.tonto.set(alvo, 1);
        mesa.diario.dizer(mesa.nome.get(alvo) + " perde o equilíbrio");
    }
}
