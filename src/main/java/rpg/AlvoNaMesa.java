package rpg;

/** O alvo de verdade: muda as listas da mesa e conta no diário. */
class AlvoNaMesa implements Alvo {
    private final Jogo mesa;
    private final int quem;
    private final int alvo;

    AlvoNaMesa(Jogo mesa, int quem, int alvo) {
        this.mesa = mesa;
        this.quem = quem;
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

    @Override public void empurrar() {
        int nx = 2 * mesa.x.get(alvo) - mesa.x.get(quem);   // a casa do outro lado
        int ny = 2 * mesa.y.get(alvo) - mesa.y.get(quem);
        if (mesa.tipoDe(alvo).passo() == 0 || !mesa.livre(nx, ny)) return;
        mesa.x.set(alvo, nx);
        mesa.y.set(alvo, ny);
        mesa.diario.dizer("o golpe empurra " + mesa.nome.get(alvo));
        mesa.pisar(alvo);
    }
}
