# Relatorio de rastreabilidade modelo-codigo

Autor: Erick Silva Andrade Moraes  
Disciplina: Projeto de Bloco (PB) - TP2

Neste relatorio, eu, Erick Silva Andrade Moraes, registro as escolhas que fiz durante o desenvolvimento do TP2 e a forma como conferi a correspondencia entre o modelo e o codigo.

## Como eu fiz a conferencia

Depois de montar o diagrama de classes, eu conferi se cada classe aparecia no codigo com a mesma responsabilidade. Usei o mesmo nome no diagrama e nos arquivos Java para deixar essa comparacao mais facil. Eu deixei a classe `BibliotecaService` responsavel por reunir as operacoes principais, enquanto cada entidade cuida do seu proprio estado.

| Elemento do modelo | Implementacao | Responsabilidade comprovada |
|---|---|---|
| `Pessoa` | `src/Pessoa.java` | Superclasse para dados comuns de pessoas. |
| `Membro` e subclasses | `Membro.java`, `Aluno.java`, `Professor.java`, `Funcionario.java` | Heranca e polimorfismo por `getTipo()`; cadastro, historico e pendencias. |
| `Bibliotecario` | `Bibliotecario.java` | Autoriza operacoes administrativas quando ativo. |
| `Livro` | `Livro.java` | Agrega exemplares e fila de reservas vinculada ao titulo. |
| `Exemplar` | `Exemplar.java` | Controla patrimonio, conservacao e disponibilidade. |
| `Emprestimo` | `Emprestimo.java` | Calcula prazo de 14 dias, atraso e encerramento. |
| `Reserva` | `Reserva.java` | Mantem fila cronologica e estados da reserva. |
| `Multa` | `Multa.java` | Armazena dias, valor diario aplicado, valor total e pagamento. |
| `PoliticaBiblioteca` | `PoliticaBiblioteca.java` | Centraliza 14 dias, limite 3 e valor diario configuravel. |
| `BibliotecaService` | `BibliotecaService.java` | Executa os casos de uso e aplica as regras. |
| Enumeracoes | `TipoMembro.java`, `EstadoExemplar.java`, `SituacaoReserva.java`, `SituacaoMulta.java` | Eliminam estados invalidos por texto livre. |
| Excecao de dominio | `RegraNegocioException.java` | Comunica bloqueios previstos pelas regras de negocio. |

## O que eu conferi nos casos de uso

| Caso de uso do TP1 | Operacao no codigo | Regras atendidas |
|---|---|---|
| UC01 - Realizar emprestimo | `BibliotecaService.registrarEmprestimo` | Cadastro valido, limite de 3, multa/atraso pendentes, estado do exemplar e prazo de 14 dias. |
| UC02 - Registrar devolucao | `BibliotecaService.registrarDevolucao` | Encerra o emprestimo, registra data efetiva, calcula multa por dia e encaminha a reserva. |
| UC03 - Realizar reserva | `BibliotecaService.registrarReserva` | Cadastro valido, todos exemplares emprestados, sem duplicidade e fila FIFO. |
| Pagamento de multa | `BibliotecaService.registrarPagamentoMulta` | Pagamento integral e desbloqueio para novos emprestimos. |
| Cadastros e configuracao | Metodos `cadastrar*` e `atualizarValorDiarioMulta` | Acesso validado para bibliotecario/administrador ativo. |

## Decisoes que eu tomei

- Eu criei a classe `PoliticaBiblioteca` para deixar os valores de prazo, limite e multa em um so lugar.
- Eu deixei `Membro` como classe abstrata e criei `Aluno`, `Professor` e `Funcionario`. Assim, o codigo usa heranca e polimorfismo sem mudar as regras atuais.
- Eu usei enumeracoes para os estados do exemplar e da reserva. Isso evita estados escritos de formas diferentes e facilita as validacoes.
- Eu deixei o menu (`Main`) apenas para ler os dados e mostrar mensagens. As regras de negocio ficam no servico e nas entidades.

## Diferencas que encontrei

Eu nao encontrei diferenca estrutural entre o diagrama atualizado e o codigo. No TP1, o prazo de retirada da reserva e o valor diario da multa apareciam como propostas. Neste TP2, eu implementei os dois em `PoliticaBiblioteca` e cada `Multa` guarda o valor diario que foi usado no calculo.


