import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Membro extends Pessoa {
    private final String matricula;
    private boolean cadastroValido;
    private final List<Emprestimo> emprestimos = new ArrayList<>();
    private final List<Multa> multas = new ArrayList<>();

    protected Membro(String nome, String matricula) {
        super(nome);
        this.matricula = obrigatorio(matricula, "A matricula");
        this.cadastroValido = true;
    }

    public abstract TipoMembro getTipo();

    public String getMatricula() {
        return matricula;
    }

    public boolean isCadastroValido() {
        return cadastroValido;
    }

    public void setCadastroValido(boolean cadastroValido) {
        this.cadastroValido = cadastroValido;
    }

    public List<Emprestimo> getEmprestimos() {
        return Collections.unmodifiableList(emprestimos);
    }

    public List<Multa> getMultas() {
        return Collections.unmodifiableList(multas);
    }

    void adicionarEmprestimo(Emprestimo emprestimo) {
        emprestimos.add(emprestimo);
    }

    void adicionarMulta(Multa multa) {
        multas.add(multa);
    }

    public long getQuantidadeEmprestimosAtivos() {
        return emprestimos.stream().filter(Emprestimo::isAtivo).count();
    }

    public boolean possuiMultaPendente() {
        return multas.stream().anyMatch(Multa::isPendente);
    }

    public boolean possuiEmprestimoEmAtraso(LocalDate dataReferencia) {
        return emprestimos.stream().anyMatch(e -> e.isEmAtraso(dataReferencia));
    }

    public void validarElegibilidadeParaEmprestimo(LocalDate dataReferencia, int limite) {
        if (!cadastroValido) {
            throw new RegraNegocioException("Emprestimo negado: cadastro do membro invalido.");
        }
        if (getQuantidadeEmprestimosAtivos() >= limite) {
            throw new RegraNegocioException("Emprestimo negado: limite de " + limite + " emprestimos ativos atingido.");
        }
        if (possuiMultaPendente()) {
            throw new RegraNegocioException("Emprestimo negado: o membro possui multa pendente.");
        }
        if (possuiEmprestimoEmAtraso(dataReferencia)) {
            throw new RegraNegocioException("Emprestimo negado: o membro possui emprestimo em atraso.");
        }
    }

    @Override
    public String toString() {
        return matricula + " - " + getNome() + " (" + getTipo() + ")";
    }
}


