package arquivos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import rpg.Fato;
import rpg.Partida;

/** Os fatos vão para o arquivo e voltam iguais, e o arquivo de ontem continua valendo. */
class CronicasTest {
    static final Path GUARDADA = Path.of("src/test/resources/cronicas/um-de-cada.fatos");

    static List<Fato> jogar(String sala, long semente) {
        Partida partida = Partida.abrir(new CadernoEmPasta(Path.of("campanha")), sala, semente);
        for (int r = 0; r < 30 && !partida.acabou(); r++) partida.rodada();
        return partida.fatos();
    }

    // ---- caso normal
    @Test
    void cadaFatoEhUmaLinha() {
        assertEquals("Caiu;G1;Raizeira;óleo aceso", Cronicas.linha(new Fato.Caiu("G1", "Raizeira", "óleo aceso")));
        assertEquals("TremeuOMorro", Cronicas.linha(new Fato.TremeuOMorro()));
        assertEquals(new Fato.Chegou("Ana", true, 30), Cronicas.daLinha("Chegou;Ana;true;30"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "sala-1", "sala-2", "sala-3", "sala-4", "sala-5", "sala-6", "sala-7", "sala-8", "sala-9", "sala-10",
            "sala-11", "sala-12", "sala-13", "sala-14"})
    void oQueSeGuardaVoltaIgual(String sala, @TempDir Path pasta) throws IOException {
        List<Fato> fatos = jogar(sala, 7);
        Cronicas.acrescentar(pasta.resolve("c.fatos"), fatos);
        assertEquals(fatos, Cronicas.ler(pasta.resolve("c.fatos")));
    }

    @Test
    void aSegundaBatalhaEntraDepoisDaPrimeira(@TempDir Path pasta) throws IOException {
        Path arquivo = pasta.resolve("c.fatos");
        Cronicas.acrescentar(arquivo, jogar("sala-3", 5));
        String antes = Files.readString(arquivo);
        Cronicas.acrescentar(arquivo, jogar("sala-14", 6));
        assertTrue(Files.readString(arquivo).startsWith(antes));
        assertEquals(new Fato.AcabouSala(false, 10), Cronicas.ler(arquivo).get(Cronicas.ler(arquivo).size() - 1));
    }

    // ---- no limite
    /** Mudou o nome de um fato ou de um tipo de campo? Este arquivo é de antes, e as crônicas de quem joga também são. */
    @Test
    void oArquivoDeOntemAindaSeLe() throws IOException {
        List<Fato> fatos = Cronicas.ler(GUARDADA);
        assertEquals(Files.readAllLines(GUARDADA), Cronicas.linhas(fatos));
        assertEquals(nomes(Fato.class), fatos.stream().map(f -> f.getClass().getSimpleName()).collect(Collectors.toCollection(TreeSet::new)),
                "fato novo? acrescente uma linha dele em " + GUARDADA);
    }

    private static TreeSet<String> nomes(Class<?> tipo) {
        TreeSet<String> nomes = new TreeSet<>();
        if (tipo.isRecord()) nomes.add(tipo.getSimpleName());
        else for (Class<?> filho : tipo.getPermittedSubclasses()) nomes.addAll(nomes(filho));
        return nomes;
    }

    @Test
    void campoVazioELinhaEmBranco() {
        assertEquals(List.of(new Fato.Caiu("Ana", "", "veneno"), new Fato.AbriuSala("", 100), new Fato.Falou("")),
                Cronicas.fatos(List.of("Caiu;Ana;;veneno", "", "AbriuSala;;100", "Falou;")));
    }

    // ---- entrada inválida
    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "Voou;Ana                 | não conheço o fato Voou",
        "Caiu;Ana                 | Caiu tem 3 campos, e a linha traz 1",
        "GuardouOuro;três         | número que não é número: três",
        "AcabouSala;sim;14        | nem true nem false: sim"})
    void aLinhaErradaDizOndeEPorque(String linha, String motivo, @TempDir Path pasta) throws IOException {
        Path arquivo = Files.write(pasta.resolve("c.fatos"), List.of("TremeuOMorro", linha));
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> Cronicas.ler(arquivo));
        assertEquals("c.fatos, linha 2: " + motivo, e.getMessage());
    }

    @Test
    void oQueNaoCabeNumaLinhaNaoSeGuardaPelaMetade(@TempDir Path pasta) {
        Path arquivo = pasta.resolve("c.fatos");
        for (String fala : List.of("um; dois", "um\ndois")) {
            List<Fato> fatos = List.of(new Fato.TremeuOMorro(), new Fato.Falou(fala));
            assertThrows(IllegalArgumentException.class, () -> Cronicas.acrescentar(arquivo, fatos));
        }
        assertTrue(Files.notExists(arquivo));
    }

    @Test
    void oArquivoQueFaltaReclama(@TempDir Path pasta) {
        assertThrows(NoSuchFileException.class, () -> Cronicas.ler(pasta.resolve("nada.fatos")));
    }
}
