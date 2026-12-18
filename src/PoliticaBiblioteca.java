import java.math.BigDecimal;

public final class PoliticaBiblioteca {
    private final int prazoEmprestimoDias;
    private final int limiteEmprestimosAtivos;
    private final int prazoRetiradaReservaDias;
    private BigDecimal valorDiarioMulta;

    public PoliticaBiblioteca(int prazoEmprestimoDias, int limiteEmprestimosAtivos,
                              int prazoRetiradaReservaDias, BigDecimal valorDiarioMulta) {
        this.prazoEmprestimoDias = prazoEmprestimoDias;
        this.limiteEmprestimosAtivos = limiteEmprestimosAtivos;
        this.prazoRetiradaReservaDias = prazoRetiradaReservaDias;
        setValorDiarioMulta(valorDiarioMulta);
    }

    public int getPrazoEmprestimoDias() { return prazoEmprestimoDias; }
    public int getLimiteEmprestimosAtivos() { return limiteEmprestimosAtivos; }
    public int getPrazoRetiradaReservaDias() { return prazoRetiradaReservaDias; }
    public BigDecimal getValorDiarioMulta() { return valorDiarioMulta; }
    public void setValorDiarioMulta(BigDecimal valor) {
        if (valor == null || valor.signum() < 0) throw new IllegalArgumentException("Valor diario de multa invalido.");
        valorDiarioMulta = valor;
    }
}


