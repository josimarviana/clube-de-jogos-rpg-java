package controle;

import java.util.List;
import java.util.function.LongUnaryOperator;
import rpg.Caderno;
import rpg.Enredo;
import rpg.Fato;
import rpg.Memoria;
import rpg.Partida;
import rpg.Situacao;

/** As salas do enredo, uma depois da outra. Serve ao terminal e à janela. Onde o grupo parou, quem diz é a memória. */
public final class Campanha {
    private final Caderno caderno;
    private final Enredo enredo;
    private final Memoria memoria;
    private final LongUnaryOperator sorte;
    private Situacao agora;
    private Enredo.Pagina pagina;   // null depois da última sala
    private Partida partida;

    /** A sorte recebe quantas batalhas já houve e devolve a semente da próxima. */
    public Campanha(Caderno caderno, Memoria memoria, LongUnaryOperator sorte) {
        this.caderno = caderno;
        this.enredo = Enredo.doCaderno(caderno);
        this.memoria = memoria;
        this.sorte = sorte;
        abrir();
    }

    private void abrir() {
        List<Fato> fatos = memoria.fatos();
        agora = Situacao.de(fatos);
        pagina = enredo.proxima(agora).orElse(null);
        partida = pagina == null ? null : Partida.abrir(caderno, pagina.sala(), sorte.applyAsLong(agora.batalhas()));
    }

    public boolean acabou() { return pagina == null; }

    /** A página de agora. Depois do fim, não há. */
    public Enredo.Pagina pagina() { return pagina; }

    public Partida partida() { return partida; }

    public Enredo.Fim fim() { return enredo.fim(); }

    public int salas() { return enredo.salas().size(); }

    public int vencidas() { return (int) enredo.salas().stream().filter(agora.vencidas()::contains).count(); }

    public int batalhas() { return agora.batalhas(); }

    public boolean podeSeguir() { return !acabou() && partida.acabou(); }

    /** Guarda a batalha e abre a próxima sala. Quem perdeu encontra a mesma, com outra sorte. */
    public void seguir() {
        if (!podeSeguir()) throw new IllegalStateException("a batalha ainda não acabou");
        if (!jaGuardada()) memoria.acrescentar(partida.fatos());   // se falhar, a batalha continua aqui, e dá para tentar de novo
        abrir();
    }

    /** O painel também sabe guardar. A mesma batalha não entra duas vezes. */
    private boolean jaGuardada() {
        List<Fato> tudo = memoria.fatos(), esta = partida.fatos();
        return tudo.size() >= esta.size() && tudo.subList(tudo.size() - esta.size(), tudo.size()).equals(esta);
    }
}
