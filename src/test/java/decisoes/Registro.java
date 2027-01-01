package decisoes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** Uma decisão escrita: o arquivo, o título, os campos do alto e as seções. */
record Registro(String arquivo, int numero, String titulo, Map<String, String> campos, Map<String, String> secoes) {
    static final List<String> SECOES = List.of("Contexto", "Alternativas", "Decisão", "Consequências", "Rever quando");
    private static final Pattern TITULO = Pattern.compile("# (\\d{4})\\. (.+)");
    private static final Pattern CAMPO = Pattern.compile("- \\*\\*(.+?):\\*\\* (.+)");
    private static final Pattern LIGACAO = Pattern.compile("\\[(\\d{4})]\\(([^)]+)\\)");

    static Registro ler(String arquivo, String texto) {
        List<String> linhas = texto.lines().toList();
        Matcher alto = TITULO.matcher(linhas.isEmpty() ? "" : linhas.get(0));
        if (!alto.matches()) throw new IllegalArgumentException(arquivo + ": a primeira linha não é \"# 0000. título\"");
        Map<String, String> campos = new LinkedHashMap<>(), secoes = new LinkedHashMap<>();
        String secao = null;
        for (String linha : linhas.subList(1, linhas.size())) {
            Matcher campo = CAMPO.matcher(linha);
            if (linha.startsWith("## ")) secoes.put(secao = linha.substring(3).strip(), "");
            else if (secao != null) secoes.merge(secao, linha + "\n", String::concat);
            else if (campo.matches()) campos.put(campo.group(1), campo.group(2).strip());
        }
        return new Registro(arquivo, Integer.parseInt(alto.group(1)), alto.group(2).strip(), campos, secoes);
    }

    /** As decisões da pasta, na ordem dos números. O modelo e o índice ficam de fora. */
    static List<Registro> daPasta(Path pasta) throws IOException {
        List<Registro> lidos = new ArrayList<>();
        try (Stream<Path> todos = Files.list(pasta)) {
            for (Path p : todos.filter(p -> !List.of("README.md", "modelo.md").contains(p.getFileName().toString())).sorted().toList())
                lidos.add(ler(p.getFileName().toString(), Files.readString(p)));
        }
        return lidos;
    }

    String situacao() { return campos.getOrDefault("Situação", ""); }

    /** O número da que tomou o lugar desta, ou 0. */
    int substituidaPor() { return situacao().startsWith("substituída pela ") ? ligacao(situacao()) : 0; }

    /** O número da que esta aposentou, ou 0. */
    int substitui() { return ligacao(campos.getOrDefault("Substitui", "")); }

    private static int ligacao(String texto) {
        Matcher m = LIGACAO.matcher(texto);
        return m.find() && m.group(2).startsWith(m.group(1) + "-") ? Integer.parseInt(m.group(1)) : 0;
    }

    /** "O mapa é uma grade" vira "0002-o-mapa-e-uma-grade.md". */
    String nomeEsperado() {
        String semAcento = Normalizer.normalize(titulo.toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return "%04d-%s.md".formatted(numero, semAcento.replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", ""));
    }

    private long itens(String secao) {
        return secoes.getOrDefault(secao, "").lines().filter(l -> l.startsWith("- **")).count();
    }

    /** O que falta neste registro, sem olhar os outros. */
    List<String> faltas() {
        List<String> faltas = new ArrayList<>();
        if (!arquivo.equals(nomeEsperado())) faltas.add("o nome do arquivo devia ser " + nomeEsperado());
        if (!List.of("proposta", "aceita", "recusada").contains(situacao()) && substituidaPor() == 0)
            faltas.add("situação desconhecida: " + situacao());
        for (String campo : List.of("Quando", "Vigiada por")) if (!campos.containsKey(campo)) faltas.add("falta o campo " + campo);
        if (!List.copyOf(secoes.keySet()).equals(SECOES)) faltas.add("as seções são " + SECOES + ", nesta ordem");
        for (String secao : secoes.keySet()) if (secoes.get(secao).isBlank()) faltas.add("a seção " + secao + " está vazia");
        if (itens("Alternativas") < 2) faltas.add("decidir pede pelo menos duas alternativas");
        if (!secoes.getOrDefault("Consequências", "").contains("**Preço:**")) faltas.add("toda decisão tem um preço");
        return faltas.stream().map(f -> arquivo + ": " + f).toList();
    }

    /** O que está errado na pasta inteira: cada registro, a numeração e as substituições. */
    static List<String> problemas(List<Registro> todos) {
        List<String> problemas = new ArrayList<>();
        for (int n = 0; n < todos.size(); n++) {
            Registro r = todos.get(n);
            problemas.addAll(r.faltas());
            if (r.numero() != n + 1) problemas.add(r.arquivo() + ": esperava o número " + (n + 1));
            if (r.substituidaPor() != 0 && todos.stream().noneMatch(o -> o.numero() == r.substituidaPor() && o.substitui() == r.numero()))
                problemas.add(r.arquivo() + ": a " + r.substituidaPor() + " não diz que a substitui");
            if (r.substitui() != 0 && todos.stream().noneMatch(o -> o.numero() == r.substitui() && o.substituidaPor() == r.numero()))
                problemas.add(r.arquivo() + ": a " + r.substitui() + " não sabe que foi substituída");
        }
        return problemas;
    }
}
