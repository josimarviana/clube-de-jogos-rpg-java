package rpg;

/** O que um golpe pode fazer com quem levou e continua de pé. Quem cumpre é a mesa. */
interface Alvo {
    /** O veneno não se soma: quem já está com ele continua como estava. */
    void envenenar(int rodadas);

    /** Perde a próxima vez. */
    void desequilibrar();

    /** Uma casa para trás, se ela existe, está livre e quem levou sai do lugar. */
    void empurrar();

    /** Uma casa para perto de quem laçou, nas mesmas condições. */
    void puxar();
}
