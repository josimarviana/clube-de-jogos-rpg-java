package rpg;

/** Uma pergunta sobre as matérias. Uma resposta para cada uma, e nenhuma pode faltar. */
interface Visitante<R> {
    R comum();
    R osso();
    R pedra();
    R ferro();
    R fogo();
    R gelo();
}
