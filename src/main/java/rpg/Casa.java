package rpg;

/** Uma casa do mapa. */
record Casa(int x, int y) {
    /** Quantos passos há até a outra, sem contar as paredes. */
    int ate(Casa outra) { return Math.abs(x - outra.x) + Math.abs(y - outra.y); }
}
