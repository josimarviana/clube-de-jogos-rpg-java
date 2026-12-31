package arquivos;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import rpg.Caderno;

/** O caderno numa pasta do computador: cada sala é uma pasta, e cada página, um arquivo. */
public final class CadernoEmPasta implements Caderno {
    private final Path raiz;

    public CadernoEmPasta(Path raiz) { this.raiz = raiz; }

    @Override public Optional<List<String>> pagina(String sala, String nome) {
        Path arquivo = raiz.resolve(sala).resolve(nome);
        if (!Files.isRegularFile(arquivo)) return Optional.empty();
        try {
            return Optional.of(Files.readAllLines(arquivo));
        } catch (IOException e) {
            throw new UncheckedIOException("não deu para ler " + arquivo, e);
        }
    }
}
