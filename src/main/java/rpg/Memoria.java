package rpg;

import java.util.List;

/**
 * Onde ficam os fatos das batalhas que já acabaram. Não há outro lugar que diga até onde o grupo chegou.
 * Por que um lugar só: decisoes/0012-onde-o-grupo-parou-sai-dos-fatos.md
 */
public interface Memoria {
    /** Tudo o que já aconteceu, na ordem. Antes da primeira batalha, uma lista vazia. */
    List<Fato> fatos();

    /** Quando este método volta, a batalha está guardada. Se ele falhar, ela continua na mesa. */
    void acrescentar(List<Fato> batalha);
}
