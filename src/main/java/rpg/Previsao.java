package rpg;

/** Entre quanto e quanto sai o próximo golpe de alguém, se nada mudar até lá. */
public record Previsao(String quem, String alvo, String arma, int menor, int maior) {
    /** Daqui o golpe chega e tira alguma coisa. */
    public boolean alcanca() { return maior > 0; }
}
