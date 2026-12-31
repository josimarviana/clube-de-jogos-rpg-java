package rpg;

import java.util.List;

/** A queda de verdade: muda a mesa e conta no diário. */
class QuedaNaMesa implements Queda {
    private final Jogo mesa;
    private final int quem;

    QuedaNaMesa(Jogo mesa, int quem) {
        this.mesa = mesa;
        this.quem = quem;
    }

    @Override public void deixarOuro(int quanto) { mesa.cofre.guardar(quanto); }

    @Override public void dividirEm(String tipo) {
        String nome = mesa.nome.get(quem);
        int primeiro = mesa.nome.size();
        mesa.adicionar(tipo, nome + "a", mesa.x.get(quem), mesa.y.get(quem));
        mesa.adicionar(tipo, nome + "b", mesa.x.get(quem), mesa.y.get(quem));
        // no esquadrão, os dois ficam no lugar de quem caiu
        mesa.esquadroes.trocar(quem, new Grupo("pedaços de " + nome,
                List.of(new Um(primeiro, nome + "a"), new Um(primeiro + 1, nome + "b"))));
        mesa.avisarVida(primeiro);
        mesa.avisarVida(primeiro + 1);
        mesa.diario.dizer(nome + " se divide em dois");
    }

    @Override public void tremer() {
        mesa.diario.dizer("o morro treme");
        mesa.chao.soltarTeto(mesa.x.get(quem), mesa.y.get(quem));
    }
}
