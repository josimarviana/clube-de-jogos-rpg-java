package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import org.junit.jupiter.api.Test;

/** O mural, sem batalha nenhuma: quem assina ouve, quem fecha para de ouvir. */
class MuralTest {
    static final Evento UM = new Evento.Fala("um"), DOIS = new Evento.Fala("dois");

    // ---- caso normal
    @Test
    void todosOuvemNaOrdemEmQueAssinaram() {
        Mural mural = new Mural();
        List<String> ouvido = new ArrayList<>();
        mural.assinar(e -> ouvido.add("barras " + e));
        mural.assinar(e -> ouvido.add("sino " + e));
        mural.ouvir(UM);
        assertEquals(List.of("barras " + UM, "sino " + UM), ouvido);
    }

    @Test
    void quemFechaParaDeOuvirEOsOutrosContinuam() {
        Mural mural = new Mural();
        List<Evento> fica = new ArrayList<>(), sai = new ArrayList<>();
        mural.assinar(fica::add);
        Assinatura assinatura = mural.assinar(sai::add);
        mural.ouvir(UM);
        assinatura.close();
        mural.ouvir(DOIS);
        assertEquals(List.of(UM, DOIS), fica);
        assertEquals(List.of(UM), sai);
    }

    // ---- casos de limite
    @Test
    void semNinguemOEventoVaiParaAsSobras() {
        Mural mural = new Mural();
        mural.ouvir(UM);
        List<Evento> ouvido = new ArrayList<>();
        mural.assinar(ouvido::add);
        mural.ouvir(DOIS);
        assertEquals(List.of(UM), mural.sobras());
        assertEquals(List.of(DOIS), ouvido);   // quem chega depois não recebe o que passou
    }

    @Test
    void oMesmoOuvinteDuasVezesTemDuasAssinaturas() {
        Mural mural = new Mural();
        List<Evento> ouvido = new ArrayList<>();
        Ouvinte ouvinte = ouvido::add;
        Assinatura primeira = mural.assinar(ouvinte);
        mural.assinar(ouvinte);
        mural.ouvir(UM);
        primeira.close();
        primeira.close();   // fechar de novo não leva a outra junto
        mural.ouvir(DOIS);
        assertEquals(List.of(UM, UM, DOIS), ouvido);
    }

    @Test
    void daParaSairNoMeioDoAviso() {
        Mural mural = new Mural();
        List<String> ouvido = new ArrayList<>();
        Assinatura[] minha = new Assinatura[1];
        minha[0] = mural.assinar(e -> { ouvido.add("uma vez só"); minha[0].close(); });
        mural.assinar(e -> ouvido.add("sempre"));
        mural.ouvir(UM);
        mural.ouvir(DOIS);
        assertEquals(List.of("uma vez só", "sempre", "sempre"), ouvido);
    }

    // ---- casos inválidos
    @Test
    void quemFalhaNaoCalaOsOutrosEOErroFicaNoRegistro() {
        Mural mural = new Mural();
        List<Evento> ouvido = new ArrayList<>();
        mural.assinar(e -> { throw new IllegalStateException("tela quebrada"); });
        mural.assinar(ouvido::add);
        List<LogRecord> registros = registrando(() -> mural.ouvir(UM));
        assertEquals(List.of(UM), ouvido);
        assertEquals(1, registros.size());
        assertEquals("tela quebrada", registros.get(0).getThrown().getMessage());
    }

    @Test
    void ninguemDeForaMexeNasSobras() {
        Mural mural = new Mural();
        mural.ouvir(UM);
        assertThrows(UnsupportedOperationException.class, () -> mural.sobras().clear());
    }

    @Test
    void assinarSemOuvinte() {
        assertThrows(NullPointerException.class, () -> new Mural().assinar(null));
    }

    /** O que foi para o registro de erros, sem sujar a tela do teste. */
    static List<LogRecord> registrando(Runnable acao) {
        List<LogRecord> registros = new ArrayList<>();
        Logger registro = Logger.getLogger("rpg");
        Handler guarda = new Handler() {
            @Override public void publish(LogRecord r) { registros.add(r); }
            @Override public void flush() { }
            @Override public void close() { }
        };
        boolean antes = registro.getUseParentHandlers();
        registro.setUseParentHandlers(false);
        registro.addHandler(guarda);
        try {
            acao.run();
        } finally {
            registro.removeHandler(guarda);
            registro.setUseParentHandlers(antes);
        }
        return registros;
    }
}
