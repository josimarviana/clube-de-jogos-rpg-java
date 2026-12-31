package rpg;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/** A porta do motor. Quem está fora do pacote joga por aqui, e só por aqui. */
public final class Partida {
    private Jogo jogo;
    private final Arraial arraial;
    private final Mural mural;   // da partida, e não da mesa: a mesa troca quando se desfaz
    private Marca giz;
    private int feitasNoGiz;   // quantas jogadas já estavam feitas quando o giz foi riscado
    private final Dado sorte;   // null na partida que só revê
    private final Deque<Jogada> feitas = new ArrayDeque<>();      // a última feita fica no topo
    private final Deque<Jogada> desfeitas = new ArrayDeque<>();   // a última desfeita fica no topo

    private Partida(String sala, Dado dado, Dado sorte) throws IOException {
        this.mural = new Mural();
        this.jogo = mesa(sala, dado, mural);
        this.arraial = Arraial.daSala(Path.of("campanha"), sala);
        this.sorte = sorte;
        this.giz = new Marca(jogo);   // a porta da sala já vem riscada
    }

    /** Abre uma sala da campanha. A mesma semente dá sempre a mesma batalha. */
    public static Partida abrir(String sala, long semente) throws IOException {
        Dado sorte = new Sorteio(new Random(semente));
        return new Partida(sala, sorte, sorte);
    }

    /**
     * Revê uma batalha gravada, uma vez de cada vez. Não precisa da semente: os números estão na gravação.
     * A gravação inteira é conferida antes, e a que não bate com a sala para aqui, com a linha.
     */
    public static Partida rever(String sala, Path gravacao) throws IOException {
        Dado semSorte = (menor, maior) -> {
            throw new IllegalStateException("a gravação acabou: daqui em diante, só desfazer e rever");
        };
        Partida partida = new Partida(sala, semSorte, null);   // sem sorte: só revê
        List<String> linhas = Files.readAllLines(gravacao);
        List<Jogada> jogadas = new ArrayList<>();
        Jogo prova = partida.jogo.copia();
        for (int n = 0; n < linhas.size(); n++) {
            String linha = linhas.get(n);
            if (linha.isBlank() || linha.startsWith("#")) continue;
            try {
                if (prova.acabou()) throw new IllegalStateException("a batalha já tinha acabado");
                Jogada jogada = Jogada.daLinha(linha);
                jogada.fazer(prova);
                jogadas.add(jogada);
            } catch (IllegalArgumentException | IllegalStateException e) {
                throw new IllegalArgumentException(gravacao.getFileName() + ", linha " + (n + 1) + ": " + e.getMessage(), e);
            }
        }
        for (int n = jogadas.size() - 1; n >= 0; n--) partida.desfeitas.push(jogadas.get(n));
        return partida;
    }

    private static Jogo mesa(String sala, Dado dado, Ouvinte avisar) throws IOException {
        Path pasta = Path.of("campanha").resolve(sala);
        Diario calado = new Diario(linha -> { });   // quem mostra é a tela
        Jogo jogo = new Jogo(dado, new Cofre(Cofre.CHEIO), calado);
        jogo.avisar = avisar;
        jogo.chao = Mapas.daSala(pasta);
        jogo.carregarCampanha(pasta.resolve("campanha.txt"));
        return jogo;
    }

    /** Daqui em diante, cada evento chega a quem assinou. O que já passou não volta: comece pelo quadro. */
    public Assinatura assinar(Ouvinte ouvinte) { return mural.assinar(ouvinte); }

    /** Os eventos que saíram quando ninguém ouvia. */
    public List<Evento> sobras() { return mural.sobras(); }

    /** Desfazer e voltar ao giz trocam a mesa. Quem ouve continua, e fica sabendo. */
    private void trocarMesa(Jogo outra) {
        jogo = outra;
        jogo.avisar = mural;
        mural.ouvir(new Evento.Voltou(quadro()));
    }

    /** Grava as jogadas feitas, da porta até aqui, uma por linha. As desfeitas não entram. */
    public void gravar(Path arquivo) throws IOException {
        List<String> linhas = new ArrayList<>();
        feitas.descendingIterator().forEachRemaining(jogada -> linhas.add(jogada.linha()));
        Files.write(arquivo, linhas);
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

    /** Há mais uma vez para jogar? A gravação que se revê também acaba. */
    public boolean podeSeguir() { return !jogo.acabou() && (sorte != null || !desfeitas.isEmpty()); }

    /** Há o que desfazer depois do giz? */
    public boolean podeDesfazer() { return feitas.size() > feitasNoGiz; }

    /** Volta uma vez. Devolve false se não há o que desfazer. */
    public boolean desfazer() {
        if (!podeDesfazer()) return false;
        Jogada ultima = feitas.pop();
        desfeitas.push(ultima);
        trocarMesa(ultima.desfazer());
        return true;
    }

    /** Depois de desfazer, seguir é rever: a vez desfeita volta igual. Sem nenhuma, joga uma nova. */
    private boolean umaVez() {
        if (!podeSeguir()) return false;
        if (!desfeitas.isEmpty()) {
            Jogada jogada = desfeitas.pop();
            jogada.fazer(jogo);
            feitas.push(jogada);
        } else {
            feitas.push(Jogada.nova(jogo, sorte));
        }
        mural.ouvir(new Evento.Vez(quadro()));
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
                    jogo.vidaCheia.get(i), jogo.item.get(i), Itens.nomes(jogo.tipoDe(i)), jogo.x.get(i), jogo.y.get(i)));
        }
        return new Quadro(jogo.rodada, jogo.cofre.ouro(), jogo.tela.mapa(), pessoas, arraial.casas(jogo.cofre.ouro()), diario());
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
        while (feitas.size() > feitasNoGiz) feitas.pop();
        desfeitas.clear();
        trocarMesa(giz.voltar());
    }

    public boolean acabou() { return jogo.acabou(); }

    public boolean venceram() { return jogo.venceram(); }
}
