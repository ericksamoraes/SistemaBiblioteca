public final class Bibliotecario extends Pessoa {
    private final String codigoFuncionario;
    private boolean ativo = true;

    public Bibliotecario(String nome, String codigoFuncionario) {
        super(nome);
        this.codigoFuncionario = obrigatorio(codigoFuncionario, "O codigo do bibliotecario");
    }

    public String getCodigoFuncionario() {
        return codigoFuncionario;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }
}


