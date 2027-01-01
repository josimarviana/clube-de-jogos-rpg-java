package rpg;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Como estão as coisas, sem nunca ter visto a mesa: começa do nada e aplica os fatos, um por um, na ordem.
 * Com a lista inteira, dá o agora. Com o começo da lista, dá qualquer momento antes.
 */
public final class Situacao {
    private String sala = "";
    private int rodada;
    private int ouro;
    private int batalhas;
    private final Map<String, Integer> vidas = new LinkedHashMap<>();   // na ordem de chegada
    private final List<String> vencidas = new ArrayList<>();

    private Situacao() {}

    public static Situacao de(List<Fato> fatos) {
        Situacao agora = new Situacao();
        fatos.forEach(agora::aplicar);
        return agora;
    }

    /** Só anota o resultado que o fato traz. Nenhuma regra, nenhum dado: isso já foi decidido. */
    private void aplicar(Fato fato) {
        switch (fato) {
            case Fato.AbriuSala f -> { sala = f.sala(); ouro = f.ouro(); rodada = 0; vidas.clear(); }
            case Fato.ContouOCofre f -> ouro = f.ouro();
            case Fato.ComecouRodada f -> { rodada = f.rodada(); ouro = f.ouro(); }
            case Fato.GuardouOuro f -> ouro += f.quanto();
            case Fato.Chegou f -> vidas.put(f.quem(), f.vida());
            case Fato.Ferimento f -> vidas.put(f.quem(), f.vida());
            case Fato.BebeuPocao f -> vidas.put(f.quem(), f.vida());
            case Fato.Cuidou f -> vidas.put(f.alvo(), f.vida());
            case Fato.AcabouSala f -> { batalhas++; if (f.venceram() && !vencidas.contains(sala)) vencidas.add(sala); }
            default -> { }   // os outros contam a história e não mudam estes números
        }
    }

    public String sala() { return sala; }

    public int rodada() { return rodada; }

    public int ouro() { return ouro; }

    /** Quantas batalhas chegaram ao fim, com vitória ou sem. */
    public int batalhas() { return batalhas; }

    public Map<String, Integer> vidas() { return new LinkedHashMap<>(vidas); }

    /** As salas que o grupo já venceu, na ordem da primeira vitória. */
    public List<String> vencidas() { return List.copyOf(vencidas); }
}
