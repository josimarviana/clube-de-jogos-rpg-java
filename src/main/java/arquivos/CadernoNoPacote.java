package arquivos;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import rpg.Caderno;

/** O caderno que viaja junto com as classes: serve para quem abre o jogo longe da pasta do projeto. */
public final class CadernoNoPacote implements Caderno {
    @Override public Optional<List<String>> pagina(String sala, String nome) {
        if (!nome.endsWith(".txt")) return Optional.empty();   // uma pasta também "abre", e devolve a lista do que tem
        String lugar = "/campanha/" + (sala.isEmpty() ? "" : sala + "/") + nome;
        try (InputStream entrada = CadernoNoPacote.class.getResourceAsStream(lugar)) {
            if (entrada == null) return Optional.empty();
            return Optional.of(new String(entrada.readAllBytes(), StandardCharsets.UTF_8).lines().toList());
        } catch (IOException e) {
            throw new UncheckedIOException("não deu para ler " + lugar, e);
        }
    }
}
