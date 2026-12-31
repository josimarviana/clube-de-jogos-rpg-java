package arquivos;

import java.nio.file.Files;
import java.nio.file.Path;
import rpg.Caderno;

/** Escolhe o caderno de quem abre o jogo. O terminal e a janela perguntam aqui; o motor nem sabe que houve escolha. */
public final class Cadernos {
    private Cadernos() {}

    /** A pasta campanha, se houver uma aqui: a Carla escreve nela. Longe do projeto, o que veio no pacote. */
    public static Caderno daqui() { return de(Path.of("campanha")); }

    static Caderno de(Path pasta) {
        return Files.isDirectory(pasta) ? new CadernoEmPasta(pasta) : new CadernoNoPacote();
    }
}
