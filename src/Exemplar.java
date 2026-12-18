public final class Exemplar {
    private final String codigoPatrimonio;
    private final Livro livro;
    private EstadoExemplar estado;

    public Exemplar(String codigoPatrimonio, Livro livro, EstadoExemplar estadoInicial) {
        this.codigoPatrimonio = Pessoa.obrigatorio(codigoPatrimonio, "O codigo patrimonial");
        if (livro == null || estadoInicial == null) {
            throw new IllegalArgumentException("Livro e estado inicial sao obrigatorios.");
        }
        this.livro = livro;
        this.estado = estadoInicial;
    }

    public String getCodigoPatrimonio() { return codigoPatrimonio; }
    public Livro getLivro() { return livro; }
    public EstadoExemplar getEstado() { return estado; }

    public boolean estaDisponivelParaEmprestimo() {
        return estado == EstadoExemplar.DISPONIVEL || estado == EstadoExemplar.RESERVADO;
    }

    public void emprestar() {
        if (!estaDisponivelParaEmprestimo()) {
            throw new RegraNegocioException("Exemplar indisponivel ou sem condicoes de uso.");
        }
        estado = EstadoExemplar.EMPRESTADO;
    }

    public void receberDevolucao(EstadoExemplar condicaoAposInspecao) {
        if (condicaoAposInspecao == EstadoExemplar.EMPRESTADO || condicaoAposInspecao == EstadoExemplar.RESERVADO) {
            throw new IllegalArgumentException("A inspecao deve resultar em DISPONIVEL, DANIFICADO ou INDISPONIVEL.");
        }
        estado = condicaoAposInspecao;
    }

    public void separarParaReserva() {
        if (estado != EstadoExemplar.DISPONIVEL) {
            throw new RegraNegocioException("Somente exemplar disponivel pode ser reservado para retirada.");
        }
        estado = EstadoExemplar.RESERVADO;
    }

    public void atualizarEstado(EstadoExemplar novoEstado) {
        if (novoEstado == null) throw new IllegalArgumentException("O estado e obrigatorio.");
        estado = novoEstado;
    }
}


