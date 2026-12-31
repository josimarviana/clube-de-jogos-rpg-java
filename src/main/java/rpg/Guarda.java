package rpg;

/** Cuida de um posto: vai em quem chegar perto dele. Sem ninguém por ali, volta para o posto e não persegue. */
record Guarda(Casa posto) implements Jeito {
    static final int PERTO = 2;

    @Override public Plano decidir(Olhar olhar) {
        Olhar.Visto intruso = null;
        for (Olhar.Visto v : olhar.adversarios()) {
            if (v.casa().ate(posto) > PERTO) continue;
            if (intruso == null || v.casa().ate(olhar.eu()) < intruso.casa().ate(olhar.eu())) intruso = v;
        }
        return intruso == null ? Plano.ir(posto) : Plano.atacar(intruso);
    }
}
