public final class Funcionario extends Membro {
    public Funcionario(String nome, String matricula) {
        super(nome, matricula);
    }

    @Override
    public TipoMembro getTipo() {
        return TipoMembro.FUNCIONARIO;
    }
}


