# MediClinic — Padrões Comportamentais (GoF)

Aplicação de padrões comportamentais do GoF no **MediClinic**, um pseudo-sistema de clínica médica em Java.
Cada integrante implementou um padrão para resolver um problema de organização do código, mantendo a
estrutura original do projeto (`controller → service → model/view`).

Repositório-base: [viniciusjlc/projeto-padroes-comportamentais](https://github.com/viniciusjlc/projeto-padroes-comportamentais)

## Grupo

**Grupo:** 06

**Repositório coletivo:** https://github.com/brunomaltabarros/mediclinic-padroes-grupo-06

| Integrante | GitHub | Padrão | Ponto de partida no código | Relatório |
|---|---|---|---|---|
| Bruno Malta Barros | [brunomaltabarros](https://github.com/brunomaltabarros) | Chain of Responsibility | `EncaminhamentoService` | [relatório](docs/relatorios/relatorio-bruno-chain-of-responsibility.md) |
| Luis _(sobrenome)_ | [LuisGuilherme1127](https://github.com/LuisGuilherme1127) | Iterator | `FilaService` | _(a adicionar)_ |
| Yuri De Marco | [YuriDeMarco](https://github.com/YuriDeMarco) | Mediator | `ComunicacaoService` | [relatório](docs/relatorios/relatorio-yuri-mediator.md) |
| Italo Guilherme Cardoso Barbosa | https://github.com/ItaloCard02 | Command | `AtendimentoService` | _(a adicionar)_ |

### Análise cruzada (Parte 3 dos relatórios)

Cada integrante analisa o padrão de um colega, em ciclo, para que os quatro padrões sejam analisados:

| Integrante | Padrão analisado | Implementado por |
|---|---|---|
| Bruno | Command | Italo |
| Italo | Mediator | Yuri |
| Yuri | Iterator | Luis |
| Luis | Chain of Responsibility | Bruno |

## Pré-requisitos

- **JDK 21 ou superior** (o projeto IntelliJ está configurado com JDK 22, que também funciona).
- **Maven 3.9+**. Os testes usam JUnit 5, baixado automaticamente pelo Maven.
- **IntelliJ IDEA**: abra a pasta do projeto e, quando aparecer o aviso, clique em **Load Maven Project**.
  Assim a pasta `test/` é reconhecida e os testes podem ser executados pela IDE.

## Como executar

Demonstração completa (executa a seção de cada padrão em sequência):

```bash
mvn compile exec:java
```

Pelo IntelliJ: executar a classe `br.edu.clinica.main.ClinicaMain`.

## Como testar

Todos os testes do projeto:

```bash
mvn test
```

O console exibe a árvore de testes com nomes descritivos (`@DisplayName`). O teste
`ClinicaMainTest` garante que a demonstração completa continua funcionando depois das alterações de
todos os integrantes.

Para executar apenas os testes de um padrão, use o filtro indicado na seção de cada um. As aspas
fazem o comando funcionar no bash, no CMD e no PowerShell.

## Estrutura do projeto

```
pom.xml                         build Maven (aponta para src/ e test/, sem mover arquivos)
src/br/edu/clinica/
├── main/ClinicaMain.java       demonstração de todos os padrões
├── controller/                 chamam os services e organizam a demonstração
├── service/                    regras de negócio (um service por padrão)
│   └── encaminhamento/         Chain of Responsibility
├── model/                      entidades e objetos de valor
└── view/ConsoleView.java
test/br/edu/clinica/            testes automatizados (JUnit 5), espelhando os pacotes de src/
docs/relatorios/                relatórios individuais
```

---

## Padrões implementados

### Chain of Responsibility — Bruno Malta Barros

**Problema.** O `EncaminhamentoService` original tinha apenas um `println` e um `TODO`. Para decidir o
destino de um paciente (triagem, pronto-socorro, especialista ou clínico geral), a evolução natural seria
um único método com uma sequência de `if/else`, acoplado a todos os setores e que precisaria ser editado
a cada nova regra.

**Solução.** A decisão foi distribuída em uma cadeia de handlers. Cada elo verifica se a solicitação é
responsabilidade dele; se não for, a repassa ao próximo:

```
Triagem → Emergência → Especialista → Clínico Geral
```

| Elo | Trata quando… | Destino |
|---|---|---|
| `TriagemHandler` | o paciente ainda não tem classificação de risco | Triagem de Enfermagem |
| `EmergenciaHandler` | risco VERMELHO ou LARANJA | Pronto-Socorro |
| `EspecialistaHandler` | há indicação de uma especialidade disponível na unidade | Ambulatório da especialidade |
| `ClinicoGeralHandler` | risco AMARELO, VERDE ou AZUL (inclusive especialidade indisponível) | Clínico Geral |

```mermaid
classDiagram
    direction LR
    class EncaminhamentoService {
        -EncaminhamentoHandler cadeia
        +cadeiaPadrao()$ EncaminhamentoHandler
        +encaminhar(SolicitacaoEncaminhamento) Encaminhamento
        +encaminhar(Paciente) Encaminhamento
    }
    class EncaminhamentoHandler {
        <<abstract>>
        -EncaminhamentoHandler proximo
        +setProximo(EncaminhamentoHandler) EncaminhamentoHandler
        +encadear(primeiro, demais...)$ EncaminhamentoHandler
        +encaminhar(SolicitacaoEncaminhamento) Encaminhamento
        #nome()* String
        #podeTratar(SolicitacaoEncaminhamento)* boolean
        #destino(SolicitacaoEncaminhamento)* String
        #motivo(SolicitacaoEncaminhamento)* String
    }
    EncaminhamentoService --> EncaminhamentoHandler : primeiro elo
    EncaminhamentoHandler --> EncaminhamentoHandler : proximo
    EncaminhamentoHandler <|-- TriagemHandler
    EncaminhamentoHandler <|-- EmergenciaHandler
    EncaminhamentoHandler <|-- EspecialistaHandler
    EncaminhamentoHandler <|-- ClinicoGeralHandler
```

**Classes criadas e modificadas**

| Arquivo | Situação | Papel |
|---|---|---|
| `src/br/edu/clinica/service/encaminhamento/EncaminhamentoHandler.java` | criado | Handler abstrato: guarda o próximo elo e faz o repasse |
| `src/br/edu/clinica/service/encaminhamento/TriagemHandler.java` | criado | ConcreteHandler |
| `src/br/edu/clinica/service/encaminhamento/EmergenciaHandler.java` | criado | ConcreteHandler |
| `src/br/edu/clinica/service/encaminhamento/EspecialistaHandler.java` | criado | ConcreteHandler |
| `src/br/edu/clinica/service/encaminhamento/ClinicoGeralHandler.java` | criado | ConcreteHandler |
| `src/br/edu/clinica/model/SolicitacaoEncaminhamento.java` | criado | Requisição que percorre a cadeia |
| `src/br/edu/clinica/model/Encaminhamento.java` | criado | Resultado (destino, motivo e trilha percorrida) |
| `src/br/edu/clinica/model/ClassificacaoRisco.java` | criado | Classificação de risco (Protocolo de Manchester) |
| `src/br/edu/clinica/service/EncaminhamentoService.java` | modificado | Client: monta a cadeia e envia a solicitação ao 1º elo |
| `src/br/edu/clinica/controller/AtendimentoController.java` | modificado (só `encaminharPaciente()`) | Demonstra cinco cenários |
| `test/br/edu/clinica/service/encaminhamento/CadeiaEncaminhamentoTest.java` | criado | Testes da cadeia |
| `test/br/edu/clinica/service/EncaminhamentoServiceTest.java` | criado | Testes do service |

**Como verificar**

```bash
mvn test "-Dtest=*Encaminhamento*"
```

Resultado esperado: 16 testes aprovados. Na demonstração (`mvn compile exec:java`), a seção
**Chain of Responsibility — Encaminhamento** mostra o percurso de cada paciente pela cadeia:

| Paciente | Situação | Percurso | Destino |
|---|---|---|---|
| Bruno | sem classificação de risco | Triagem | Triagem de Enfermagem |
| Fernanda | VERMELHO + indicação de Cardiologia | Triagem → Emergência | Pronto-Socorro |
| Gabriel | VERDE + Ortopedia | … → Especialista | Ambulatório de Ortopedia |
| Helena | AMARELO, sem especialidade | … → Clínico Geral | Clínico Geral |
| João | AZUL + Dermatologia (indisponível) | … → Clínico Geral | Clínico Geral |

---

### Iterator — Luís Guilherme Aragão de Albuquerque

**Problema.** `FilaService` armazenava os pacientes em uma lista própria e também era responsável por percorrê-la e imprimir cada elemento. O iterador de `List` ficava restrito ao método de listagem, sem um agregado de fila que encapsulasse a navegação.

**Justificativa.** O Iterator separa o acesso sequencial à fila de sua representação interna. A ordem de inserção é preservada (FIFO); não são introduzidas prioridades ou regras de triagem, que não existem no modelo atual.

**Classes envolvidas**

| Arquivo | Papel |
|---|---|
| `src/br/edu/clinica/service/fila/FilaPacientes.java` | Aggregate concreto: encapsula pacientes, rejeita `null` e cria iteradores. |
| `src/br/edu/clinica/service/fila/FilaPacientesIterator.java` | ConcreteIterator: percorre uma fotografia da fila sem remover elementos. |
| `src/br/edu/clinica/service/FilaService.java` | Client: delega armazenamento e percorre a fila por `Iterator<Paciente>`, mantendo a saída existente. |
| `test/br/edu/clinica/service/fila/FilaPacientesIteratorTest.java` | Testes do agregado e do iterador. |
| `test/br/edu/clinica/service/FilaServiceTest.java` | Testes de integração e preservação da saída. |

**Participantes GoF.** Iterator: `java.util.Iterator<Paciente>`; ConcreteIterator: `FilaPacientesIterator`; Aggregate: `java.lang.Iterable<Paciente>`; ConcreteAggregate: `FilaPacientes`; Client: `FilaService`.

Cada chamada a `iterator()` cria uma instância independente e uma fotografia estrutural da fila naquele momento. Assim, inclusões posteriores aparecem em iteradores novos e não alteram um percurso já iniciado. A fotografia exige uma cópia O(n) por iterador em memória e tempo; a travessia é O(n). A fila continua armazenada até que outras operações de negócio, fora do escopo deste padrão, venham a removê-la.

**Como verificar**

```bash
mvn test "-Dtest=FilaServiceTest,FilaPacientesIteratorTest"
mvn test
```

---

### Mediator — Yuri De Marco

**Problema.** O `ComunicacaoService` original tinha só um `printf("de -> para")` e um `TODO`: não existiam
setores de verdade. Se cada setor (Recepção, Laboratório, Farmácia) passasse a chamar os outros
diretamente, todos ficariam acoplados entre si, e cada novo setor ou regra de coordenação obrigaria a
editar vários setores.

**Solução.** Os setores conhecem apenas o mediador. O `CentralClinicaMediator` guarda os setores
registrados, entrega as mensagens e concentra as regras de coordenação. Exemplo: quando o Laboratório
avisa a Farmácia, o mediador também informa a Recepção, sem que nenhum setor saiba dessa regra.

```
Setor remetente ──> CentralClinicaMediator ──> Setor destinatário
                          │
                          └──> regras de coordenação (ex.: avisar a Recepção)
```

| Papel no padrão | Classe |
|---|---|
| Mediator | `ClinicaMediator` (interface) |
| ConcreteMediator | `CentralClinicaMediator` |
| Colleague | `Setor` (abstrata) |
| ConcreteColleague | `Recepcao`, `Laboratorio`, `Farmacia` |
| Client | `ComunicacaoService` |

**Classes criadas e modificadas**

| Arquivo | Situação | Papel |
|---|---|---|
| `src/br/edu/clinica/service/comunicacao/ClinicaMediator.java` | criado | Interface do mediador |
| `src/br/edu/clinica/service/comunicacao/CentralClinicaMediator.java` | criado | Registro, entrega, aviso geral e regra Lab → Farmácia avisa Recepção |
| `src/br/edu/clinica/service/comunicacao/Setor.java` | criado | Colleague abstrato: envia e recebe só pelo mediador |
| `src/br/edu/clinica/service/comunicacao/Recepcao.java` | criado | ConcreteColleague |
| `src/br/edu/clinica/service/comunicacao/Laboratorio.java` | criado | ConcreteColleague |
| `src/br/edu/clinica/service/comunicacao/Farmacia.java` | criado | ConcreteColleague |
| `src/br/edu/clinica/service/ComunicacaoService.java` | modificado | Client: registra os setores; assinatura `enviar(de, para, msg)` mantida |
| `src/br/edu/clinica/controller/NotificacaoController.java` | modificado (só `comunicarEntreSetores()`) | Demonstra também o aviso para todos os setores |
| `test/br/edu/clinica/service/comunicacao/MediatorComunicacaoTest.java` | criado | Testes do padrão |

**Como verificar**

```bash
mvn test "-Dtest=*Mediator*"
```

Resultado esperado: 8 testes aprovados. Na demonstração (`mvn compile exec:java`), a seção
**Mediator — Comunicação entre setores** mostra cada mensagem passando pelo mediador, o aviso automático
à Recepção e o aviso geral da Recepção para os demais setores.

---

### Command — Italo _(a preencher pelo responsável)_

**Problema.** _(descrever)_ — ponto de partida: `AtendimentoService`.

**Classes criadas e modificadas:** _(listar)_

**Como verificar**

```bash
mvn test "-Dtest=<padrão dos testes do Command>"
```

---

## Convenções do grupo

Para que os quatro padrões convivam no mesmo repositório sem conflitos:

1. **Um subpacote por padrão** em `src/br/edu/clinica/service/<tema>/` (ex.: `service/encaminhamento/`).
   Não mover nem renomear arquivos existentes de `src/`.
2. **Testes em `test/`**, espelhando o pacote da classe testada, com `@DisplayName` descritivo.
   Use nomes de classe que permitam filtrar o padrão com `-Dtest=...`.
3. **`AtendimentoController` é compartilhado** por Command, Chain of Responsibility e Iterator:
   altere apenas o método ligado ao seu padrão.
4. **Identifique o responsável** no Javadoc das classes criadas ou modificadas.
5. **Rode `mvn test` antes de enviar** suas alterações. O `ClinicaMainTest` falha se alguma seção da
   demonstração deixar de executar.
6. Preencha a sua seção neste README: problema, classes criadas/modificadas e comando de verificação.
