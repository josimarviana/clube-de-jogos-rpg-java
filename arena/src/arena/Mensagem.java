package arena;

/** Uma notícia do que já aconteceu. Ninguém responde a ela. O número vem do assunto: o mesmo aviso tem sempre o mesmo. */
public record Mensagem(String numero, String texto) {
    public Mensagem {
        if (numero.isBlank()) throw new IllegalArgumentException("mensagem sem número");
        for (String campo : new String[] {numero, texto})
            if (campo.matches("(?s).*[;\\r\\n].*")) throw new IllegalArgumentException("não cabe numa linha: " + campo);
    }
}
