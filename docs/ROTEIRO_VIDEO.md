# Roteiro de video - ate 5 minutos

## Preparacao (antes de gravar)

Abra o projeto no editor e um PowerShell na raiz. Execute:

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java | ForEach-Object FullName)
java -cp out Main
```

## Fala sugerida

**0:00-0:25 - Apresentacao.** "Sou Erick Silva Andrade Moraes. Este e o TP2 de Projeto de Bloco: um sistema standalone de gestao de biblioteca universitaria. O modelo e composto por livro, exemplar, membro, emprestimo, reserva e multa."

**0:25-1:20 - Modelo.** Abra `docs/Erick_Moraes_PB_TP2.html` no trecho do diagrama de classes. "A classe `Livro` compoe exemplares e reservas. `Membro` e abstrata, com as subclasses aluno, professor e funcionario, demonstrando heranca e polimorfismo. `BibliotecaService` centraliza os casos de uso e `PoliticaBiblioteca` concentra as regras configuraveis."

**1:20-2:10 - Emprestimo.** No terminal, digite `6` para a demonstracao. Quando aparecer UC01, explique: "O servico valida cadastro, limite de tres, multas, atrasos e a condicao do exemplar. Se aprovado, cria um emprestimo com prazo de quatorze dias." Mostre `BibliotecaService.registrarEmprestimo`.

**2:10-3:00 - Devolucao e multa.** Continue a demonstracao. "A devolucao encerra o emprestimo e armazena a data efetiva. Como a devolucao de teste ocorreu tres dias apos o prazo, a multa foi criada com tres vezes o valor diario. A tentativa seguinte e bloqueada ate o pagamento, comprovando o tratamento da regra."

**3:00-3:45 - Reserva.** "Depois que os dois exemplares ficam emprestados, a reserva e permitida. Ao devolver um exemplar em boas condicoes, ele muda para RESERVADO e vai para o primeiro membro elegivel da fila FIFO." Mostre o trecho `registrarReserva` e a mensagem final.

**3:45-4:25 - Diagramas de interacao.** Volte ao documento e mostre um diagrama de sequencia e seu diagrama de comunicacao equivalente. "O de sequencia enfatiza a ordem no tempo; o de comunicacao usa a numeracao das mensagens entre os mesmos objetos."

**4:25-5:00 - Qualidade.** "O programa usa `ArrayList`, `HashMap`, encapsulamento, enumeracoes para estados e `RegraNegocioException` para bloqueios esperados. O relatorio de rastreabilidade liga cada classe UML ao arquivo Java correspondente."


