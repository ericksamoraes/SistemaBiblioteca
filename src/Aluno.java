public final class Aluno extends Membro {
    public Aluno(String nome, String matricula) {
        super(nome, matricula);
    }

    @Override
    public TipoMembro getTipo() {
        return TipoMembro.ALUNO;
    }
}


