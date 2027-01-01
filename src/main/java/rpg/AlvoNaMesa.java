package rpg;

/** O alvo de verdade: muda as listas da mesa e conta o que aconteceu. */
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
        if (mesa.veneno.get(alvo) > 0 || mesa.vida.get(alvo) <= 0) return;   // o empurrão pode ter derrubado
        mesa.veneno.set(alvo, rodadas);
        mesa.aconteceu(new Fato.FicouEnvenenado(mesa.nome.get(alvo)));
    }

    @Override public void desequilibrar() {
        mesa.atordoar(alvo);
        mesa.aconteceu(new Fato.PerdeuOEquilibrio(mesa.nome.get(alvo)));
    }

    @Override public void empurrar() {
        int nx = 2 * mesa.x.get(alvo) - mesa.x.get(quem);   // a casa do outro lado
        int ny = 2 * mesa.y.get(alvo) - mesa.y.get(quem);
        mover(nx, ny, new Fato.FoiEmpurrado(mesa.nome.get(alvo)));
    }

    @Override public void puxar() {
        int dx = mesa.x.get(quem) - mesa.x.get(alvo), dy = mesa.y.get(quem) - mesa.y.get(alvo);
        boolean deLado = Math.abs(dx) >= Math.abs(dy);
        int nx = mesa.x.get(alvo) + (deLado ? Integer.signum(dx) : 0);
        int ny = mesa.y.get(alvo) + (deLado ? 0 : Integer.signum(dy));
        mover(nx, ny, new Fato.FoiPuxado(mesa.nome.get(alvo)));
    }

    /** Quem não anda não arreda, e ninguém vai para uma casa ocupada ou fechada. */
    private void mover(int nx, int ny, Fato oQueHouve) {
        if (mesa.tipoDe(alvo).passo() == 0 || !mesa.livre(nx, ny)) return;
        mesa.x.set(alvo, nx);
        mesa.y.set(alvo, ny);
        mesa.aconteceu(oQueHouve);
        mesa.pisar(alvo);
    }
}
