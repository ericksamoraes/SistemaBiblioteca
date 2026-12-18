import java.time.LocalDate;
import java.util.UUID;

public final class Reserva {
    private final String id = UUID.randomUUID().toString();
    private final Livro livro;
    private final Membro membro;
    private final LocalDate dataReserva;
    private LocalDate dataLimiteRetirada;
    private SituacaoReserva situacao = SituacaoReserva.PENDENTE;

    public Reserva(Livro livro, Membro membro, LocalDate dataReserva) {
        if (livro == null || membro == null || dataReserva == null) {
            throw new IllegalArgumentException("Livro, membro e data da reserva sao obrigatorios.");
        }
        this.livro = livro;
        this.membro = membro;
        this.dataReserva = dataReserva;
    }

    public String getId() { return id; }
    public Livro getLivro() { return livro; }
    public Membro getMembro() { return membro; }
    public LocalDate getDataReserva() { return dataReserva; }
    public LocalDate getDataLimiteRetirada() { return dataLimiteRetirada; }
    public SituacaoReserva getSituacao() { return situacao; }
    public boolean isAtiva() { return situacao == SituacaoReserva.PENDENTE || situacao == SituacaoReserva.DISPONIVEL_PARA_RETIRADA; }
    public void disponibilizarParaRetirada(LocalDate limite) { situacao = SituacaoReserva.DISPONIVEL_PARA_RETIRADA; dataLimiteRetirada = limite; }
    public void atender() { situacao = SituacaoReserva.ATENDIDA; }
    public void cancelar() { situacao = SituacaoReserva.CANCELADA; }
}


