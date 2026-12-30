package rpg;

/** Só toma dano de magia. Não ataca: era defeito, e a mestre pôs na campanha. Ele segura a coluna (aula 15). */
class Esqueleto extends Guardiao {
    Esqueleto(Ficha ficha) { super(ficha); }

    @Override int sofre(Golpe golpe, int dano) {
        return golpe.arma().equals("magia") ? dano : 0;
    }
}
