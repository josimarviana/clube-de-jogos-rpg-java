package rpg;

/** O jeito de alguém decidir a vez. Cada um olha a mesa e devolve um plano; trocar de jeito é trocar de objeto. */
interface Jeito {
    Plano decidir(Olhar olhar);
}
