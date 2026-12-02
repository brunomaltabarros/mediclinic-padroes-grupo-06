# Relatório Técnico — Padrão Mediator no MediClinic

| | |
|---|---|
| **Aluno** | Yuri De Marco |
| **Grupo** | 06 |
| **Padrão implementado** | Mediator |
| **Segundo padrão analisado** | Iterator (implementado por Luís Guilherme Aragão de Albuquerque) |
| **Repositório coletivo** | https://github.com/brunomaltabarros/mediclinic-padroes-grupo-06 |

**Arquivos citados neste relatório**

- `src/br/edu/clinica/service/ComunicacaoService.java` (modificado)
- `src/br/edu/clinica/service/comunicacao/ClinicaMediator.java` (criado)
- `src/br/edu/clinica/service/comunicacao/CentralClinicaMediator.java` (criado)
- `src/br/edu/clinica/service/comunicacao/Setor.java` (criado)
- `src/br/edu/clinica/service/comunicacao/Recepcao.java` (criado)
- `src/br/edu/clinica/service/comunicacao/Laboratorio.java` (criado)
- `src/br/edu/clinica/service/comunicacao/Farmacia.java` (criado)
- `src/br/edu/clinica/controller/NotificacaoController.java` (modificado apenas no método `comunicarEntreSetores()`)
- `test/br/edu/clinica/service/comunicacao/MediatorComunicacaoTest.java` (criado)

Arquivos do colega citados na Parte 3:

- `src/br/edu/clinica/service/FilaService.java`
- `src/br/edu/clinica/service/fila/FilaPacientes.java`
- `src/br/edu/clinica/service/fila/FilaPacientesIterator.java`
- `test/br/edu/clinica/service/fila/FilaPacientesIteratorTest.java`

# Parte 2 — Padrão implementado: Mediator

## 1. Problema identificado

Em uma clínica, os setores precisam trocar avisos o tempo todo. A recepção avisa o laboratório que há um
paciente aguardando coleta, o laboratório avisa a farmácia que o exame foi liberado e a recepção precisa
saber quando a medicação está em preparo para chamar o paciente.

No projeto original, essa comunicação era responsabilidade do `ComunicacaoService`, que apenas imprimia
uma linha de texto. Não existiam setores de verdade nem qualquer entrega de mensagem:

```java
// src/br/edu/clinica/service/ComunicacaoService.java (versão original)
public class ComunicacaoService {
    public void enviar(String de, String para, String msg){
        // PADRÃO SUGERIDO: MEDIATOR
        // TODO alunos: criar interface Mediator e classes de Setor.
        System.out.printf("[Service] %s -> %s: %s%n", de, para, msg);
    }
}
```

A forma mais direta de transformar isso em setores reais seria fazer cada setor guardar referências aos
outros e chamá-los diretamente. O trecho abaixo **não existe no projeto**; ele ilustra a solução que o
padrão evita:

```java
// Exemplo ilustrativo do acoplamento direto (não faz parte do projeto)
class Laboratorio {
    private Farmacia farmacia;
    private Recepcao recepcao;

    void liberarExame() {
        farmacia.receber("Exame liberado; preparar medicação.");
        recepcao.receber("Exame concluído; medicação em preparo.");
    }
}
```

Esse caminho traz três problemas:

1. **Acoplamento entre todos os setores.** Cada setor precisa conhecer os demais. Com *n* setores, o
   número de ligações possíveis cresce na ordem de *n²*.
2. **Regras de coordenação espalhadas.** A regra "quando o laboratório avisar a farmácia, a recepção
   também deve ser informada" ficaria escondida dentro do `Laboratorio`, e não em um lugar visível.
3. **Dificuldade para crescer.** Incluir um setor novo, como a Radiologia, obrigaria a alterar todos os
   setores que precisam falar com ele.

## 2. Justificativa

O Mediator, segundo Gamma et al. (2000), **define um objeto que encapsula a forma como um conjunto de
objetos interage**, promovendo o acoplamento fraco ao impedir que os objetos se refiram uns aos outros
explicitamente. É exatamente o cenário do MediClinic:

- **Os setores passam a conhecer só o mediador.** Nenhum setor guarda referência a outro setor; todos
  enviam e recebem mensagens por um único intermediário.
- **As regras de coordenação ficam em um único lugar.** Quem decide que a recepção deve ser avisada é o
  mediador, não o laboratório.
- **Incluir um setor exige apenas registrá-lo no mediador.** As classes dos setores existentes não mudam.

Outros padrões foram considerados e descartados:

- **Observer** também desacopla quem avisa de quem é avisado, mas é voltado a "um evento, vários
  interessados". No MediClinic as mensagens têm **destino específico** (de um setor para outro) e há
  regras que dependem da combinação remetente/destinatário, o que pede um coordenador central.
- **Chain of Responsibility** repassa uma solicitação até alguém tratá-la; aqui o destino já é conhecido,
  então não há o que repassar.

## 3. Estrutura da solução

![Diagrama de classes do Mediator no MediClinic](img/mediator-diagrama-classes.png)

| Papel no padrão | Classe no MediClinic | Responsabilidade |
|---|---|---|
| Mediator | `ClinicaMediator` (interface) | Define as operações de comunicação: registrar, enviar e enviar para todos |
| ConcreteMediator | `CentralClinicaMediator` | Guarda os setores registrados, entrega as mensagens e aplica as regras de coordenação |
| Colleague | `Setor` (classe abstrata) | Envia e recebe mensagens apenas pelo mediador |
| ConcreteColleague | `Recepcao`, `Laboratorio`, `Farmacia` | Definem como cada setor reage ao receber uma mensagem |
| Client | `ComunicacaoService` (usado pelo `NotificacaoController`) | Cria o mediador, registra os setores e dispara as mensagens |

### 3.1 Interface do mediador

A interface declara apenas o que os setores podem pedir ao mediador:

```java
// src/br/edu/clinica/service/comunicacao/ClinicaMediator.java
public interface ClinicaMediator {
    void registrar(Setor setor);
    void enviar(Setor remetente, String destino, String mensagem);
    void enviarParaTodos(Setor remetente, String mensagem);
}
```

### 3.2 Setor: conhece apenas o mediador

A classe `Setor` guarda uma referência do tipo `ClinicaMediator` e **nenhuma** referência a outros
setores. Ao enviar, o setor apenas entrega a mensagem ao mediador e informa o nome do destino:

```java
// src/br/edu/clinica/service/comunicacao/Setor.java (trecho)
public abstract class Setor {
    private final String nome;
    private final List<String> mensagensRecebidas = new ArrayList<>();
    protected ClinicaMediator mediator;

    public void enviar(String destino, String mensagem) {
        if (mediator == null) {
            throw new IllegalStateException("Setor " + nome + " não está registrado em um mediador.");
        }
        mediator.enviar(this, destino, mensagem);
    }

    public void receber(String remetente, String mensagem) {
        mensagensRecebidas.add(remetente + ": " + mensagem);
        System.out.printf("[%s] recebeu de %s: %s%n", nome, remetente, mensagem);
        reagir(remetente, mensagem);
    }

    protected abstract void reagir(String remetente, String mensagem);
}
```

O método `reagir` é o único ponto que cada setor concreto implementa. Por exemplo:

```java
// src/br/edu/clinica/service/comunicacao/Farmacia.java (trecho)
@Override
protected void reagir(String remetente, String mensagem) {
    System.out.println("  -> Farmácia separa a medicação.");
}
```

### 3.3 Mediador concreto: entrega e regra de coordenação

O `CentralClinicaMediator` mantém um mapa com os setores registrados. Ao registrar um setor, o mediador
também se apresenta a ele (`setMediator`), de modo que o setor não precisa ser configurado à parte:

```java
// src/br/edu/clinica/service/comunicacao/CentralClinicaMediator.java (trecho)
private final Map<String, Setor> setores = new LinkedHashMap<>();

@Override
public void registrar(Setor setor) {
    setores.put(setor.getNome(), setor);
    setor.setMediator(this);
}
```

Na entrega, o mediador localiza o destinatário e, em seguida, aplica a regra de coordenação. Essa regra
é o ponto central do padrão: **nenhum setor sabe que ela existe**.

```java
// src/br/edu/clinica/service/comunicacao/CentralClinicaMediator.java (trecho)
@Override
public void enviar(Setor remetente, String destino, String mensagem) {
    Setor destinatario = setores.get(destino);
    if (destinatario == null) {
        System.out.printf("[Mediator] Setor '%s' não encontrado. Mensagem de %s não entregue.%n",
                destino, remetente.getNome());
        return;
    }
    destinatario.receber(remetente.getNome(), mensagem);

    // Regra de coordenação centralizada (os setores não sabem dela).
    if (remetente instanceof Laboratorio && destinatario instanceof Farmacia) {
        Setor recepcao = setores.get("Recepcao");
        if (recepcao != null) {
            recepcao.receber("Mediator", "Exame do paciente concluído; medicação em preparo.");
        }
    }
}
```

O mediador também oferece o aviso geral (`enviarParaTodos`), que entrega a mensagem a todos os setores
registrados, exceto ao remetente.

### 3.4 Client: o service monta a comunicação

O `ComunicacaoService` cria o mediador e registra os setores. A assinatura original
`enviar(de, para, msg)` foi mantida, então o `NotificacaoController` continuou funcionando sem
alterações nas chamadas existentes:

```java
// src/br/edu/clinica/service/ComunicacaoService.java (trecho)
public ComunicacaoService() {
    this(new CentralClinicaMediator());
    mediator.registrar(new Recepcao());
    mediator.registrar(new Laboratorio());
    mediator.registrar(new Farmacia());
}

public void enviar(String de, String para, String msg){
    Setor remetente = mediator.buscar(de);
    if (remetente == null) {
        System.out.printf("[Service] Setor remetente '%s' não registrado.%n", de);
        return;
    }
    remetente.enviar(para, msg);
}
```

Há também um segundo construtor que recebe um mediador pronto, usado nos testes para verificar as
mensagens recebidas por cada setor.

## 4. Funcionamento

### 4.1 Cenário de execução

O laboratório libera um exame e avisa a farmácia. O diagrama mostra o caminho da mensagem:

![Diagrama de sequência: Laboratório avisa a Farmácia](img/mediator-diagrama-sequencia.png)

1. O `ComunicacaoService` localiza o setor `Laboratorio` e pede que ele envie a mensagem à `Farmacia`.
2. O `Laboratorio` não conhece a `Farmacia`: ele entrega a mensagem ao mediador.
3. O `CentralClinicaMediator` encontra a `Farmacia` e entrega a mensagem.
4. O mediador verifica suas regras e, como a mensagem foi do Laboratório para a Farmácia, avisa também a
   `Recepcao`.

### 4.2 Evidência: saída da demonstração

Trecho da saída de `mvn compile exec:java`, seção **Mediator — Comunicação entre setores**:

```
== Mediator — Comunicação entre setores ==
[Mediator] Recepcao -> Laboratorio
[Laboratorio] recebeu de Recepcao: Paciente aguardando coleta.
  -> Laboratório agenda a coleta.
[Mediator] Laboratorio -> Farmacia
[Farmacia] recebeu de Laboratorio: Exame liberado; preparar medicação.
  -> Farmácia separa a medicação.
[Recepcao] recebeu de Mediator: Exame do paciente concluído; medicação em preparo.
  -> Recepção atualiza o painel de chamada do paciente.
[Mediator] Recepcao -> todos os setores
[Laboratorio] recebeu de Recepcao: Clínica fecha às 18h hoje.
  -> Laboratório agenda a coleta.
[Farmacia] recebeu de Recepcao: Clínica fecha às 18h hoje.
  -> Farmácia separa a medicação.
```

A terceira mensagem (`[Recepcao] recebeu de Mediator`) não foi enviada por nenhum setor: ela é produzida
pela regra de coordenação do mediador.

### 4.3 Evidência: testes automatizados

A classe `MediatorComunicacaoTest` contém 8 testes em JUnit 5. Cada teste monta uma clínica nova com os
três setores registrados (`@BeforeEach`) e verifica as mensagens recebidas por cada um:

| Teste | O que comprova |
|---|---|
| A mensagem chega somente ao setor de destino | O mediador entrega apenas ao destinatário |
| Laboratório → Farmácia: o mediador também avisa a Recepção | A regra de coordenação está no mediador |
| Aviso geral chega a todos os setores, menos ao remetente | Funcionamento do `enviarParaTodos` |
| Destino inexistente é ignorado sem lançar erro | Robustez diante de um setor não registrado |
| Setor fora de um mediador não consegue enviar mensagens | Um setor não tem outro caminho de comunicação |
| Novo setor entra na comunicação só com `registrar()` | Extensibilidade sem alterar os setores existentes |
| `ComunicacaoService` mantém a assinatura e usa o mediador | Integração com o restante do sistema |
| Remetente desconhecido no service é ignorado sem erro | Robustez do client |

O teste de extensibilidade cria um setor de Radiologia sem alterar nenhuma classe existente:

```java
// test/br/edu/clinica/service/comunicacao/MediatorComunicacaoTest.java (trecho)
@Test
@DisplayName("Novo setor entra na comunicação só com registrar(), sem mudar os outros setores")
void novoSetorSoPrecisaSerRegistrado() {
    Setor radiologia = new Setor("Radiologia") {
        @Override
        protected void reagir(String remetente, String mensagem) { }
    };
    mediator.registrar(radiologia);

    recepcao.enviar("Radiologia", "Raio-X solicitado.");

    assertEquals(1, radiologia.getMensagensRecebidas().size());
    assertSame(radiologia, mediator.buscar("Radiologia"));
}
```

Além disso, o teste de integração do grupo (`ClinicaMainTest`) confirma que a demonstração completa
continua executando todas as seções depois da alteração.

### 4.4 Como reproduzir

Pré-requisitos: JDK 21+ e Maven 3.9+ (detalhes no README do repositório).

```bash
# Somente os testes do Mediator
mvn test "-Dtest=*Mediator*"

# Todos os testes do projeto
mvn test

# Demonstração completa (procure a seção "Mediator — Comunicação entre setores")
mvn compile exec:java
```

## 5. Avaliação crítica

### 5.1 Benefícios

- **Acoplamento fraco.** Os setores dependem apenas da interface `ClinicaMediator`. Recepção,
  Laboratório e Farmácia podem ser alterados sem afetar uns aos outros.
- **Regras de coordenação visíveis.** A regra "Laboratório → Farmácia avisa a Recepção" está em um único
  método do mediador, fácil de encontrar, testar e alterar.
- **Extensibilidade.** Um novo setor só precisa estender `Setor` e ser registrado, como demonstra o teste
  da Radiologia.
- **Testabilidade.** Como cada setor guarda as mensagens recebidas, os testes verificam a comunicação sem
  depender da saída no console.
- **Compatibilidade.** A assinatura `enviar(de, para, msg)` foi mantida, então o restante do sistema não
  precisou mudar.

### 5.2 Limitações

- **Risco de "objeto deus".** O mediador concentra a lógica de comunicação. Se muitas regras forem
  adicionadas como novos `if`, o `CentralClinicaMediator` pode ficar grande e difícil de manter. Uma
  evolução possível é extrair cada regra para um objeto próprio (por exemplo, uma lista de regras
  avaliadas pelo mediador).
- **Uso de `instanceof` na regra.** A regra atual verifica o tipo dos setores. Funciona para poucas
  regras, mas não escala bem.
- **Setores identificados por texto.** O destino é informado como `String` (ex.: `"Farmacia"`). Um erro
  de digitação não é detectado na compilação; o mediador apenas informa que o setor não foi encontrado.
  Uma alternativa seria usar um `enum` com os setores.
- **Ponto único de falha.** Toda a comunicação passa pelo mediador; um problema nele afeta todos os
  setores.

### 5.3 O que mudou em relação à solução anterior

| Aspecto | Antes | Depois |
|---|---|---|
| Setores | Inexistentes (apenas nomes em texto) | Classes `Recepcao`, `Laboratorio` e `Farmacia` |
| Entrega da mensagem | Apenas impressa no console | Recebida e registrada pelo setor de destino |
| Dependência entre setores | Não modelada | Nenhuma: todos dependem só do mediador |
| Regras de coordenação | Não existiam | Centralizadas no `CentralClinicaMediator` |
| Aviso para todos os setores | Não existia | `enviarParaTodos` / `avisarTodos` |
| Incluir um setor | — | Criar a classe e chamar `registrar()` |
| Testes automatizados | Nenhum | 8 testes do padrão e 1 de integração do grupo |

# Parte 3 — Análise de outro padrão: Iterator

## 6. Propósito do padrão e problema resolvido no MediClinic

O Iterator, segundo Gamma et al. (2000), **fornece uma forma de acessar os elementos de um objeto
agregado em sequência, sem expor sua representação interna**. Quem percorre a coleção só usa duas
perguntas, "tem próximo?" (`hasNext`) e "qual é o próximo?" (`next`), sem saber se por trás há uma
lista, um vetor ou outra estrutura.

No MediClinic, o padrão foi aplicado à **fila de pacientes aguardando atendimento**. Na versão original,
o `FilaService` guardava os pacientes numa `List` própria e ele mesmo a percorria. A estrutura da fila e
a forma de navegar por ela estavam misturadas no service:

```java
// src/br/edu/clinica/service/FilaService.java (versão original)
public class FilaService {
    private final List<Paciente> fila = new ArrayList<>();
    public void adicionar(Paciente p){ fila.add(p); }
    public void listar(){
        // TODO alunos: criar classe FilaPacientes que implementa Iterable<Paciente>.
        Iterator<Paciente> it = fila.iterator();
        while (it.hasNext()) {
            System.out.println("[Service] Na fila: " + it.next());
        }
    }
}
```

O problema é que não existia um objeto "fila de pacientes": qualquer regra sobre a fila (como ela é
guardada, em que ordem é percorrida, se pode ser alterada durante o percurso) teria de ser escrita
dentro do service. O Iterator resolve isso criando um **agregado próprio para a fila** e um
**iterador próprio para percorrê-la**, de modo que o service apenas consome o percurso.

## 7. Componentes centrais da implementação do colega

| Papel no padrão | Classe | Responsabilidade |
|---|---|---|
| Aggregate | `FilaPacientes` (implementa `Iterable<Paciente>`) | Guarda os pacientes e cria iteradores |
| ConcreteIterator | `FilaPacientesIterator` (implementa `Iterator<Paciente>`) | Percorre a fila em ordem de chegada (FIFO) |
| Client | `FilaService` | Adiciona pacientes e lista a fila usando só o iterador |

O Luís usou as interfaces `Iterable` e `Iterator` do próprio Java no lugar de criar interfaces novas.
É uma boa decisão: a fila passa a funcionar com qualquer código Java que saiba percorrer coleções,
inclusive o `for-each`.

**O agregado esconde a lista.** A `List` agora é privada em `FilaPacientes`, e a única forma de ler a
fila de fora é pedir um iterador:

```java
// src/br/edu/clinica/service/fila/FilaPacientes.java (trecho)
public class FilaPacientes implements Iterable<Paciente> {
    private final List<Paciente> pacientes = new ArrayList<>();

    public void adicionar(Paciente paciente) {
        pacientes.add(Objects.requireNonNull(paciente, "paciente não pode ser nulo"));
    }

    @Override
    public Iterator<Paciente> iterator() {
        return new FilaPacientesIterator(pacientes);
    }
}
```

**O iterador trabalha sobre uma "fotografia" da fila.** O ponto mais interessante da implementação está
no construtor do `FilaPacientesIterator`: ele copia a lista com `List.copyOf` no momento em que é criado.
Assim, um paciente que chega durante o percurso não bagunça a listagem em andamento; ele só aparece no
próximo iterador. O iterador também guarda a própria posição, então dois iteradores podem percorrer a
mesma fila de forma independente.

```java
// src/br/edu/clinica/service/fila/FilaPacientesIterator.java (trecho)
FilaPacientesIterator(List<Paciente> pacientes) {
    this.fotografia = List.copyOf(pacientes);
}

@Override
public Paciente next() {
    if (!hasNext()) {
        throw new NoSuchElementException("Não há mais pacientes na fila");
    }
    return fotografia.get(posicao++);
}

@Override
public void remove() {
    throw new UnsupportedOperationException("O iterador não remove pacientes da fila");
}
```

O `remove()` lança exceção de propósito: **percorrer a fila não pode tirar ninguém dela**.

**O service só consome o percurso.** O `FilaService` manteve os mesmos métodos públicos, mas não conhece
mais a estrutura interna da fila:

```java
// src/br/edu/clinica/service/FilaService.java (trecho)
private final FilaPacientes fila = new FilaPacientes();

public void listar(){
    Iterator<Paciente> it = fila.iterator();
    while (it.hasNext()) {
        System.out.println("[Service] Na fila: " + it.next());
    }
}
```

O teste `FilaPacientesIteratorTest` comprova esses comportamentos com 12 cenários, entre eles a ordem
FIFO, a independência entre dois iteradores, a fotografia que não muda com novas adições e a proibição
de remover pacientes durante o percurso.

## 8. Situação em que o padrão não seria adequado

O Iterator, do jeito que foi implementado, **não seria adequado para chamar os pacientes por
prioridade de risco**. Na triagem, um paciente classificado como vermelho deve ser atendido antes de um
verde que chegou primeiro, e a ordem precisa se reorganizar a cada nova chegada. O iterador do Luís
percorre uma fotografia em ordem de chegada; ele mostra quem está na fila, mas não decide quem é o
próximo a ser atendido. Para isso, o mais adequado é a própria estrutura de dados certa, como uma
`PriorityQueue` ordenada pelo risco, que já entrega o paciente mais urgente com `poll()`.

O padrão também não compensaria quando:

- **a coleção é simples e só é percorrida de um jeito.** Se a clínica tivesse apenas uma lista
  percorrida uma única vez, num único lugar, um `for-each` sobre a própria `List` resolveria; criar
  duas classes novas seria complexidade sem ganho. O Iterator vale a pena quando a coleção precisa ser
  protegida ou percorrida de formas diferentes.
- **a fila é muito grande e percorrida com frequência.** Como cada iterador copia a lista inteira, uma
  fila com milhares de pacientes listada várias vezes por segundo gastaria memória e tempo à toa. Nesse
  caso, seria melhor um iterador sem cópia, que detecta alterações durante o percurso.
- **é preciso acesso direto a uma posição.** Para responder "quem é o 5º da fila?", o Iterator obriga a
  andar elemento por elemento; um método de acesso por índice seria mais direto.

# Referências

GAMMA, Erich; HELM, Richard; JOHNSON, Ralph; VLISSIDES, John. **Padrões de projeto**: soluções
reutilizáveis de software orientado a objetos. Porto Alegre: Bookman, 2000.

VINICIUSJLC. **projeto-padroes-comportamentais**: repositório-base do MediClinic. GitHub. Disponível em:
https://github.com/viniciusjlc/projeto-padroes-comportamentais.
