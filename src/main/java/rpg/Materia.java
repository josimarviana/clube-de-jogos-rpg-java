package rpg;

/** Do que alguém é feito. Quem visita uma matéria é mandado ao método dela. */
enum Materia {
    COMUM { @Override <R> R aceita(Visitante<R> v) { return v.comum(); } },
    OSSO { @Override <R> R aceita(Visitante<R> v) { return v.osso(); } },
    PEDRA { @Override <R> R aceita(Visitante<R> v) { return v.pedra(); } },
    FERRO { @Override <R> R aceita(Visitante<R> v) { return v.ferro(); } },
    FOGO { @Override <R> R aceita(Visitante<R> v) { return v.fogo(); } },
    GELO { @Override <R> R aceita(Visitante<R> v) { return v.gelo(); } };

    abstract <R> R aceita(Visitante<R> v);
}
