package tela;

import arquivos.Cronicas;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import rpg.Fato;
import rpg.Situacao;

/** Conta os mesmos fatos do diário de outro jeito: como história. Escolhe o que interessa e deixa o resto de fora. */
public class Cronica {
    static final Path ARQUIVO = Path.of("cronica.fatos");

    public static void main(String[] args) throws IOException {
        if (!Files.exists(ARQUIVO)) {
            System.out.println("a crônica está em branco: no painel, termine uma sala e escreva guardar");
            return;
        }
        List<Fato> fatos = Cronicas.ler(ARQUIVO);
        contar(fatos).forEach(System.out::println);
        System.out.println();
        System.out.println(ateAqui(Situacao.de(fatos)));
    }

    static List<String> contar(List<Fato> fatos) {
        List<String> historia = new ArrayList<>();
        List<String> desceram = new ArrayList<>();
        int rodada = 0;
        for (Fato fato : fatos) {
            if (fato instanceof Fato.ComecouRodada && !desceram.isEmpty()) {   // só agora se sabe quem veio
                historia.add((desceram.size() == 1 ? "Desceu " : "Desceram ") + juntar(desceram) + ".");
                desceram.clear();
            }
            switch (fato) {
                case Fato.AbriuSala f -> {
                    if (!historia.isEmpty()) historia.add("");
                    historia.add("== " + nome(f.sala()));
                    desceram.clear();
                }
                case Fato.Falou f -> historia.add("\"" + f.texto() + "\"");
                case Fato.Chegou f -> { if (f.heroi()) desceram.add(f.quem()); }
                case Fato.ComecouRodada f -> rodada = f.rodada();
                case Fato.Cuidou f -> historia.add(f.quem() + " cuidou de " + f.alvo() + ".");
                case Fato.Caiu f -> historia.add(queda(f) + ", na rodada " + rodada + ".");
                case Fato.EsvaziouOCofre f -> historia.add("Na rodada " + rodada + ", o arraial ficou sem ouro para as lamparinas.");
                case Fato.TremeuOMorro f -> historia.add("O morro tremeu.");
                case Fato.AcabouSala f -> historia.add(f.venceram() ? "A sala ficou com os heróis." : "O grupo caiu.");
                default -> { }   // quem andou, quem errou e quem pegou o quê ficam para o diário
            }
        }
        return historia;
    }

    private static String queda(Fato.Caiu f) {
        if (!f.de().isEmpty()) return f.de() + " derrubou " + f.quem() + " com " + f.com();
        return f.quem() + " caiu sem que ninguém encostasse: " + f.com();
    }

    private static String nome(String sala) { return sala.isEmpty() ? "a entrada da mina" : sala; }

    static String ateAqui(Situacao agora) {
        List<String> salas = agora.vencidas().stream().map(Cronica::nome).toList();
        return "Até aqui: " + (salas.isEmpty() ? "nenhuma sala vencida" : "vencidas " + juntar(salas))
                + "; ouro no cofre: " + agora.ouro();
    }

    private static String juntar(List<String> nomes) {
        int ultimo = nomes.size() - 1;
        return ultimo == 0 ? nomes.get(0) : String.join(", ", nomes.subList(0, ultimo)) + " e " + nomes.get(ultimo);
    }
}
