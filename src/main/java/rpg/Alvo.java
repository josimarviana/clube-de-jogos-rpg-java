package rpg;

/** O que um golpe pode fazer com quem levou e continua de pé. Quem cumpre é a mesa. */
interface Alvo {
    /** O veneno não se soma: quem já está com ele continua como estava. */
    void envenenar(int rodadas);

    /** Perde a próxima vez. */
    void desequilibrar();
}
