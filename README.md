# Sistema de Gestao de Biblioteca Universitaria - PB TP2

Autor: Erick Silva Andrade Moraes  
Disciplina: Projeto de Bloco (PB) - TP2

## Executar

No PowerShell, a partir da raiz do projeto:

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java | ForEach-Object FullName)
java -cp out Main
```

O programa e standalone e ja inicia com dados de demonstracao. O menu permite listar o acervo, registrar emprestimos, devolucoes, reservas, consultar membros e executar um roteiro automatico de demonstracao.

## Estrutura

- `src/`: implementacao Java orientada a objetos.
- `docs/uml/`: fontes PlantUML dos diagramas solicitados.
- `docs/Erick_Moraes_PB_TP2.html`: documento para exportacao em PDF, com diagramas e rastreabilidade.
- `docs/ROTEIRO_VIDEO.md`: roteiro objetivo para gravacao em ate cinco minutos.


