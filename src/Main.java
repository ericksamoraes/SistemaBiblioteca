import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/** Interface de console da primeira versao standalone. */
public final class Main {
    private static final Scanner ENTRADA = new Scanner(System.in);
    private static final Bibliotecario ADMIN = new Bibliotecario("Carla Bibliotecaria", "B-001");
    private static final BibliotecaService BIBLIOTECA = new BibliotecaService(
            new PoliticaBiblioteca(14, 3, 2, new BigDecimal("2.00")));

    public static void main(String[] args) {
        carregarDadosIniciais();
        System.out.println("=== SISTEMA DE GESTAO DE BIBLIOTECA UNIVERSITARIA ===");
        System.out.println("Dados de teste: M001, M002, M003 | ISBN 978-85-01-00001-1 | E001, E002");
        int opcao;
        do {
            exibirMenu();
            opcao = lerInteiro("Opcao: ");
            try {
                executarOpcao(opcao);
            } catch (RegraNegocioException | IllegalArgumentException | DateTimeParseException e) {
                System.out.println("Operacao nao concluida: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Erro inesperado. Verifique os dados informados.");
            }
        } while (opcao != 0);
        ENTRADA.close();
    }

    private static void exibirMenu() {
        System.out.println("\n1-Listar acervo  2-Emprestar  3-Devolver  4-Reservar  5-Consultar membro");
        System.out.println("6-Executar demonstracao  7-Pagar multa  0-Sair");
    }

    private static void executarOpcao(int opcao) {
        switch (opcao) {
            case 1 -> listarAcervo();
            case 2 -> emprestar();
            case 3 -> devolver();
            case 4 -> reservar();
            case 5 -> consultarMembro();
            case 6 -> demonstrarCenarios();
            case 7 -> pagarMulta();
            case 0 -> System.out.println("Encerrando o sistema.");
            default -> System.out.println("Opcao invalida.");
        }
    }

    private static void listarAcervo() {
        BIBLIOTECA.getLivros().forEach(livro -> {
            System.out.println("\n" + livro);
            livro.getExemplares().forEach(e -> System.out.println("  " + e.getCodigoPatrimonio() + " - " + e.getEstado()));
            long reservasAtivas = livro.getReservas().stream().filter(Reserva::isAtiva).count();
            System.out.println("  Reservas ativas: " + reservasAtivas);
        });
    }

    private static void emprestar() {
        String matricula = lerTexto("Matricula: ");
        String patrimonio = lerTexto("Codigo patrimonial: ");
        Emprestimo emprestimo = BIBLIOTECA.registrarEmprestimo(ADMIN, matricula, patrimonio, LocalDate.now());
        System.out.println("Emprestimo registrado. Devolucao prevista: " + emprestimo.getDataPrevistaDevolucao());
    }

    private static void devolver() {
        String patrimonio = lerTexto("Codigo patrimonial: ");
        EstadoExemplar condicao = EstadoExemplar.valueOf(lerTexto("Condicao apos inspecao (DISPONIVEL/DANIFICADO/INDISPONIVEL): ").toUpperCase());
        BIBLIOTECA.registrarDevolucao(ADMIN, patrimonio, LocalDate.now(), condicao)
                .ifPresentOrElse(multa -> System.out.println("Devolucao registrada. Multa: R$ " + multa.getValor()),
                        () -> System.out.println("Devolucao registrada sem multa."));
    }

    private static void reservar() {
        String matricula = lerTexto("Matricula: ");
        String isbn = lerTexto("ISBN: ");
        Reserva reserva = BIBLIOTECA.registrarReserva(matricula, isbn, LocalDate.now());
        System.out.println("Reserva registrada em " + reserva.getDataReserva() + ". Situacao: " + reserva.getSituacao());
    }

    private static void consultarMembro() {
        Membro membro = BIBLIOTECA.buscarMembro(lerTexto("Matricula: "));
        System.out.println(membro + " | cadastro valido: " + membro.isCadastroValido());
        System.out.println("Emprestimos ativos: " + membro.getQuantidadeEmprestimosAtivos());
        if (membro.getMultas().isEmpty()) System.out.println("Nenhuma multa registrada.");
        membro.getMultas().forEach(m -> System.out.println("Multa R$ " + m.getValor() + " - " + m.getSituacao()));
    }

    private static void pagarMulta() {
        Membro membro = BIBLIOTECA.buscarMembro(lerTexto("Matricula: "));
        BIBLIOTECA.registrarPagamentoMulta(ADMIN, membro, lerInteiro("Numero da multa pendente: "), LocalDate.now());
        System.out.println("Pagamento registrado.");
    }

    private static void demonstrarCenarios() {
        LocalDate inicio = LocalDate.of(2026, 10, 1);
        System.out.println("\n--- UC01: emprestimo ---");
        Emprestimo primeiro = BIBLIOTECA.registrarEmprestimo(ADMIN, "M001", "E001", inicio);
        System.out.println("E001 emprestado a M001; prazo " + primeiro.getDataPrevistaDevolucao());

        System.out.println("--- UC02: devolucao com multa ---");
        BIBLIOTECA.registrarDevolucao(ADMIN, "E001", inicio.plusDays(17), EstadoExemplar.DISPONIVEL)
                .ifPresent(multa -> System.out.println("Multa criada por " + multa.getDiasAtraso() + " dias: R$ " + multa.getValor()));
        try {
            BIBLIOTECA.registrarEmprestimo(ADMIN, "M001", "E001", inicio.plusDays(18));
        } catch (RegraNegocioException e) {
            System.out.println("Bloqueio confirmado: " + e.getMessage());
        }
        BIBLIOTECA.registrarPagamentoMulta(ADMIN, BIBLIOTECA.buscarMembro("M001"), 1, inicio.plusDays(18));
        System.out.println("Multa paga; membro liberado.");

        System.out.println("--- UC03: reserva FIFO ---");
        BIBLIOTECA.registrarEmprestimo(ADMIN, "M002", "E001", inicio.plusDays(18));
        BIBLIOTECA.registrarEmprestimo(ADMIN, "M003", "E002", inicio.plusDays(18));
        Reserva reserva = BIBLIOTECA.registrarReserva("M001", "978-85-01-00001-1", inicio.plusDays(19));
        System.out.println("Reserva de M001 criada: " + reserva.getSituacao());
        BIBLIOTECA.registrarDevolucao(ADMIN, "E001", inicio.plusDays(20), EstadoExemplar.DISPONIVEL);
        System.out.println("Apos devolucao, E001 esta " + BIBLIOTECA.buscarExemplar("E001").getEstado()
                + " para M001 ate " + reserva.getDataLimiteRetirada());
    }

    private static void carregarDadosIniciais() {
        Livro livro = new Livro("978-85-01-00001-1", "Engenharia de Software", "Ian Sommerville");
        BIBLIOTECA.cadastrarLivro(ADMIN, livro);
        BIBLIOTECA.cadastrarExemplar(ADMIN, livro.getIsbn(), "E001", EstadoExemplar.DISPONIVEL);
        BIBLIOTECA.cadastrarExemplar(ADMIN, livro.getIsbn(), "E002", EstadoExemplar.DISPONIVEL);
        BIBLIOTECA.cadastrarMembro(ADMIN, new Aluno("Erick Moraes", "M001"));
        BIBLIOTECA.cadastrarMembro(ADMIN, new Professor("Ana Costa", "M002"));
        BIBLIOTECA.cadastrarMembro(ADMIN, new Funcionario("Bruno Lima", "M003"));
    }

    private static String lerTexto(String mensagem) {
        System.out.print(mensagem);
        String valor = ENTRADA.nextLine().trim();
        if (valor.isBlank()) throw new IllegalArgumentException("Campo obrigatorio.");
        return valor;
    }

    private static int lerInteiro(String mensagem) {
        while (true) {
            try { return Integer.parseInt(lerTexto(mensagem)); }
            catch (NumberFormatException e) { System.out.println("Informe um numero inteiro."); }
        }
    }
}

