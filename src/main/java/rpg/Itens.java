package rpg;

import java.util.Map;
import java.util.function.UnaryOperator;

/** Do nome escrito na campanha para a camada. */
class Itens {
    private static final Map<String, UnaryOperator<Tipo>> CAMADAS = Map.of(
            "fogo", ComFogo::new,
            "anel", ComAnel::new,
            "bênção", ComBencao::new);

    private Itens() {}

    /** Empilha os itens na ordem em que foram escritos: o primeiro fica junto do corpo. */
    static Tipo vestir(Tipo tipo, String itens) {
        Tipo pilha = tipo;
        for (String nome : itens.split(",")) {
            UnaryOperator<Tipo> camada = CAMADAS.get(nome.strip());
            if (camada == null) throw new IllegalArgumentException("item desconhecido: " + nome.strip());
            Tipo nova = camada.apply(pilha);
            if (pilha.leva(item -> item.getClass() == nova.getClass())) {
                throw new IllegalArgumentException("item repetido: " + nome.strip());
            }
            pilha = nova;
        }
        return pilha;
    }
}
