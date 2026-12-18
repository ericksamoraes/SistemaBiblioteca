public final class Professor extends Membro {
    public Professor(String nome, String matricula) {
        super(nome, matricula);
    }

    @Override
    public TipoMembro getTipo() {
        return TipoMembro.PROFESSOR;
    }
}


