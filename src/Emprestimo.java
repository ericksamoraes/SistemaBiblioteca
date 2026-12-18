import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

public final class Emprestimo {
    private final String id = UUID.randomUUID().toString();
    private final Exemplar exemplar;
    private final Membro membro;
    private final LocalDate dataRetirada;
    private final LocalDate dataPrevistaDevolucao;
    private LocalDate dataEfetivaDevolucao;

    public Emprestimo(Exemplar exemplar, Membro membro, LocalDate dataRetirada, int prazoDias) {
        if (exemplar == null || membro == null || dataRetirada == null) {
            throw new IllegalArgumentException("Exemplar, membro e data de retirada sao obrigatorios.");
        }
        this.exemplar = exemplar;
        this.membro = membro;
        this.dataRetirada = dataRetirada;
        this.dataPrevistaDevolucao = dataRetirada.plusDays(prazoDias);
    }

    public String getId() { return id; }
    public Exemplar getExemplar() { return exemplar; }
    public Membro getMembro() { return membro; }
    public LocalDate getDataRetirada() { return dataRetirada; }
    public LocalDate getDataPrevistaDevolucao() { return dataPrevistaDevolucao; }
    public LocalDate getDataEfetivaDevolucao() { return dataEfetivaDevolucao; }
    public boolean isAtivo() { return dataEfetivaDevolucao == null; }
    public boolean isEmAtraso(LocalDate referencia) { return isAtivo() && referencia.isAfter(dataPrevistaDevolucao); }
    public long calcularDiasAtraso(LocalDate devolucao) {
        return devolucao.isAfter(dataPrevistaDevolucao)
                ? ChronoUnit.DAYS.between(dataPrevistaDevolucao, devolucao) : 0;
    }
    public void encerrar(LocalDate dataDevolucao) {
        if (!isAtivo()) throw new RegraNegocioException("O emprestimo ja foi encerrado.");
        if (dataDevolucao.isBefore(dataRetirada)) throw new IllegalArgumentException("A devolucao nao pode ser anterior a retirada.");
        dataEfetivaDevolucao = dataDevolucao;
    }
}


