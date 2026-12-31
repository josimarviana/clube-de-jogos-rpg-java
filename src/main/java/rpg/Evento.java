package rpg;

/** Algo que já aconteceu na batalha. Só dados: quem ouve não consegue mudar o que houve. */
public sealed interface Evento {
    /** A vida de alguém mudou, ou alguém acabou de chegar. */
    record Vida(String quem, int agora, int cheia) implements Evento {}

    /** Uma fala da página da campanha. */
    record Fala(String texto) implements Evento {}

    /** Uma vez terminou, e a mesa ficou assim. */
    record Vez(Quadro quadro) implements Evento {}

    /** A mesa foi trocada inteira: alguém desfez uma vez ou voltou para o giz. */
    record Voltou(Quadro quadro) implements Evento {}
}
