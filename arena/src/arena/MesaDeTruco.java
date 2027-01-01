package arena;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Uma mesa de truco. Sem resposta do juiz, ela guarda a vaza e espera: nada do que já foi jogado se perde.
 * Quem ganhou a partida, a mesa diz. Essa regra é do livro 3, e não se copia para cá.
 */
public final class MesaDeTruco {
    private final String nome;
    private final String regra;
    private final Arbitro arbitro;
    private final Fila avisos;
    private final List<String> vazas = new ArrayList<>();
    private String pendente;
    private boolean acabou;

    /** @param nome nunca se repete, nem na semana que vem: é dele que sai o número do aviso */
    public MesaDeTruco(String nome, String regra, Arbitro arbitro, Fila avisos) {
        this.nome = nome;
        this.regra = regra;
        this.arbitro = arbitro;
        this.avisos = avisos;
    }

    public Parecer jogar(String vaza) {
        if (acabou) throw new IllegalStateException("a partida já acabou");
        if (pendente != null) throw new IllegalStateException("esperando o juiz: " + pendente);
        pendente = vaza;
        return perguntarDeNovo();
    }

    /** Pergunta pela vaza que ficou esperando. */
    public Parecer perguntarDeNovo() {
        if (pendente == null) throw new IllegalStateException("não há nada esperando");
        Parecer parecer = arbitro.conferir(new Pergunta("truco", regra, pendente));
        if (parecer instanceof Parecer.SemResposta) return parecer;      // continua esperando
        if (parecer instanceof Parecer.Vale vale) vazas.add(pendente + " -> " + vale.detalhe());
        pendente = null;
        return parecer;
    }

    /** A mesa só acaba depois que a fila guardou o aviso. Se a fila falhar, chame de novo. */
    public void acabou(String quemGanhou) {
        if (pendente != null) throw new IllegalStateException("esperando o juiz: " + pendente);
        if (acabou) return;
        avisos.guardar(new Mensagem(nome + "/fim", quemGanhou));
        acabou = true;
    }

    public List<String> vazas() { return List.copyOf(vazas); }

    public Optional<String> esperando() { return Optional.ofNullable(pendente); }
}
