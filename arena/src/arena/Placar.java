package arena;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Quem ganhou o quê. Cada linha é o número da mensagem e o nome de quem ganhou.
 * O número e o ponto estão na mesma linha de propósito: ou ficam os dois, ou nenhum.
 */
public final class Placar implements AutoCloseable {
    public enum Nota { ANOTADO, REPETIDO, OUTRO_GANHADOR }

    private final Map<String, String> vitorias = new LinkedHashMap<>();
    private final LinhasNoDisco linhas;

    public Placar(Path arquivo) {
        linhas = new LinhasNoDisco(arquivo);
        for (String linha : linhas.lidas()) vitorias.put(linha.substring(0, linha.indexOf(';')), linha.substring(linha.indexOf(';') + 1));
    }

    /** Repetido não é erro: o ponto já está aqui, uma vez só. O mesmo número com outro nome é. */
    public Nota anotar(Mensagem mensagem) {
        String antes = vitorias.get(mensagem.numero());
        if (antes != null) return antes.equals(mensagem.texto()) ? Nota.REPETIDO : Nota.OUTRO_GANHADOR;
        linhas.acrescentar(mensagem.numero() + ";" + mensagem.texto());
        vitorias.put(mensagem.numero(), mensagem.texto());
        return Nota.ANOTADO;
    }

    public long vitorias(String quem) { return vitorias.values().stream().filter(quem::equals).count(); }

    @Override public void close() { linhas.close(); }
}
