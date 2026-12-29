package rpg;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** As árvores da mesa. Cada pessoa está em uma só, e um grupo só usa o que já existe: não há volta. */
class Esquadroes {
    private final List<Parte> raizes = new ArrayList<>();

    /** Junta pessoas soltas e grupos já formados num grupo novo. */
    Parte formar(String nome, String partes, List<String> pessoas) {
        if (pessoas.contains(nome) || comEsteNome(nome) != null) throw new IllegalArgumentException("nome repetido: " + nome);
        if (partes.isBlank()) throw new IllegalArgumentException("grupo vazio: " + nome);
        List<Parte> achadas = new ArrayList<>();
        for (String parte : partes.split(",")) {
            Parte achada = achar(parte.strip(), pessoas);
            if (achadas.contains(achada)) throw new IllegalArgumentException(achada.nome() + " aparece duas vezes em " + nome);
            achadas.add(achada);
        }
        raizes.removeAll(achadas);
        Parte grupo = new Grupo(nome, achadas);
        raizes.add(grupo);
        return grupo;
    }

    private Parte achar(String nome, List<String> pessoas) {
        Parte grupo = comEsteNome(nome);
        if (grupo != null) {
            if (raizes.contains(grupo)) return grupo;
            throw new IllegalArgumentException(nome + " já está em outro grupo");
        }
        int quem = pessoas.indexOf(nome);
        if (quem == -1) throw new IllegalArgumentException("ninguém se chama " + nome);
        for (Parte raiz : raizes) {
            if (raiz.tem(quem)) throw new IllegalArgumentException(nome + " já está em outro grupo");
        }
        return new Um(quem, nome);
    }

    /** O grupo com este nome, em qualquer andar, ou null. */
    private Parte comEsteNome(String nome) {
        for (Parte raiz : raizes) {
            Parte achado = raiz.achar(nome);
            if (achado != null) return achado;
        }
        return null;
    }

    /** A árvore inteira em que a pessoa está. Quem anda sozinho é uma árvore de um. */
    Parte de(int quem, String nome) {
        for (Parte raiz : raizes) if (raiz.tem(quem)) return raiz;
        return new Um(quem, nome);
    }

    void trocar(int quem, Parte outra) { raizes.replaceAll(raiz -> raiz.trocar(quem, outra)); }

    List<Parte> todos() { return Collections.unmodifiableList(raizes); }

    /** Só a lista é nova: as árvores não mudam, e dá para dividir. */
    Esquadroes copia() {
        Esquadroes outra = new Esquadroes();
        outra.raizes.addAll(raizes);
        return outra;
    }
}
