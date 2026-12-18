import java.util.Objects;

public abstract class Pessoa {
    private final String nome;

    protected Pessoa(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome e obrigatorio.");
        }
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }

    protected static String obrigatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " e obrigatorio.");
        }
        return valor;
    }
}


