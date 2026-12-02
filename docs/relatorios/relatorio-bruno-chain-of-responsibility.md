<div align="center">

**CENTRO UNIVERSITÁRIO CESMAC**<br>
**SISTEMAS DE INFORMAÇÃO**<br>
**PADRÕES DE PROJETO — AV3**

**BRUNO MALTA BARROS**

**RELATÓRIO TÉCNICO INDIVIDUAL**<br>
**MEDICLINIC: CHAIN OF RESPONSIBILITY E COMMAND**

Grupo 06 | Padrão implementado: Chain of Responsibility<br>
Padrão analisado: Command (Italo)

**Maceió — AL**<br>
**2026**

</div>

## 1. Problema identificado

O MediClinic é um projeto Java de demonstração de padrões comportamentais GoF. A contribuição individual descrita neste relatório consiste na aplicação do Chain of Responsibility ao encaminhamento de pacientes, mantendo a integração com o sistema existente. Originalmente, o `EncaminhamentoService` apenas imprimia uma mensagem e indicava, em comentários, o padrão a ser aplicado.

```java
public void encaminhar(Paciente p){
    // PADRÃO SUGERIDO: CHAIN OF RESPONSIBILITY
    // Ideia: TriagemHandler -> ClinicoGeralHandler -> EspecialistaHandler...
    // Cada "Handler" decide se trata ou passa adiante.
    // TODO alunos: criar abstração Handler e cadeia configurável.
    System.out.println("[Service] Encaminhando paciente: " + p);
}
```

<p align="center"><sub>Trecho 1 — EncaminhamentoService.java, versão original.</sub></p>

O encaminhamento envolve regras com prioridade entre si: um paciente sem classificação de risco deve passar pela triagem; casos VERMELHO ou LARANJA seguem ao pronto-socorro, mesmo com indicação de especialista; casos não emergenciais com indicação de uma especialidade oferecida pela unidade vão ao ambulatório; os demais vão ao clínico geral. A implementação direta seria um único método com condicionais encadeadas, que concentraria as regras de todos os setores, exigiria alterar o método a cada novo setor, deixaria a prioridade implícita na ordem dos `if` e impediria testar cada regra isoladamente. Além disso, a classe `Paciente` possui apenas nome e CPF, sem espaço para os dados clínicos que a decisão exige.

## 2. Justificativa

Segundo Gamma et al. (2000), o Chain of Responsibility evita o acoplamento entre o remetente de uma solicitação e o seu receptor, dando a mais de um objeto a oportunidade de tratá-la: os receptores são encadeados e a solicitação percorre a cadeia até que um deles a trate. No encaminhamento há vários candidatos a tratar o caso, e quem o trata é decidido em tempo de execução, a partir dos dados do paciente. O serviço não precisa saber, de antemão, qual setor atenderá.

A ordem da cadeia espelha o fluxo real de atendimento (triagem, emergência, especialista e clínico geral) e torna explícita a prioridade entre as regras. O conjunto de setores pode variar entre unidades sem reescrita de código, e cada regra fica isolada em uma classe pequena. O Strategy foi descartado porque pressupõe que o cliente escolha previamente o algoritmo; o State, porque modela comportamento conforme o estado interno de um objeto, e não a escolha de um receptor entre vários. Uma tabela de destinos (`Map`) atenderia a uma decisão por chave única, mas não a regras que combinam vários atributos e têm precedência entre si.

## 3. Estrutura da solução

A solução foi organizada em um subpacote próprio, para não interferir nos padrões dos demais integrantes. A Tabela 1 identifica os arquivos criados e modificados.

| Pasta | Arquivos | Situação |
|---|---|---|
| `src/br/edu/clinica/service/encaminhamento/` | `EncaminhamentoHandler.java`, `TriagemHandler.java`, `EmergenciaHandler.java`, `EspecialistaHandler.java` e `ClinicoGeralHandler.java` | criados |
| `src/br/edu/clinica/model/` | `SolicitacaoEncaminhamento.java`, `Encaminhamento.java` e `ClassificacaoRisco.java` | criados |
| `src/br/edu/clinica/service/` | `EncaminhamentoService.java` | modificado |
| `src/br/edu/clinica/controller/` | `AtendimentoController.java` | modificado (apenas `encaminharPaciente()`) |
| `test/br/edu/clinica/service/` | `EncaminhamentoServiceTest.java` e, no subpacote `encaminhamento`, `CadeiaEncaminhamentoTest.java` | criados |
| raiz do projeto | `README.md` | modificado (seção do padrão) |

<p align="center"><sub>Tabela 1 — Arquivos criados e modificados.</sub></p>

### 3.1 Participantes e relacionamentos

Handler — `EncaminhamentoHandler`: guarda a referência ao próximo elo e realiza o repasse.

ConcreteHandler — `TriagemHandler`, `EmergenciaHandler`, `EspecialistaHandler` e `ClinicoGeralHandler`: decidem se tratam a solicitação.

Client — `EncaminhamentoService`: monta a cadeia e entrega a solicitação ao primeiro elo.

Request — `SolicitacaoEncaminhamento`: paciente, queixa, classificação de risco e especialidade indicada.

Resultado — `Encaminhamento`: destino, motivo e trilha dos elos visitados.

![Diagrama de classes dos participantes do Chain of Responsibility](img/diagrama-classes.png)

<p align="center"><sub>Figura 1 — Diagrama de classes dos participantes. Elaboração a partir do código.</sub></p>

### 3.2 Trechos relevantes da implementação

```java
public final Encaminhamento encaminhar(SolicitacaoEncaminhamento solicitacao) {
    Objects.requireNonNull(solicitacao, "solicitação é obrigatória");
    return processar(solicitacao, new ArrayList<>());
}

private Encaminhamento processar(SolicitacaoEncaminhamento solicitacao,
                                 List<String> trilha) {
    trilha.add(nome());
    if (podeTratar(solicitacao)) {
        return new Encaminhamento(solicitacao.paciente(),
                destino(solicitacao), motivo(solicitacao), trilha);
    }
    if (proximo != null) {
        return proximo.processar(solicitacao, trilha);
    }
    return Encaminhamento.semDestino(solicitacao.paciente(), trilha);
}
```

<p align="center"><sub>Trecho 2 — EncaminhamentoHandler.java (quebra de linha editorial).</sub></p>

O repasse fica na classe base: o método `encaminhar` é `final` e os elos concretos implementam apenas `nome`, `podeTratar`, `destino` e `motivo`. Assim, nenhum elo precisa lembrar de chamar o sucessor, e um esquecimento não interrompe a cadeia. Quando nenhum elo trata a solicitação, o resultado é explícito ("sem destino"), em vez de o paciente ser perdido.

```java
private static final Set<ClassificacaoRisco> RISCOS_EMERGENCIAIS =
        EnumSet.of(ClassificacaoRisco.VERMELHO, ClassificacaoRisco.LARANJA);

@Override
protected boolean podeTratar(SolicitacaoEncaminhamento solicitacao) {
    return RISCOS_EMERGENCIAIS.contains(solicitacao.risco());
}
```

<p align="center"><sub>Trecho 3 — EmergenciaHandler.java.</sub></p>

Cada elo concentra uma única regra. O `EspecialistaHandler` recebe pelo construtor as especialidades oferecidas pela unidade e repassa o caso quando a especialidade indicada não está entre elas; o `ClinicoGeralHandler` assume apenas os riscos AMARELO, VERDE e AZUL.

```java
public static EncaminhamentoHandler cadeiaPadrao() {
    return EncaminhamentoHandler.encadear(
            new TriagemHandler(),
            new EmergenciaHandler(),
            new EspecialistaHandler(ESPECIALIDADES_DISPONIVEIS),
            new ClinicoGeralHandler());
}
```

<p align="center"><sub>Trecho 4 — EncaminhamentoService.java.</sub></p>

A ordem dos elos, definida em um único lugar, estabelece a prioridade entre as regras. O serviço também aceita outra cadeia pelo construtor, e a assinatura original `encaminhar(Paciente)` foi mantida: ela cria uma solicitação sem classificação de risco, que a cadeia envia à triagem.

## 4. Funcionamento e validação

Na demonstração, a paciente Fernanda, classificada como VERMELHO e com indicação de Cardiologia, é entregue ao primeiro elo. A triagem verifica que ela já foi classificada e não trata o caso; a classe base repassa a solicitação à emergência, que reconhece o risco VERMELHO e devolve o destino Pronto-Socorro. O especialista não chega a ser consultado: a emergência tem prioridade porque vem antes na cadeia. Já o paciente João (AZUL, Dermatologia) percorre os quatro elos, pois a unidade não oferece Dermatologia, e é atendido pelo clínico geral.

![Diagrama de sequência do encaminhamento da paciente Fernanda](img/diagrama-sequencia.png)

<p align="center"><sub>Figura 2 — Sequência do encaminhamento da paciente Fernanda. Elaboração a partir do código.</sub></p>

![Saída da demonstração do Chain of Responsibility](img/demo-chain.png)

<p align="center"><sub>Figura 3 — Saída da demonstração do Chain of Responsibility, 02/12/2026.</sub></p>

Para reproduzir, utilizar Java 21 ou superior e Maven 3.9 ou superior, na raiz do projeto:

```text
mvn clean test
mvn "-Dtest=*Encaminhamento*" test
mvn compile exec:java
```

### 4.1 Evidências dos testes automatizados

As execuções foram feitas sobre a branch `main` do repositório coletivo (commit 4360ac3), já com os quatro padrões do grupo integrados. A execução específica do Chain of Responsibility registrou 16 testes aprovados: 13 da cadeia e 3 do serviço. A suíte geral registrou 42 testes, sem falhas, erros ou testes ignorados.

![Execução específica dos testes do Chain of Responsibility](img/testes-chain.png)

<p align="center"><sub>Figura 4 — Execução específica: 16 testes aprovados.</sub></p>

![Trecho final da execução geral dos testes](img/testes-suite.png)

<p align="center"><sub>Figura 5 — Execução geral (trecho final da saída): 42 testes aprovados.</sub></p>

### 4.2 Cobertura e rastreabilidade

Os testes abrangem cada elo isoladamente (triagem; emergência para VERMELHO e LARANJA; especialista, sem diferenciar maiúsculas; clínico geral para AMARELO, VERDE e AZUL), a prioridade da emergência sobre o especialista, o repasse quando a especialidade é indisponível, a cadeia incompleta que devolve "sem destino", a inserção de um novo elo sem alterar os existentes, o efeito da inversão da ordem dos elos e a rejeição de solicitação nula. Os testes do serviço verificam a delegação a uma cadeia injetada, a manutenção da assinatura original e a saída no console. A trilha registrada em cada `Encaminhamento` permite conferir não só o destino, mas o caminho percorrido, e o `ClinicaMainTest` confirma que a demonstração completa continua executando.

## 5. Avaliação crítica

A solução desacopla o serviço dos setores, isola cada regra em uma classe pequena e testável e permite incluir um setor novo com uma classe e uma linha em `cadeiaPadrao()`, como comprova o teste que insere um elo de Odontologia sem alterar os demais. A cadeia pode ser montada de forma diferente para cada unidade, a trilha registra por que cada paciente foi enviado a determinado setor e a assinatura original do serviço foi preservada.

Como limitações, a prioridade depende da ordem dos elos: uma cadeia montada na ordem errada produz um erro clínico, como mostra o teste que envia um caso VERMELHO ao ambulatório quando o especialista vem antes da emergência. Há também um acoplamento implícito, pois o `EspecialistaHandler` não verifica emergências por confiar que o `EmergenciaHandler` vem antes. Como apontam Gamma et al. (2000), o tratamento não é garantido; a solução devolve "sem destino", mas o chamador precisa verificar `foiAtendido()`. Ciclos na montagem causariam recursão infinita, e reutilizar a mesma instância em duas cadeias sobrescreveria o próximo elo; essas situações estão documentadas, mas não são impedidas pelo código. Foram criados oito arquivos de produção no lugar de um método, e o percurso custa O(n) no pior caso, desprezível com quatro elos. As regras são didáticas, inspiradas no Protocolo de Manchester, e não um protocolo clínico validado.

| Aspecto | Antes | Depois |
|---|---|---|
| Decisão do destino | Inexistente (apenas um `println`) | Distribuída em quatro handlers |
| Dados usados na decisão | Nome e CPF do paciente | Risco, queixa e especialidade |
| Retorno do serviço | `void` | `Encaminhamento` com destino, motivo e trilha |
| Prioridade entre regras | Não definida | Explícita em `cadeiaPadrao()` |
| Inclusão de um setor | Editar o método do serviço | Criar um handler e incluí-lo na cadeia |
| Testes automatizados | Nenhum | 16 do padrão e 1 de integração |

<p align="center"><sub>Tabela 2 — Comparação entre a versão original e a refatorada.</sub></p>

## 6. Análise do Command

Padrão implementado por Italo Guilherme Cardoso Barbosa. A análise utiliza o código da branch `main` do repositório coletivo após a integração do pull request #4 (commit 4360ac3). Segundo Gamma et al. (2000), o Command encapsula uma solicitação como um objeto, o que permite parametrizar clientes com diferentes solicitações, enfileirá-las ou registrá-las e suportar operações que podem ser desfeitas.

No projeto original, o `AtendimentoService` executava criar, alterar e cancelar consulta diretamente, apenas imprimindo mensagens: as operações não eram registradas, não podiam ser enfileiradas e não havia como desfazê-las. Com o padrão, cada operação passa a ser um objeto capaz de executar-se e de desfazer-se, e um invocador enfileira, executa e guarda o histórico. Isso permite, por exemplo, desfazer um cancelamento feito por engano, situação comum no atendimento de uma recepção.

## 7. Componentes centrais

Os comandos e o invocador ficam em `src/br/edu/clinica/service/comando/`. Os componentes centrais são:

Command — `ComandoConsulta.java`: interface com `executar()`, `desfazer()` e `getDescricao()`.

ConcreteCommand — `CriarConsultaCommand.java`, `AlterarConsultaCommand.java` e `CancelarConsultaCommand.java`: guardam o receptor, a consulta e o estado anterior.

Invoker — `ConsultaInvoker.java`: mantém a fila de comandos pendentes e a pilha de comandos executados.

Receiver e Client — `AtendimentoService.java`: os métodos `executar...` e `desfazer...` alteram a consulta (receptor), e os métodos públicos criam e disparam os comandos (cliente).

Demonstração e testes — `registrarConsulta()`, em `AtendimentoController.java`, e os três testes aprovados de `test/br/edu/clinica/service/comando/AtendimentoCommandTest.java`.

```java
public void processarFila() {
    while (!filaComandos.isEmpty()) {
        ComandoConsulta comando = filaComandos.poll();
        comando.executar();
        historicoExecutados.push(comando);
    }
}

public boolean desfazerUltimoComando() {
    if (historicoExecutados.isEmpty()) {
        return false;
    }
    ComandoConsulta ultimo = historicoExecutados.pop();
    ultimo.desfazer();
    return true;
}
```

<p align="center"><sub>Trecho 5 — ConsultaInvoker.java.</sub></p>

O invocador executa os comandos na ordem de chegada e os empilha no histórico; o desfazer retira o último executado, garantindo a ordem inversa (LIFO).

```java
@Override
public void executar() {
    this.dataHoraAnterior = consulta.getDataHora();
    this.estadoAnterior = consulta.getEstado();
    receiver.executarAlteracao(consulta, novaDataHora);
}

@Override
public void desfazer() {
    receiver.desfazerAlteracao(consulta, dataHoraAnterior, estadoAnterior);
}
```

<p align="center"><sub>Trecho 6 — AlterarConsultaCommand.java.</sub></p>

O comando captura o estado anterior antes de delegar ao receptor, e é isso que torna o desfazer possível. O teste `deveExecutarEDesfazerOperacoesViaAtendimentoService` confirma que dois desfazer consecutivos restauram a consulta para REAGENDADA e, em seguida, para AGENDADA com a data original.

```java
public void cancelarConsulta(Consulta consulta) {
    ComandoConsulta comando = new CancelarConsultaCommand(this, consulta);
    invoker.enfileirarComando(comando);
    invoker.processarFila();
}
```

<p align="center"><sub>Trecho 7 — AtendimentoService.java, papel de cliente.</sub></p>

Três pontos da implementação merecem atenção. Primeiro, como o `AtendimentoService` é cliente e receptor ao mesmo tempo, os comandos dependem da classe concreta do serviço e o serviço depende dos comandos, formando uma dependência circular entre os pacotes `service` e `service.comando`; além disso, os métodos do receptor são públicos, e qualquer código pode chamá-los sem passar pelo invocador e sem entrar no histórico. Segundo, cada método público enfileira e processa imediatamente, de modo que, no uso normal, a fila nunca acumula mais de um comando; a execução adiada só ocorre quando o invocador é usado diretamente, como no teste `deveEnfileirarEProcessarComandosNoInvoker`. Terceiro, a descrição do histórico é montada no momento da consulta, a partir de um objeto mutável: na demonstração, as três entradas aparecem como CANCELADA e com a data já alterada (Trecho 8). Para fins de auditoria, a descrição deveria ser registrada no momento da execução.

```text
[Controller] Histórico de comandos: [
  Cancelar consulta: Ana com Dr(a). Carlos - Clínico em 2026-12-04T19:18 [CANCELADA],
  Alterar consulta: Ana com Dr(a). Carlos - Clínico em 2026-12-04T19:18 [CANCELADA],
  Criar consulta: Ana com Dr(a). Carlos - Clínico em 2026-12-04T19:18 [CANCELADA]]
[Controller] Estado após desfazer cancelamento: REAGENDADA
```

<p align="center"><sub>Trecho 8 — Saída de registrarConsulta() na demonstração (linhas quebradas e datas abreviadas).</sub></p>

## 8. Situação de inadequação

O Command não seria uma escolha adequada para operações de consulta, que não alteram o estado do sistema, como listar as consultas ativas, buscar um paciente pelo CPF ou gerar um relatório. Nelas não há o que desfazer, enfileirar ou registrar, e transformar cada leitura em um objeto comando apenas multiplicaria classes e acrescentaria indireção. A própria implementação reflete isso: `listarConsultasAtivas()` e `consultarHistoricoComandos()` permanecem como chamadas diretas ao serviço.

O padrão também exige cautela em operações com efeitos externos irreversíveis, como enviar um SMS avisando o paciente do cancelamento ou dispensar um medicamento na farmácia. Nesses casos, `desfazer()` reverteria apenas o estado interno, e o sistema ficaria inconsistente com o mundo real, pois o paciente já teria sido avisado. Seria preferível uma operação de compensação explícita, como um novo aviso de reativação. Por fim, um histórico mantido em memória por uma única instância do serviço não atende a vários atendentes simultâneos nem a uma auditoria persistente, cenários que exigiriam armazenar os comandos executados.

## Conclusão

A implementação do Chain of Responsibility distribuiu as regras de encaminhamento em quatro elos independentes, tornou explícita a prioridade entre elas e preservou a integração com o MediClinic. Os 16 testes específicos e a suíte geral de 42 testes do repositório coletivo foram aprovados. A análise do Command mostrou outra aplicação comportamental, voltada ao encapsulamento das operações sobre consultas, com histórico e desfazer, e apontou pontos de evolução na separação entre cliente e receptor e no registro do histórico.
