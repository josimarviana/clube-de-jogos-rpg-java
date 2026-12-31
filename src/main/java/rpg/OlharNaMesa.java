package rpg;

import java.util.ArrayList;
import java.util.List;

/** O olhar de verdade: lê as listas da mesa e não muda nada. */
class OlharNaMesa implements Olhar {
    private final Jogo mesa;
    private final int quem;

    OlharNaMesa(Jogo mesa, int quem) {
        this.mesa = mesa;
        this.quem = quem;
    }

    @Override public Casa eu() { return mesa.casa(quem); }

    @Override public boolean malFerido() { return mesa.malFerido(quem); }

    @Override public List<Visto> adversarios() {
        List<Visto> vistos = new ArrayList<>();
        for (int j : mesa.adversarios(quem)) vistos.add(new Visto(j, mesa.casa(j), mesa.vida.get(j)));
        return vistos;
    }

    /** Um passo de cada vez, até acabarem os do tipo. */
    @Override public List<Casa> aoAlcance() {
        List<Casa> casas = new ArrayList<>(List.of(eu()));
        int novas = 0;   // daqui em diante, as casas do último passo
        for (int passo = 0; passo < mesa.tipoDe(quem).passo(); passo++) {
            int fim = casas.size();
            for (int n = novas; n < fim; n++) {
                Casa c = casas.get(n);
                for (Casa ao : List.of(new Casa(c.x() + 1, c.y()), new Casa(c.x() - 1, c.y()),
                        new Casa(c.x(), c.y() + 1), new Casa(c.x(), c.y() - 1))) {
                    if (!casas.contains(ao) && mesa.livre(ao.x(), ao.y())) casas.add(ao);
                }
            }
            novas = fim;
        }
        return casas;
    }
}
