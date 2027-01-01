package rpg;

import java.util.List;
import java.util.Optional;

/**
 * O que o jogo pede à campanha. Quem guarda as páginas, e onde, não é da conta dele.
 * Por que uma porta: decisoes/0006-as-paginas-chegam-por-uma-porta.md
 */
public interface Caderno {
    /** As linhas de uma página, ou nada, se ela não existe. A sala "" é a entrada da mina. */
    Optional<List<String>> pagina(String sala, String nome);

    /** A página sem a qual não há jogo. */
    default List<String> exigir(String sala, String nome) {
        return pagina(sala, nome).orElseThrow(() -> new IllegalArgumentException(
                "o caderno não tem a página " + nome + (sala.isEmpty() ? "" : " da " + sala)));
    }
}
