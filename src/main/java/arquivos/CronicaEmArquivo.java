package arquivos;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import rpg.Fato;
import rpg.Memoria;

/** A memória da campanha é a crônica da aula 22, sem nada ao lado dela. */
public final class CronicaEmArquivo implements Memoria {
    private final Path arquivo;

    public CronicaEmArquivo(Path arquivo) { this.arquivo = arquivo; }

    @Override public List<Fato> fatos() {
        if (!Files.exists(arquivo)) return List.of();
        try {
            return Cronicas.ler(arquivo);
        } catch (IOException e) {
            throw new UncheckedIOException("não deu para ler " + arquivo, e);
        }
    }

    @Override public void acrescentar(List<Fato> batalha) {
        try {
            Cronicas.acrescentar(arquivo, batalha);
        } catch (IOException e) {
            throw new UncheckedIOException("não deu para guardar em " + arquivo, e);
        }
    }
}
