package arquivos;

import java.io.IOException;
import java.lang.reflect.RecordComponent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import rpg.Fato;

/**
 * Guarda os fatos num arquivo, um por linha: "Caiu;G1;Raizeira;óleo aceso". Só acrescenta no fim.
 * O nome e os campos saem do próprio record, e por isso mudar o nome de um fato estraga os arquivos antigos.
 */
public final class Cronicas {
    /** O nome é um só para o terminal, a janela e a Arena. */
    public static final Path ARQUIVO = Path.of("cronica.fatos");

    private static final Map<String, Class<?>> FATOS = new TreeMap<>();
    static { conhecer(Fato.class); }

    private Cronicas() {}

    private static void conhecer(Class<?> tipo) {
        if (tipo.isRecord()) FATOS.put(tipo.getSimpleName(), tipo);
        else for (Class<?> filho : tipo.getPermittedSubclasses()) conhecer(filho);
    }

    /** O que já estava no arquivo fica como estava. */
    public static void acrescentar(Path arquivo, List<Fato> fatos) throws IOException {
        Files.write(arquivo, linhas(fatos), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    public static List<Fato> ler(Path arquivo) throws IOException {
        try {
            return fatos(Files.readAllLines(arquivo));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(arquivo.getFileName() + ", " + e.getMessage(), e);
        }
    }

    static List<String> linhas(List<Fato> fatos) { return fatos.stream().map(Cronicas::linha).toList(); }

    static List<Fato> fatos(List<String> linhas) {
        List<Fato> fatos = new ArrayList<>();
        for (int n = 0; n < linhas.size(); n++) {
            if (linhas.get(n).isBlank()) continue;
            try {
                fatos.add(daLinha(linhas.get(n)));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("linha " + (n + 1) + ": " + e.getMessage(), e);
            }
        }
        return fatos;
    }

    static String linha(Fato fato) {
        StringBuilder s = new StringBuilder(fato.getClass().getSimpleName());
        try {
            for (RecordComponent campo : fato.getClass().getRecordComponents()) {
                String valor = "" + campo.getAccessor().invoke(fato);
                if (valor.contains(";") || valor.contains("\n")) throw new IllegalArgumentException("não cabe numa linha: " + fato);
                s.append(';').append(valor);
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("não deu para escrever " + fato, e);
        }
        return s.toString();
    }

    static Fato daLinha(String linha) {
        String[] partes = linha.split(";", -1);
        Class<?> tipo = FATOS.get(partes[0]);
        if (tipo == null) throw new IllegalArgumentException("não conheço o fato " + partes[0]);
        RecordComponent[] campos = tipo.getRecordComponents();
        if (partes.length != campos.length + 1) {
            throw new IllegalArgumentException(partes[0] + " tem " + campos.length + " campos, e a linha traz " + (partes.length - 1));
        }
        Class<?>[] tipos = new Class<?>[campos.length];
        Object[] valores = new Object[campos.length];
        for (int c = 0; c < campos.length; c++) {
            tipos[c] = campos[c].getType();
            valores[c] = valor(partes[c + 1], tipos[c]);
        }
        try {
            return (Fato) tipo.getDeclaredConstructor(tipos).newInstance(valores);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("não deu para montar " + linha, e);
        }
    }

    private static Object valor(String texto, Class<?> tipo) {
        if (tipo == int.class) {
            try { return Integer.parseInt(texto); } catch (NumberFormatException e) { throw new IllegalArgumentException("número que não é número: " + texto); }
        }
        if (tipo == boolean.class) {
            if (!texto.equals("true") && !texto.equals("false")) throw new IllegalArgumentException("nem true nem false: " + texto);
            return Boolean.parseBoolean(texto);
        }
        return texto;
    }
}
