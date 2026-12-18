import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Fachada da aplicacao: centraliza os casos de uso e as regras de negocio. */
public final class BibliotecaService {
    private final Map<String, Livro> livrosPorIsbn = new HashMap<>();
    private final Map<String, Exemplar> exemplaresPorPatrimonio = new HashMap<>();
    private final Map<String, Membro> membrosPorMatricula = new HashMap<>();
    private final List<Emprestimo> emprestimos = new ArrayList<>();
    private final List<Multa> multas = new ArrayList<>();
    private final PoliticaBiblioteca politica;

    public BibliotecaService(PoliticaBiblioteca politica) {
        if (politica == null) throw new IllegalArgumentException("A politica da biblioteca e obrigatoria.");
        this.politica = politica;
    }

    private void validarAdministrador(Bibliotecario bibliotecario) {
        if (bibliotecario == null || !bibliotecario.isAtivo()) {
            throw new RegraNegocioException("Operacao permitida somente a bibliotecario/administrador ativo.");
        }
    }

    public void cadastrarLivro(Bibliotecario bibliotecario, Livro livro) {
        validarAdministrador(bibliotecario);
        if (livrosPorIsbn.putIfAbsent(livro.getIsbn(), livro) != null) {
            throw new RegraNegocioException("Ja existe livro com este ISBN.");
        }
    }

    public void cadastrarExemplar(Bibliotecario bibliotecario, String isbn, String patrimonio, EstadoExemplar estado) {
        validarAdministrador(bibliotecario);
        Livro livro = buscarLivro(isbn);
        if (exemplaresPorPatrimonio.containsKey(patrimonio)) {
            throw new RegraNegocioException("Ja existe exemplar com este codigo patrimonial.");
        }
        Exemplar exemplar = new Exemplar(patrimonio, livro, estado);
        exemplaresPorPatrimonio.put(patrimonio, exemplar);
        livro.adicionarExemplar(exemplar);
    }

    public void cadastrarMembro(Bibliotecario bibliotecario, Membro membro) {
        validarAdministrador(bibliotecario);
        if (membrosPorMatricula.putIfAbsent(membro.getMatricula(), membro) != null) {
            throw new RegraNegocioException("Ja existe membro com esta matricula.");
        }
    }

    public Emprestimo registrarEmprestimo(Bibliotecario bibliotecario, String matricula, String patrimonio, LocalDate dataRetirada) {
        validarAdministrador(bibliotecario);
        Membro membro = buscarMembro(matricula);
        Exemplar exemplar = buscarExemplar(patrimonio);
        membro.validarElegibilidadeParaEmprestimo(dataRetirada, politica.getLimiteEmprestimosAtivos());

        Optional<Reserva> reservaDoMembro = exemplar.getLivro().getReservaAtivaDo(membro);
        if (exemplar.getEstado() == EstadoExemplar.RESERVADO
                && reservaDoMembro.filter(r -> r.getSituacao() == SituacaoReserva.DISPONIVEL_PARA_RETIRADA).isEmpty()) {
            throw new RegraNegocioException("Exemplar reservado para outro membro.");
        }
        if (!exemplar.estaDisponivelParaEmprestimo()) {
            throw new RegraNegocioException("Emprestimo negado: exemplar indisponivel ou danificado.");
        }

        Emprestimo emprestimo = new Emprestimo(exemplar, membro, dataRetirada, politica.getPrazoEmprestimoDias());
        exemplar.emprestar();
        reservaDoMembro.ifPresent(Reserva::atender);
        emprestimos.add(emprestimo);
        membro.adicionarEmprestimo(emprestimo);
        return emprestimo;
    }

    public Optional<Multa> registrarDevolucao(Bibliotecario bibliotecario, String patrimonio, LocalDate dataDevolucao,
                                               EstadoExemplar condicaoAposInspecao) {
        validarAdministrador(bibliotecario);
        Emprestimo emprestimo = emprestimos.stream()
                .filter(Emprestimo::isAtivo)
                .filter(e -> e.getExemplar().getCodigoPatrimonio().equals(patrimonio))
                .findFirst()
                .orElseThrow(() -> new RegraNegocioException("Nao ha emprestimo ativo para este exemplar."));
        emprestimo.encerrar(dataDevolucao);
        Exemplar exemplar = emprestimo.getExemplar();
        exemplar.receberDevolucao(condicaoAposInspecao);

        Multa multaCriada = null;
        long diasAtraso = emprestimo.calcularDiasAtraso(dataDevolucao);
        if (diasAtraso > 0) {
            multaCriada = new Multa(emprestimo.getMembro(), emprestimo, diasAtraso, politica.getValorDiarioMulta());
            multas.add(multaCriada);
            emprestimo.getMembro().adicionarMulta(multaCriada);
        }
        encaminharReservaSeExistir(exemplar, dataDevolucao);
        return Optional.ofNullable(multaCriada);
    }

    public Reserva registrarReserva(String matricula, String isbn, LocalDate dataReserva) {
        Membro membro = buscarMembro(matricula);
        Livro livro = buscarLivro(isbn);
        if (!membro.isCadastroValido()) {
            throw new RegraNegocioException("Reserva negada: cadastro do membro invalido.");
        }
        if (!livro.possuiTodosExemplaresEmprestados()) {
            throw new RegraNegocioException("Reserva negada: ela so e permitida quando todos os exemplares estao emprestados.");
        }
        if (livro.possuiReservaAtivaDo(membro)) {
            throw new RegraNegocioException("Reserva negada: o membro ja possui reserva ativa para este livro.");
        }
        Reserva reserva = new Reserva(livro, membro, dataReserva);
        livro.adicionarReserva(reserva);
        return reserva;
    }

    private void encaminharReservaSeExistir(Exemplar exemplar, LocalDate dataReferencia) {
        if (exemplar.getEstado() != EstadoExemplar.DISPONIVEL) return;
        exemplar.getLivro().proximaReservaElegivel().ifPresent(reserva -> {
            reserva.disponibilizarParaRetirada(dataReferencia.plusDays(politica.getPrazoRetiradaReservaDias()));
            exemplar.separarParaReserva();
        });
    }

    public void registrarPagamentoMulta(Bibliotecario bibliotecario, Membro membro, int indiceMulta, LocalDate dataPagamento) {
        validarAdministrador(bibliotecario);
        List<Multa> pendentes = membro.getMultas().stream().filter(Multa::isPendente).toList();
        if (indiceMulta < 1 || indiceMulta > pendentes.size()) {
            throw new RegraNegocioException("Indice de multa pendente invalido.");
        }
        pendentes.get(indiceMulta - 1).registrarPagamento(dataPagamento);
    }

    public void atualizarValorDiarioMulta(Bibliotecario bibliotecario, BigDecimal novoValor) {
        validarAdministrador(bibliotecario);
        politica.setValorDiarioMulta(novoValor);
    }

    public Livro buscarLivro(String isbn) {
        Livro livro = livrosPorIsbn.get(isbn);
        if (livro == null) throw new RegraNegocioException("Livro nao encontrado.");
        return livro;
    }

    public Membro buscarMembro(String matricula) {
        Membro membro = membrosPorMatricula.get(matricula);
        if (membro == null) throw new RegraNegocioException("Membro nao encontrado.");
        return membro;
    }

    public Exemplar buscarExemplar(String patrimonio) {
        Exemplar exemplar = exemplaresPorPatrimonio.get(patrimonio);
        if (exemplar == null) throw new RegraNegocioException("Exemplar nao encontrado.");
        return exemplar;
    }

    public Collection<Livro> getLivros() { return livrosPorIsbn.values().stream().sorted(Comparator.comparing(Livro::getTitulo)).toList(); }
    public List<Emprestimo> getEmprestimosAtivos() { return emprestimos.stream().filter(Emprestimo::isAtivo).toList(); }
    public PoliticaBiblioteca getPolitica() { return politica; }
}


