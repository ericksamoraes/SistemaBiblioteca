import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.UUID;

public final class Multa {
    private final String id = UUID.randomUUID().toString();
    private final Membro membro;
    private final Emprestimo emprestimo;
    private final long diasAtraso;
    private final BigDecimal valorDiarioAplicado;
    private final BigDecimal valor;
    private SituacaoMulta situacao = SituacaoMulta.PENDENTE;
    private LocalDate dataPagamento;

    public Multa(Membro membro, Emprestimo emprestimo, long diasAtraso, BigDecimal valorDiarioAplicado) {
        if (diasAtraso <= 0 || valorDiarioAplicado == null || valorDiarioAplicado.signum() < 0) {
            throw new IllegalArgumentException("Dados de multa invalidos.");
        }
        this.membro = membro;
        this.emprestimo = emprestimo;
        this.diasAtraso = diasAtraso;
        this.valorDiarioAplicado = valorDiarioAplicado.setScale(2, RoundingMode.HALF_UP);
        this.valor = this.valorDiarioAplicado.multiply(BigDecimal.valueOf(diasAtraso)).setScale(2, RoundingMode.HALF_UP);
    }

    public Membro getMembro() { return membro; }
    public Emprestimo getEmprestimo() { return emprestimo; }
    public long getDiasAtraso() { return diasAtraso; }
    public BigDecimal getValorDiarioAplicado() { return valorDiarioAplicado; }
    public BigDecimal getValor() { return valor; }
    public SituacaoMulta getSituacao() { return situacao; }
    public boolean isPendente() { return situacao == SituacaoMulta.PENDENTE; }
    public void registrarPagamento(LocalDate data) {
        if (!isPendente()) throw new RegraNegocioException("A multa ja esta paga.");
        situacao = SituacaoMulta.PAGA;
        dataPagamento = data;
    }
}


