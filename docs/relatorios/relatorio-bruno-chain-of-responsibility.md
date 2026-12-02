# Relatório Técnico — Padrão Chain of Responsibility no MediClinic

| | |
|---|---|
| **Aluno** | Bruno Malta Barros |
| **Grupo** | 06 |
| **Padrão implementado** | Chain of Responsibility |
| **Segundo padrão analisado** | Command (implementado por Italo) |
| **Repositório coletivo** | https://github.com/brunomaltabarros/mediclinic-padroes-grupo-06 |

**Arquivos citados neste relatório**

- `src/br/edu/clinica/service/EncaminhamentoService.java` (modificado)
- `src/br/edu/clinica/service/encaminhamento/EncaminhamentoHandler.java` (criado)
- `src/br/edu/clinica/service/encaminhamento/TriagemHandler.java` (criado)
- `src/br/edu/clinica/service/encaminhamento/EmergenciaHandler.java` (criado)
- `src/br/edu/clinica/service/encaminhamento/EspecialistaHandler.java` (criado)
- `src/br/edu/clinica/service/encaminhamento/ClinicoGeralHandler.java` (criado)
- `src/br/edu/clinica/model/SolicitacaoEncaminhamento.java` (criado)
- `src/br/edu/clinica/model/Encaminhamento.java` (criado)
- `src/br/edu/clinica/model/ClassificacaoRisco.java` (criado)
- `src/br/edu/clinica/controller/AtendimentoController.java` (modificado apenas no método `encaminharPaciente()`)
- `test/br/edu/clinica/service/encaminhamento/CadeiaEncaminhamentoTest.java` (criado)
- `test/br/edu/clinica/service/EncaminhamentoServiceTest.java` (criado)

# Parte 2 — Padrão implementado: Chain of Responsibility

## 1. Problema identificado

No MediClinic, todo paciente que chega à clínica precisa ser encaminhado a um setor: triagem,
pronto-socorro, ambulatório de especialidade ou clínico geral. Essa decisão é responsabilidade do
`EncaminhamentoService`, que no projeto original apenas imprimia uma mensagem:

```java
// src/br/edu/clinica/service/EncaminhamentoService.java (versão original)
public class EncaminhamentoService {
    public void encaminhar(Paciente p){
        // PADRÃO SUGERIDO: CHAIN OF RESPONSIBILITY
        // Ideia: TriagemHandler -> ClinicoGeralHandler -> EspecialistaHandler...
        // TODO alunos: criar abstração Handler e cadeia configurável.
        System.out.println("[Service] Encaminhando paciente: " + p);
    }
}
```

Ao levantar as regras de encaminhamento, ficou claro que a decisão envolve várias regras com
**prioridade entre si**:

1. Um paciente sem classificação de risco deve passar primeiro pela triagem.
2. Casos classificados como VERMELHO ou LARANJA vão ao pronto-socorro, mesmo que exista indicação de
   especialista.
3. Casos não emergenciais com indicação de uma especialidade oferecida pela unidade vão ao ambulatório
   dessa especialidade.
4. Os demais casos não emergenciais, inclusive os que indicam uma especialidade que a unidade não
   oferece, vão ao clínico geral.

A forma mais direta de implementar essas regras seria um único método com uma sequência de condicionais.
O trecho abaixo **não existe no projeto**; ele ilustra a solução que o padrão evita:

```java
// Abordagem ingênua (hipotética)
if (risco == null) return "Triagem de Enfermagem";
else if (risco == VERMELHO || risco == LARANJA) return "Pronto-Socorro";
else if (especialidade != null && DISPONIVEIS.contains(especialidade)) return "Ambulatório de " + especialidade;
else if (risco == AMARELO || risco == VERDE || risco == AZUL) return "Clínico Geral";
return null;
```

Essa abordagem traria os seguintes problemas:

- **Baixa coesão:** um único método conheceria as regras de todos os setores da clínica.
- **Violação do princípio aberto/fechado:** incluir um setor novo (por exemplo, Odontologia ou Saúde
  Mental) obrigaria a editar o método e a retestar todas as regras já existentes.
- **Prioridade implícita:** a ordem dos `if` define quem tem precedência, mas isso não aparece em
  nenhum lugar de forma explícita.
- **Testabilidade ruim:** não é possível testar uma regra isoladamente.
- **Rigidez:** uma unidade sem especialistas precisaria de outra versão do método inteiro.

Havia ainda um problema de modelo: a classe `Paciente` só possui nome e CPF, então não existia onde
guardar as informações clínicas que a decisão exige (classificação de risco, queixa e especialidade
indicada).

## 2. Justificativa

Segundo Gamma et al. (2000), a intenção do Chain of Responsibility é *evitar o acoplamento do remetente
de uma solicitação ao seu receptor, dando a mais de um objeto a oportunidade de tratar a solicitação,
encadeando os objetos receptores e passando a solicitação ao longo da cadeia até que um objeto a
trate*. O problema do encaminhamento se encaixa nessa definição por quatro motivos:

- **Há vários candidatos a tratar a solicitação**, e quem a trata é decidido em tempo de execução,
  a partir dos dados do paciente. Quem envia (o service) não sabe de antemão qual setor vai atender.
- **As regras têm uma ordem de prioridade natural**, e essa ordem corresponde ao fluxo real de
  atendimento: primeiro a triagem, depois a emergência, depois os especialistas e por fim o clínico
  geral. A cadeia de objetos espelha esse fluxo.
- **O conjunto de setores varia**: uma unidade pode ter outras especialidades ou outros setores. Com a
  cadeia, essa variação é uma questão de montagem, e não de reescrita de código.
- **Cada regra pode ser isolada** em uma classe pequena, com uma única responsabilidade.

Outros padrões foram considerados e descartados. O **Strategy** pressupõe que o cliente escolha
previamente o algoritmo a ser usado, mas aqui o cliente justamente não sabe quem vai tratar o caso. O
**State** modela comportamento que depende do estado interno de um objeto, e não a escolha de um
receptor entre vários. Uma simples tabela (`Map`) de destinos funcionaria para uma decisão baseada em
uma única chave, mas não para regras que combinam vários atributos e têm precedência entre si.

## 3. Estrutura da solução

![Diagrama de classes do Chain of Responsibility no MediClinic](img/diagrama-classes.png)

A tabela relaciona os papéis do padrão às classes do projeto:

| Papel no padrão | Classe no MediClinic | Responsabilidade |
|---|---|---|
| Handler | `EncaminhamentoHandler` | Guarda a referência ao próximo elo e faz o repasse |
| ConcreteHandler | `TriagemHandler`, `EmergenciaHandler`, `EspecialistaHandler`, `ClinicoGeralHandler` | Decidem se tratam a solicitação |
| Client | `EncaminhamentoService` (usado pelo `AtendimentoController`) | Monta a cadeia e entrega a solicitação ao primeiro elo |
| Request | `SolicitacaoEncaminhamento` | Dados que percorrem a cadeia |
| Resultado | `Encaminhamento` | Destino, motivo e trilha dos elos visitados |

### 3.1 Handler abstrato: o repasse fica na classe base

O ponto central do padrão está no método `processar` do `EncaminhamentoHandler`. Ele registra o elo na
trilha, pergunta ao elo concreto se ele trata a solicitação e, se não tratar, repassa ao próximo:

```java
// src/br/edu/clinica/service/encaminhamento/EncaminhamentoHandler.java
public final Encaminhamento encaminhar(SolicitacaoEncaminhamento solicitacao) {
    Objects.requireNonNull(solicitacao, "solicitação é obrigatória");
    return processar(solicitacao, new ArrayList<>());
}

private Encaminhamento processar(SolicitacaoEncaminhamento solicitacao, List<String> trilha) {
    trilha.add(nome());
    if (podeTratar(solicitacao)) {
        return new Encaminhamento(solicitacao.paciente(), destino(solicitacao), motivo(solicitacao), trilha);
    }
    if (proximo != null) {
        return proximo.processar(solicitacao, trilha);
    }
    return Encaminhamento.semDestino(solicitacao.paciente(), trilha);
}
```

Uma decisão de projeto importante foi deixar o repasse **na classe base**, e não em cada subclasse. Na
forma mais comum do padrão, cada handler concreto precisa lembrar de chamar o sucessor quando não trata
a solicitação; um esquecimento interrompe a cadeia silenciosamente. Aqui, o método `encaminhar` é
`final` e os elos concretos só implementam quatro métodos curtos (`nome`, `podeTratar`, `destino` e
`motivo`). Na prática, a classe base aplica um pequeno Template Method dentro do Handler.

A ligação entre os elos é feita por `setProximo`, que devolve o próximo elo para permitir chamadas
encadeadas, e pelo método utilitário `encadear`, que liga uma lista de elos na ordem recebida.

### 3.2 Handlers concretos: cada um responde "esta solicitação é minha?"

Cada elo concentra uma única regra. O `EmergenciaHandler`, por exemplo, só assume os riscos VERMELHO e
LARANJA:

```java
// src/br/edu/clinica/service/encaminhamento/EmergenciaHandler.java
private static final Set<ClassificacaoRisco> RISCOS_EMERGENCIAIS =
        EnumSet.of(ClassificacaoRisco.VERMELHO, ClassificacaoRisco.LARANJA);

@Override
protected boolean podeTratar(SolicitacaoEncaminhamento solicitacao) {
    return RISCOS_EMERGENCIAIS.contains(solicitacao.risco());
}

@Override
protected String destino(SolicitacaoEncaminhamento solicitacao) { return "Pronto-Socorro"; }
```

O `EspecialistaHandler` recebe pelo construtor as especialidades que a unidade oferece. Se a
especialidade indicada não estiver entre elas, ele simplesmente não trata o caso, e a classe base repassa
a solicitação ao próximo elo:

```java
// src/br/edu/clinica/service/encaminhamento/EspecialistaHandler.java
@Override
protected boolean podeTratar(SolicitacaoEncaminhamento solicitacao) {
    return solicitacao.temIndicacaoDeEspecialista()
            && buscar(solicitacao.especialidade()).isPresent();
}
```

O `ClinicoGeralHandler` assume apenas casos não emergenciais. Se um caso VERMELHO chegasse até ele (em uma
cadeia montada sem o elo de emergência), ele não o assumiria, e o resultado seria "sem destino", o que é
mais seguro do que mandar uma emergência para o consultório.

### 3.3 Montagem da cadeia: a ordem define a prioridade

Nenhum handler conhece os outros. Quem define os elos e a ordem é o `EncaminhamentoService`, em um único
lugar:

```java
// src/br/edu/clinica/service/EncaminhamentoService.java
public static EncaminhamentoHandler cadeiaPadrao() {
    return EncaminhamentoHandler.encadear(
            new TriagemHandler(),
            new EmergenciaHandler(),
            new EspecialistaHandler(ESPECIALIDADES_DISPONIVEIS),
            new ClinicoGeralHandler());
}
```

O service também aceita uma cadeia pelo construtor (`new EncaminhamentoService(cadeia)`), o que permite
usar fluxos diferentes em testes ou em unidades com outros setores. A assinatura original
`encaminhar(Paciente)` foi mantida: ela cria uma solicitação sem classificação de risco, que a cadeia
envia à triagem. Assim, o código que já chamava o service continuou funcionando.

### 3.4 Solicitação e resultado

Em vez de acrescentar campos à classe `Paciente`, que é compartilhada por outros padrões do grupo (como o
Iterator, na fila de pacientes), foi criado o record `SolicitacaoEncaminhamento`, que reúne o paciente e
os dados clínicos usados na decisão. A classificação de risco é o enum `ClassificacaoRisco`, inspirado no
Protocolo de Manchester (cores de VERMELHO a AZUL e o tempo máximo de espera de cada uma).

O resultado é o record `Encaminhamento`. Além do destino e do motivo, ele guarda a **trilha**, isto é, a
lista de elos por onde a solicitação passou. A trilha torna o percurso visível no console e permite que os
testes verifiquem não só o destino, mas também o caminho percorrido.

## 4. Funcionamento

### 4.1 Cenário de execução

Considere a paciente Fernanda, classificada como VERMELHO na triagem, com dor torácica intensa e indicação
de Cardiologia. O `AtendimentoController` cria a solicitação e chama o service:

```java
// src/br/edu/clinica/controller/AtendimentoController.java — encaminharPaciente()
encaminhamentoService.encaminhar(new SolicitacaoEncaminhamento(
        new Paciente("Fernanda", "555.666.777-88"), "Dor torácica intensa",
        ClassificacaoRisco.VERMELHO, "Cardiologia"));
```

![Diagrama de sequência do encaminhamento da paciente Fernanda](img/diagrama-sequencia.png)

1. O service entrega a solicitação ao primeiro elo, o `TriagemHandler`.
2. A triagem verifica que a paciente já tem classificação de risco, então não trata o caso, e a classe
   base o repassa à emergência.
3. O `EmergenciaHandler` reconhece o risco VERMELHO e devolve o destino **Pronto-Socorro**.
4. O `EspecialistaHandler` nem chega a ser consultado. Mesmo havendo indicação de Cardiologia, a
   emergência tem prioridade porque vem antes na cadeia.

Já no caso do paciente João (risco AZUL, indicação de Dermatologia), a solicitação percorre os quatro elos:
a triagem, a emergência e o especialista a repassam (a unidade não oferece Dermatologia) e o clínico geral
a trata, registrando no motivo que a especialidade está indisponível.

### 4.2 Evidência: saída da demonstração

Saída da seção "Chain of Responsibility" ao executar `mvn compile exec:java`:

```text
== Chain of Responsibility — Encaminhamento ==
[Service] Encaminhando paciente: Bruno (111.222.333-44) | queixa: não informada | risco: sem classificação
[Chain]   Percurso: Triagem
[Chain]   Destino: Triagem de Enfermagem | Paciente sem classificação de risco; precisa ser triado antes de qualquer atendimento.
[Service] Encaminhando paciente: Fernanda (555.666.777-88) | queixa: Dor torácica intensa | risco: VERMELHO (Emergência) | especialidade: Cardiologia
[Chain]   Percurso: Triagem -> Emergência
[Chain]   Destino: Pronto-Socorro | Classificação VERMELHO (Emergência): atendimento imediato.
[Service] Encaminhando paciente: Gabriel (666.777.888-99) | queixa: Dor no joelho há 3 semanas | risco: VERDE (Pouco urgente) | especialidade: Ortopedia
[Chain]   Percurso: Triagem -> Emergência -> Especialista
[Chain]   Destino: Ambulatório de Ortopedia | Caso VERDE (Pouco urgente) com indicação de Ortopedia, especialidade disponível na unidade.
[Service] Encaminhando paciente: Helena (777.888.999-00) | queixa: Febre e tosse há 2 dias | risco: AMARELO (Urgente)
[Chain]   Percurso: Triagem -> Emergência -> Especialista -> Clínico Geral
[Chain]   Destino: Clínico Geral | Caso AMARELO (Urgente) sem indicação de especialista; atendimento em até 60 min.
[Service] Encaminhando paciente: João (888.999.000-11) | queixa: Manchas na pele | risco: AZUL (Não urgente) | especialidade: Dermatologia
[Chain]   Percurso: Triagem -> Emergência -> Especialista -> Clínico Geral
[Chain]   Destino: Clínico Geral | Especialidade Dermatologia indisponível na unidade; o clínico geral avalia e, se necessário, solicita encaminhamento externo.
```

Cada um dos quatro elos trata pelo menos um dos cinco pacientes, e a linha "Percurso" mostra o repasse
entre eles.

### 4.3 Evidência: testes automatizados

Foram escritos 16 testes JUnit 5 para o padrão. Os principais comportamentos verificados são:

| Teste | O que comprova |
|---|---|
| `pacienteSemTriagemFicaNaTriagem` | O primeiro elo trata o caso e encerra o percurso |
| `casosEmergenciaisVaoParaProntoSocorro` (VERMELHO e LARANJA) | Repasse da triagem para a emergência |
| `emergenciaTemPrioridadeSobreEspecialista` | A ordem da cadeia garante a prioridade da emergência |
| `especialidadeIndisponivelCaiNoClinicoGeral` | Um elo que não trata repassa ao seguinte |
| `cadeiaIncompletaDevolveSemDestino` | O fim da cadeia é tratado explicitamente |
| `novoEloInseridoSemAlterarExistentes` | Um setor novo entra na cadeia sem alterar os elos existentes |
| `ordemDosElosDefinePrioridade` | Inverter a ordem muda o resultado, o que justifica centralizar a montagem |
| `assinaturaOriginalContinuaFuncionando` | A integração com o código anterior foi preservada |

Resultado da execução de `mvn test` (todos os testes do repositório):

```text
---Chain of Responsibility — cadeia de encaminhamento - 0.118 s
   +-- [OK] Caso não emergencial com especialidade disponível vai ao ambulatório (sem diferenciar maiúsculas) - 0.033 s
   +-- [OK] Cadeia sem elo final devolve 'sem destino' em vez de perder o paciente - 0.001 s
   +-- [OK] Paciente sem classificação de risco é tratado pelo 1º elo (Triagem) - 0.001 s
   +-- [OK] casosEmergenciaisVaoParaProntoSocorro(ClassificacaoRisco) Risco VERMELHO (Emergência) vai para o Pronto-Socorro - 0.008 s
   +-- [OK] casosEmergenciaisVaoParaProntoSocorro(ClassificacaoRisco) Risco LARANJA (Muito urgente) vai para o Pronto-Socorro - 0.004 s
   +-- [OK] Novo elo pode ser inserido na cadeia sem alterar os elos existentes - 0.001 s
   +-- [OK] Solicitação nula é rejeitada na entrada da cadeia - 0.001 s
   +-- [OK] casoSemEspecialidadeVaiParaClinicoGeral(ClassificacaoRisco) Risco AMARELO (Urgente) sem especialidade vai para o Clínico Geral - 0.001 s
   +-- [OK] casoSemEspecialidadeVaiParaClinicoGeral(ClassificacaoRisco) Risco VERDE (Pouco urgente) sem especialidade vai para o Clínico Geral - 0.001 s
   +-- [OK] casoSemEspecialidadeVaiParaClinicoGeral(ClassificacaoRisco) Risco AZUL (Não urgente) sem especialidade vai para o Clínico Geral - 0.001 s
   +-- [OK] Emergência tem prioridade sobre a indicação de especialista - 0.001 s
   +-- [OK] Especialidade indisponível: o Especialista repassa e o Clínico Geral trata - 0.003 s
   '-- [OK] A ordem dos elos define a prioridade entre as regras - 0.001 s
---Chain of Responsibility — EncaminhamentoService - 0.008 s
   +-- [OK] O serviço delega toda a decisão para a cadeia que recebe - 0.004 s
   +-- [OK] O serviço exibe o percurso e o destino no console - 0.001 s
   '-- [OK] A assinatura original encaminhar(Paciente) continua funcionando e envia à Triagem - 0 s
---Integração — demonstração completa do MediClinic - 0.019 s
   '-- [OK] ClinicaMain executa as seções de todos os padrões sem erros - 0.018 s

Tests run: 17, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### 4.4 Como reproduzir

Pré-requisitos: JDK 21 ou superior e Maven 3.9 ou superior. Na raiz do repositório:

```bash
mvn test "-Dtest=*Encaminhamento*"
```

Executa apenas os 16 testes do Chain of Responsibility. Para ver a demonstração no console:

```bash
mvn compile exec:java
```

Pelo IntelliJ, basta executar `ClinicaMain` ou clicar com o botão direito na pasta `test` e escolher
"Run All Tests".

## 5. Avaliação crítica

### 5.1 Benefícios

- **Desacoplamento:** o `EncaminhamentoService` não sabe qual setor vai atender; ele apenas entrega a
  solicitação ao primeiro elo.
- **Responsabilidade única:** cada regra de encaminhamento está em uma classe pequena, que pode ser
  entendida e testada isoladamente.
- **Extensão sem modificação:** um setor novo exige uma classe nova e uma linha em `cadeiaPadrao()`. O
  teste `novoEloInseridoSemAlterarExistentes` comprova isso inserindo um elo de Odontologia sem alterar
  nenhum handler existente.
- **Configuração flexível:** a cadeia pode ser montada de forma diferente para cada unidade, inclusive
  sem algum dos elos.
- **Rastreabilidade:** a trilha registra o percurso de cada paciente. Em um contexto de saúde, saber por
  que um paciente foi enviado a determinado setor é tão importante quanto o destino em si.
- **Compatibilidade:** a assinatura original `encaminhar(Paciente)` foi mantida e o restante do sistema
  não precisou ser alterado.

### 5.2 Limitações

- **Dependência da ordem:** a prioridade entre as regras está na ordem dos elos. Uma cadeia montada na
  ordem errada produz um erro clínico (o teste `ordemDosElosDefinePrioridade` mostra um caso VERMELHO
  indo para o ambulatório). Para reduzir esse risco, a montagem fica centralizada em `cadeiaPadrao()` e
  há testes que fixam o comportamento esperado.
- **Acoplamento implícito entre elos:** o `EspecialistaHandler` não verifica se o caso é emergencial
  porque confia que o `EmergenciaHandler` vem antes. Essa dependência não aparece no código do
  handler, apenas na montagem.
- **Tratamento não garantido:** como apontam Gamma et al. (2000), uma solicitação pode chegar ao fim da
  cadeia sem ser tratada. Na solução, isso gera um resultado explícito "sem destino", em vez de perder o
  paciente ou lançar uma exceção inesperada, mas o chamador ainda precisa verificar `foiAtendido()`.
- **Erros de montagem não são bloqueados:** um ciclo (A → B → A) causaria recursão infinita, e reutilizar
  a mesma instância de handler em duas cadeias faria a segunda montagem sobrescrever o próximo elo da
  primeira. Essas situações estão documentadas, mas o código não as impede.
- **Mais classes e indireção:** foram criados oito arquivos de produção no lugar de um método. Para um
  sistema com quatro regras fixas, uma sequência de `if` seria mais curta; o padrão se justifica porque
  as regras de encaminhamento tendem a crescer e a variar entre unidades.
- **Custo de percorrer a cadeia:** no pior caso a solicitação visita todos os elos. Com quatro elos o
  custo é desprezível, mas cadeias longas ficam mais difíceis de depurar; a trilha ajuda nesse ponto.

### 5.3 O que mudou em relação à solução anterior

| Aspecto | Antes | Depois |
|---|---|---|
| Decisão do destino | Inexistente (apenas um `println`) | Distribuída em quatro handlers |
| Dados usados na decisão | Apenas nome e CPF do paciente | Risco, queixa e especialidade em `SolicitacaoEncaminhamento` |
| Retorno do service | `void` | `Encaminhamento` com destino, motivo e trilha |
| Prioridade entre regras | Não definida | Explícita na ordem de `cadeiaPadrao()` |
| Incluir um setor | Editar o método do service | Criar um handler e incluí-lo na cadeia |
| Testes automatizados | Nenhum | 16 testes do padrão e 1 de integração |

# Parte 3 — Análise de outro padrão

> **Seção pendente.** Esta parte analisa o padrão Command, implementado por Italo, e será escrita
> depois que a implementação dele estiver no repositório coletivo, pois precisa citar arquivos,
> classes e trechos reais do código.

## 6. Propósito do padrão e problema resolvido no MediClinic

_(pendente)_

## 7. Componentes centrais da implementação do colega

_(pendente)_

## 8. Situação em que o padrão não seria adequado

_(pendente)_

# Referências

GAMMA, Erich; HELM, Richard; JOHNSON, Ralph; VLISSIDES, John. **Padrões de projeto**: soluções
reutilizáveis de software orientado a objetos. Porto Alegre: Bookman, 2000.

VINICIUSJLC. **projeto-padroes-comportamentais**: repositório-base do MediClinic. GitHub. Disponível em:
https://github.com/viniciusjlc/projeto-padroes-comportamentais.
