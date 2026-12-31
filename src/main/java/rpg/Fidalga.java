package rpg;

/** A Mariana. Está do lado dos heróis e não briga: ninguém a ataca, e ela não ataca ninguém. */
class Fidalga extends Guardiao {
    Fidalga(Ficha ficha) { super(ficha); }

    @Override boolean heroi() { return true; }

    @Override boolean briga() { return false; }
}
