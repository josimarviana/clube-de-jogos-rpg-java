package rpg;

/** O que os heróis têm em comum. */
abstract class Heroi extends Tipo {
    @Override boolean heroi() { return true; }

    @Override int passo() { return 2; }
}
