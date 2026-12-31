package rpg;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;

/** Do nome escrito na campanha para a camada. */
class Itens {
    private static final Map<String, UnaryOperator<Tipo>> CAMADAS = Map.of(
            "fogo", ComFogo::new,
            "anel", ComAnel::new,
            "bênção", ComBencao::new,
            "gelo", tipo -> new ComTempera("gelo", Elemento.GELO, tipo),
            "pedra", tipo -> new ComTempera("pedra", Elemento.PEDRA, tipo));

    private Itens() {}

    /** O que o personagem leva por cima, de fora para dentro. */
    static List<String> nomes(Tipo tipo) {
        List<String> nomes = new ArrayList<>();
        tipo.leva(item -> {
            nomes.add(item.nome());
            return false;   // não é este: siga até o fim da pilha
        });
        return nomes;
    }

    /** Empilha os itens na ordem em que foram escritos: o primeiro fica junto do corpo. */
    static Tipo vestir(Tipo tipo, String itens) {
        Tipo pilha = tipo;
        for (String nome : itens.split(",")) {
            UnaryOperator<Tipo> camada = CAMADAS.get(nome.strip());
            if (camada == null) throw new IllegalArgumentException("item desconhecido: " + nome.strip());
            Equipado nova = (Equipado) camada.apply(pilha);
            if (pilha.leva(item -> item.nome().equals(nova.nome()))) {
                throw new IllegalArgumentException("item repetido: " + nome.strip());
            }
            if (nova.naArma() && pilha.leva(Equipado::naArma)) {
                throw new IllegalArgumentException("a arma já tem outro: " + nome.strip());
            }
            pilha = nova;
        }
        return pilha;
    }
}
