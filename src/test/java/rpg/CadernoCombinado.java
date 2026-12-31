package rpg;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Um caderno escrito no próprio teste, como o DadoCombinado da aula 6. Não abre arquivo nenhum. */
final class CadernoCombinado implements Caderno {
    private final Map<String, List<String>> paginas = new HashMap<>();

    /** Um goblin, uma tabela em que todo golpe é normal, uma casa e a entrada da mina. */
    CadernoCombinado() {
        com("", "tipos.txt", "goblin;comum;12;2;porrete;2;5;1");
        com("", "danos.txt", "golpe;comum;osso;ferro;pedra;fogo;gelo", "comum;normal;normal;normal;normal;normal;normal",
                "magia;normal;normal;normal;normal;normal;normal", "fogo;normal;normal;normal;normal;normal;normal",
                "gelo;normal;normal;normal;normal;normal;normal", "pedra;normal;normal;normal;normal;normal;normal");
        com("", "arraial.txt", "igreja;ouro");
        com("", "mapa.txt", "######", "#....#", "######");
        com("", "campanha.txt", "guerreiro;Ana;1;1", "goblin;G1;4;1", "> Boa noite.");
    }

    CadernoCombinado com(String sala, String nome, String... linhas) {
        paginas.put(sala + "/" + nome, List.of(linhas));
        return this;
    }

    CadernoCombinado sem(String sala, String nome) {
        paginas.remove(sala + "/" + nome);
        return this;
    }

    @Override public Optional<List<String>> pagina(String sala, String nome) {
        return Optional.ofNullable(paginas.get(sala + "/" + nome));
    }
}
