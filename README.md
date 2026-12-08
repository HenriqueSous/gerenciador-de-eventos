### SISTEMA DE GERENCIAMENTO DE EVENTOS
Discentes (Grupo E1 e Grupo E2):

Hamilton Santos Pessoa Junior

Henrique Sousa Oliveira

Iury Leal Brito

Joao Pedro Santana Nunes

William de Jesus Fernandes

## Como executar os testes

Use o JDK 26 e o Maven 3.9 ou superior. Confira o JDK usado pelo Maven com `mvn --version`. Na raiz do projeto, execute no PowerShell:

```powershell
mvn test
```

Para executar apenas os testes do serviço:

```powershell
mvn "-Dtest=GerenciadorServiceTest" test
```

Em caso de falha, o Maven informa a classe e o método. Os relatórios ficam em `target/surefire-reports`. No IntelliJ, abra o `pom.xml` como projeto Maven.
