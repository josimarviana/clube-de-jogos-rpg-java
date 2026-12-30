package rpg;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/** A porta do motor. Quem está fora do pacote joga por aqui, e só por aqui. */
public final class Partida {
    private Jogo jogo;
    private Marca giz;
    private int feitasNoGiz;   // quantas jogadas já estavam feitas quando o giz foi riscado
    private final Dado sorte;
    private final Deque<Jogada> feitas = new ArrayDeque<>();      // a última feita fica no topo
    private final Deque<Jogada> desfeitas = new ArrayDeque<>();   // a última desfeita fica no topo

    private Partida(Jogo jogo, Dado sorte) {
        this.jogo = jogo;
        this.sorte = sorte;
        this.giz = new Marca(jogo);   // a porta da sala já vem riscada
    }

    /** Abre uma sala da campanha. A mesma semente dá sempre a mesma batalha. */
    public static Partida abrir(String sala, long semente) throws IOException {
        Path pasta = Path.of("campanha").resolve(sala);
        Diario calado = new Diario(linha -> { });   // quem mostra é a tela
        Dado sorte = new Sorteio(new Random(semente));
        Jogo jogo = new Jogo(sorte, new Cofre(Cofre.CHEIO), calado);
        jogo.chao = Mapas.daSala(pasta);
        jogo.carregarCampanha(pasta.resolve("campanha.txt"));
        return new Partida(jogo, sorte);
    }

    /** Joga até o fim da rodada e devolve o que aconteceu. Depois do fim da batalha, não acontece nada. */
    public List<String> rodada() {
        int antes = jogo.diario.linhas.size();
        do {
            if (!umaVez()) break;
        } while (jogo.proxima != 0);
        return novas(antes);
    }

    /** Joga uma vez só, a de quem vem depois, e devolve o que aconteceu nela. */
    public List<String> vez() {
        int antes = jogo.diario.linhas.size();
        umaVez();
        return novas(antes);
    }

    /** Volta uma vez. Devolve false se não há o que desfazer. */
    public boolean desfazer() {
        if (feitas.size() == feitasNoGiz) return false;
        Jogada ultima = feitas.pop();
        jogo = ultima.desfazer();
        desfeitas.push(ultima);
        return true;
    }

    /** Depois de desfazer, seguir é rever: a vez desfeita volta igual. Sem nenhuma, joga uma nova. */
    private boolean umaVez() {
        if (jogo.acabou()) return false;
        if (!desfeitas.isEmpty()) {
            Jogada jogada = desfeitas.pop();
            jogada.fazer(jogo);
            feitas.push(jogada);
            return true;
        }
        feitas.push(Jogada.nova(jogo, sorte));
        return true;
    }

    private List<String> novas(int antes) {
        return List.copyOf(jogo.diario.linhas.subList(antes, jogo.diario.linhas.size()));
    }

    /** Tudo o que o diário já anotou. */
    public List<String> diario() { return List.copyOf(jogo.diario.linhas); }

    /** A mesa como está agora. */
    public Quadro quadro() {
        List<Quadro.Pessoa> pessoas = new ArrayList<>();
        for (int i = 0; i < jogo.nome.size(); i++) {
            if (jogo.x.get(i) < 0) continue;   // ainda não entrou no mapa
            pessoas.add(new Quadro.Pessoa(jogo.nome.get(i), jogo.heroi(i), Math.max(0, jogo.vida.get(i)),
                    jogo.vidaCheia.get(i), jogo.item.get(i), Itens.nomes(jogo.tipoDe(i))));
        }
        return new Quadro(jogo.rodada, jogo.cofre.ouro(), jogo.tela.mapa(), pessoas);
    }

    /** O que esperar do golpe de alguém. Perguntar não muda a batalha. */
    public Previsao previsao(String nome) {
        int i = jogo.nome.indexOf(nome);
        if (i == -1) throw new IllegalArgumentException("ninguém se chama " + nome);
        return jogo.prever(i);
    }

    /** Uma nova tentativa a partir daqui. As jogadas de antes do giz não se desfazem mais. */
    public void riscarGiz() {
        giz = new Marca(jogo);
        feitasNoGiz = feitas.size();
    }

    /** Volta para o giz, com outra sorte: o que foi jogado depois dele sai da história. */
    public void voltarAoGiz() {
        jogo = giz.voltar();
        while (feitas.size() > feitasNoGiz) feitas.pop();
        desfeitas.clear();
    }

    public boolean acabou() { return jogo.acabou(); }

    public boolean venceram() { return jogo.venceram(); }
}
