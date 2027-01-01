package arena;

/**
 * A porta: o que a Arena pede a quem entende de um jogo. Não diz em que linguagem, nem onde ele está.
 * Por que dois ficam na rede e um não: decisoes/0010-damas-e-truco-sao-servicos-e-o-xadrez-nao.md
 */
public interface Arbitro {
    Parecer conferir(Pergunta pergunta);
}
