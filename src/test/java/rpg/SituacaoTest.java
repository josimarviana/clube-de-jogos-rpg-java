package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** A situação sai só dos fatos. A prova é comparar com a mesa de verdade, vez por vez. */
class SituacaoTest {
    static Map<String, Integer> vidasDaMesa(Quadro quadro) {
        Map<String, Integer> vidas = new LinkedHashMap<>();
        quadro.pessoas().forEach(p -> vidas.put(p.nome(), p.vida()));
        return vidas;
    }

    // ---- caso normal
    @ParameterizedTest
    @ValueSource(strings = {"", "sala-1", "sala-2", "sala-3", "sala-4", "sala-5", "sala-6", "sala-7", "sala-8", "sala-9", "sala-10",
            "sala-11", "sala-12", "sala-13", "sala-14"})
    void osFatosRefazemAMesaVezPorVez(String sala) {
        for (long semente = 1; semente <= 10; semente++) {
            Partida partida = Partida.abrir(Mesas.CADERNO, sala, semente);
            assertEquals(partida.quadro().ouro(), Situacao.de(partida.fatos()).ouro(), sala + ", antes da primeira vez");
            for (int v = 0; v < 400 && !partida.acabou(); v++) {
                partida.vez();
                Situacao agora = Situacao.de(partida.fatos());
                Quadro quadro = partida.quadro();
                String onde = sala + ", semente " + semente + ", vez " + v;
                assertEquals(vidasDaMesa(quadro), agora.vidas(), onde);
                assertEquals(quadro.rodada(), agora.rodada(), onde);
                assertEquals(quadro.ouro(), agora.ouro(), onde);
            }
        }
    }

    @Test
    void oComecoDaListaDaQualquerMomento() {
        List<Fato> fatos = FatosTest.jogada("sala-14", 14).fatos();
        int quinta = fatos.indexOf(FatosTest.so(Fato.ComecouRodada.class, fatos).get(5));   // onde começa a sexta
        assertEquals(0, Situacao.de(fatos.subList(0, quinta)).vidas().get("Ana"));
        assertEquals(5, Situacao.de(fatos.subList(0, quinta)).rodada());
        assertEquals(14, Situacao.de(fatos).rodada());
    }

    // ---- no limite
    @Test
    void semFatosNaoHaNada() {
        Situacao nada = Situacao.de(List.of());
        assertEquals("", nada.sala());
        assertEquals(Map.of(), nada.vidas());
        assertEquals(List.of(), nada.vencidas());
    }

    @Test
    void aSalaNovaRecebeGenteNovaEGuardaAsVencidas() {
        List<Fato> campanha = new ArrayList<>(FatosTest.jogada("sala-3", 5).fatos());
        campanha.addAll(FatosTest.jogada("sala-3", 5).fatos());                   // vencer de novo não conta duas vezes
        campanha.addAll(FatosTest.jogada("sala-14", 6).fatos());                  // esta o grupo perde
        Situacao agora = Situacao.de(campanha);
        assertEquals(List.of("sala-3"), agora.vencidas());
        assertEquals("sala-14", agora.sala());
        assertEquals(Situacao.de(FatosTest.jogada("sala-14", 6).fatos()).vidas(), agora.vidas());
    }

    @Test
    void mudarOQueAPerguntaDevolveNaoMudaASituacao() {
        Situacao agora = Situacao.de(List.of(new Fato.Chegou("Ana", true, 30)));
        agora.vidas().clear();
        assertEquals(Map.of("Ana", 30), agora.vidas());
    }
}
