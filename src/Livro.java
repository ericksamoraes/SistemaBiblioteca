import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public final class Livro {
    private final String isbn;
    private String titulo;
    private String autor;
    private final List<Exemplar> exemplares = new ArrayList<>();
    private final List<Reserva> reservas = new ArrayList<>();

    public Livro(String isbn, String titulo, String autor) {
        this.isbn = Pessoa.obrigatorio(isbn, "O ISBN");
        this.titulo = Pessoa.obrigatorio(titulo, "O titulo");
        this.autor = Pessoa.obrigatorio(autor, "O autor");
    }

    public String getIsbn() { return isbn; }
    public String getTitulo() { return titulo; }
    public String getAutor() { return autor; }
    public void atualizarDados(String titulo, String autor) {
        this.titulo = Pessoa.obrigatorio(titulo, "O titulo");
        this.autor = Pessoa.obrigatorio(autor, "O autor");
    }
    public List<Exemplar> getExemplares() { return Collections.unmodifiableList(exemplares); }
    public List<Reserva> getReservas() { return Collections.unmodifiableList(reservas); }

    void adicionarExemplar(Exemplar exemplar) { exemplares.add(exemplar); }
    void adicionarReserva(Reserva reserva) { reservas.add(reserva); }

    public boolean possuiTodosExemplaresEmprestados() {
        return !exemplares.isEmpty() && exemplares.stream()
                .allMatch(exemplar -> exemplar.getEstado() == EstadoExemplar.EMPRESTADO);
    }

    public boolean possuiReservaAtivaDo(Membro membro) {
        return reservas.stream().anyMatch(r -> r.isAtiva() && r.getMembro().equals(membro));
    }

    public Optional<Reserva> getReservaAtivaDo(Membro membro) {
        return reservas.stream().filter(r -> r.isAtiva() && r.getMembro().equals(membro)).findFirst();
    }

    public Optional<Reserva> proximaReservaElegivel() {
        return reservas.stream()
                .filter(reserva -> reserva.getSituacao() == SituacaoReserva.PENDENTE)
                .filter(reserva -> reserva.getMembro().isCadastroValido())
                .findFirst();
    }

    @Override
    public String toString() {
        return titulo + " - " + autor + " (ISBN " + isbn + ")";
    }
}


