package decisoes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** A pasta decisoes/ continua inteira? O teste não sabe se a decisão é boa: isso é conversa de gente. */
class DecisoesTest {
    private static final Path PASTA = Path.of("decisoes");

    private static final String BOA = """
            # 0001. A sopa é de milho

            - **Situação:** aceita
            - **Quando:** hoje
            - **Vigiada por:** ninguém

            ## Contexto

            Sobrou milho.

            ## Alternativas

            - **Milho.** Já temos.
            - **Feijão.** Precisa comprar.

            ## Decisão

            Vamos de milho.

            ## Consequências

            - **Ganho:** sai hoje.
            - **Preço:** é a terceira da semana.

            ## Rever quando

            Acabar o milho.
            """;

    private static Registro boa() { return Registro.ler("0001-a-sopa-e-de-milho.md", BOA); }

    private static Registro trocando(String de, String para) {
        assertTrue(BOA.contains(de), de);
        return Registro.ler("0001-a-sopa-e-de-milho.md", BOA.replace(de, para));
    }

    private static Registro feijao(String campo) {
        return Registro.ler("0002-a-sopa-e-de-feijao.md", BOA.replace("# 0001. A sopa é de milho", "# 0002. A sopa é de feijão")
                .replace("- **Quando:** hoje\n", "- **Quando:** amanhã\n" + campo));
    }

    private static List<Path> codigo() throws IOException {
        List<Path> arquivos = new ArrayList<>();
        for (String raiz : List.of("src", "gui/src", "gui/tests", "arena/src", "arena/tests", "rabbit/src", "rabbit/tests"))
            try (Stream<Path> todos = Files.walk(Path.of(raiz))) { todos.filter(a -> a.toString().endsWith(".java")).forEach(arquivos::add); }
        return arquivos;
    }

    // ---- a pasta de verdade
    @Test
    void aPastaNaoTemProblemas() throws IOException {
        List<Registro> todos = Registro.daPasta(PASTA);
        assertTrue(todos.size() >= 9, "são " + todos.size());
        assertEquals(List.of(), Registro.problemas(todos));
    }

    /** O índice é escrito à mão. Ele pode esquecer uma linha; o teste, não. */
    @Test
    void oIndiceContaAMesmaHistoria() throws IOException {
        List<String> esperadas = new ArrayList<>();
        for (Registro r : Registro.daPasta(PASTA)) {
            String situacao = r.substituidaPor() == 0 ? r.situacao() : "substituída pela %04d".formatted(r.substituidaPor());
            esperadas.add("| [%04d](%s) | %s | %s |".formatted(r.numero(), r.arquivo(), r.titulo(), situacao));
        }
        assertEquals(esperadas, Files.readAllLines(PASTA.resolve("README.md")).stream().filter(l -> l.startsWith("| [")).toList());
    }

    /** Se um teste mudar de nome, a decisão fica sem vigia, e ninguém percebe. */
    @Test
    void osVigiasExistem() throws IOException {
        List<String> testes = codigo().stream().map(a -> a.getFileName().toString().replace(".java", "")).toList();
        int vigias = 0;
        for (Registro r : Registro.daPasta(PASTA)) {
            String vigia = r.campos().get("Vigiada por");
            Matcher m = Pattern.compile("`(\\w+)`").matcher(vigia);
            int antes = vigias;
            for (; m.find(); vigias++) assertTrue(m.group(1).endsWith("Test") && testes.contains(m.group(1)), r.arquivo() + ": não achei " + m.group(1));
            assertTrue(vigias > antes || vigia.startsWith("ninguém"), r.arquivo() + ": diga quem vigia, ou \"ninguém\"");
        }
        assertTrue(vigias >= 12, "são " + vigias);
    }

    /** O código pode apontar para uma decisão, desde que ela exista e ainda valha. */
    @Test
    void oCodigoSoApontaParaDecisaoEmVigor() throws IOException {
        List<String> apontadas = new ArrayList<>();
        for (Path arquivo : codigo()) {
            if (arquivo.getFileName().toString().equals("DecisoesTest.java")) continue;
            Matcher m = Pattern.compile("decisoes/(\\d{4}-[\\w-]+\\.md)").matcher(Files.readString(arquivo));
            while (m.find()) {
                Path decisao = PASTA.resolve(m.group(1));
                assertTrue(Files.exists(decisao), arquivo + " aponta para " + decisao);
                assertEquals("aceita", Registro.ler(m.group(1), Files.readString(decisao)).situacao(), arquivo + " aponta para " + decisao);
                apontadas.add(m.group(1).substring(0, 4));
            }
        }
        assertTrue(apontadas.contains("0002"), "quem mexer no Chao precisa achar o motivo da grade");
    }

    // ---- um registro de cada vez
    @Test
    void oRegistroSeLe() {
        Registro r = boa();
        assertEquals(1, r.numero());
        assertEquals("A sopa é de milho", r.titulo());
        assertEquals("aceita", r.situacao());
        assertEquals(Registro.SECOES, List.copyOf(r.secoes().keySet()));
        assertEquals("Vamos de milho.", r.secoes().get("Decisão").strip());
        assertEquals(List.of(), Registro.problemas(List.of(r)));
    }

    @Test
    void propostaERecusadaTambemSaoSituacoes() {
        for (String situacao : List.of("proposta", "recusada")) assertEquals(List.of(), trocando("aceita", situacao).faltas());
    }

    @Test
    void oNomeVemDoTitulo() {
        assertEquals("0001-ca-e-la-3-vezes.md", trocando("A sopa é de milho", "Cá e lá: 3 vezes!").nomeEsperado());
    }

    // ---- casos de limite
    @Test
    void aTrocaSeContaDosDoisLados() {
        Registro velha = trocando("aceita", "substituída pela [0002](0002-a-sopa-e-de-feijao.md)");
        Registro nova = feijao("- **Substitui:** [0001](0001-a-sopa-e-de-milho.md)\n");
        assertEquals(2, velha.substituidaPor());
        assertEquals(1, nova.substitui());
        assertEquals(List.of(), Registro.problemas(List.of(velha, nova)));
        assertEquals(List.of("0001-a-sopa-e-de-milho.md: a 2 não diz que a substitui"), Registro.problemas(List.of(velha, feijao(""))));
        assertEquals(List.of("0002-a-sopa-e-de-feijao.md: a 1 não sabe que foi substituída"), Registro.problemas(List.of(boa(), nova)));
    }

    @Test
    void nenhumNumeroSePula() {
        assertEquals(List.of("0002-a-sopa-e-de-feijao.md: esperava o número 1"), Registro.problemas(List.of(feijao(""))));
    }

    // ---- casos inválidos
    private static void falta(String esperada, Registro r) { assertEquals(List.of(r.arquivo() + ": " + esperada), r.faltas()); }

    @Test
    void oQueFaltaApareceEscrito() {
        falta("situação desconhecida: quase", trocando("aceita", "quase"));
        falta("situação desconhecida: substituída pela outra", trocando("aceita", "substituída pela outra"));
        falta("situação desconhecida: substituída pela [0002](0003-outra.md)", trocando("aceita", "substituída pela [0002](0003-outra.md)"));
        falta("situação desconhecida: ", trocando("- **Situação:** aceita\n", ""));
        falta("falta o campo Quando", trocando("- **Quando:** hoje\n", ""));
        falta("falta o campo Vigiada por", trocando("- **Vigiada por:** ninguém\n", ""));
        falta("decidir pede pelo menos duas alternativas", trocando("- **Feijão.** Precisa comprar.\n", ""));
        falta("toda decisão tem um preço", trocando("- **Preço:** é a terceira da semana.\n", ""));
        falta("a seção Contexto está vazia", trocando("Sobrou milho.\n", ""));
        falta("as seções são " + Registro.SECOES + ", nesta ordem", trocando("## Rever quando\n\nAcabar o milho.\n", ""));
        falta("as seções são " + Registro.SECOES + ", nesta ordem", trocando("## Contexto", "## Motivo"));
        falta("as seções são " + Registro.SECOES + ", nesta ordem", Registro.ler("0001-a-sopa-e-de-milho.md",
                BOA.replace("## Contexto", "## Troca").replace("## Decisão", "## Contexto").replace("## Troca", "## Decisão")));
    }

    @Test
    void oArquivoComOutroNome() {
        Registro r = Registro.ler("0001-sopa.md", BOA);
        assertEquals(List.of("0001-sopa.md: o nome do arquivo devia ser 0001-a-sopa-e-de-milho.md"), r.faltas());
    }

    @Test
    void semTituloNaoHaRegistro() {
        for (String texto : List.of("", "A sopa é de milho\n", "# A sopa é de milho\n", "## 0001. A sopa\n")) {
            var erro = assertThrows(IllegalArgumentException.class, () -> Registro.ler("x.md", texto));
            assertEquals("x.md: a primeira linha não é \"# 0000. título\"", erro.getMessage());
        }
    }
}
