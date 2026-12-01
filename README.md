# Sistema de Gerenciamento de Restaurante — POO (GCET1065)

Sistema desenvolvido em Java para a disciplina de **Programação Orientada a Objetos (GCET1065)**, modelando o fluxo operacional completo de um restaurante: atendimento em salão por regiões, pedidos agendados, entregas em domicílio com otimização de rota, devoluções de itens, pagamentos fracionados, emissão de ordens gerenciais e relatórios administrativos. Desenvolvido por: Luis Felipe, Gabriel Sódre e Marcus Felipe.

---

## Pilares de POO Aplicados

* **Abstração:** Classes abstratas (`Funcionario`, `ItemCardapio`, `FormaPagamento`) definem contratos base que não existem isoladamente no domínio real.
* **Herança:** Especialização de cargos (`Gerente`, `Garcom`, `GarcomChefe`, `GarcomBebida`, `Cozinheiro`, `ChefeCozinha`, `Manobrista`, `Seguranca`, `Entregador`, `Telefonista`), itens (`Prato`, `Bebida`) e pagamentos (`Dinheiro`, `Cartao`, `Cheque`).
* **Polimorfismo:** Sobrescrita de métodos (`getCargo()`, `getCategoria()`, `processar()`, `descricao()`) permitindo que listas genéricas (`List<Funcionario>`, `List<FormaPagamento>`) executem comportamentos específicos de cada subclasse.
* **Interfaces:** `ColetorDePedido` desacopla a criação de pedidos da hierarquia de funcionários — apenas `Garcom` (e `GarcomChefe`) e `Telefonista` implementam o contrato, impedindo que `GarcomBebida` colete pedidos.
* **Encapsulamento:** Atributos privados com validações nos setters (ex.: preço não negativo, quantidade maior que zero) e exposição controlada de coleções via `Collections.unmodifiableList()`.
* **Composição e Agregação:**
  * *Composição:* `Devolucao` dentro de `ItemPedido`; `Rota` dentro de `Entrega`; `Cardapio` e `Regiao` dentro de `Restaurante`.
  * *Agregação:* `Funcionario`, `Mesa`, `Garcom` e `Pedido` associados às estruturas superiores sem dependência de ciclo de vida.

---

## Regras de Negócio Implementadas

1. **Atendimento por Região:** Cada `Regiao` agrupa um conjunto de `Mesa`s e `Garcom`s responsáveis. O sistema valida se o garçom pertence à mesma região da mesa atendida.
2. **Separação de Serviço de Bebidas:** `GarcomBebida` serve exclusivamente itens do tipo `Bebida`, podendo registrá-las em horário distinto dos pratos (`servirBebidas()`).
3. **Disponibilidade por Dia da Semana:** Itens do `Cardapio` podem ser restritos a dias específicos (`DayOfWeek`). Pedidos imediatos ou agendados validam a disponibilidade do item na data do serviço.
4. **Agendamento de Pedidos:** Permite agendar pedidos para datas futuras (recusando datas passadas), ajustando o cálculo do tempo de atendimento para iniciar no horário agendado.
5. **Devolução de Itens:** Itens negados pelo cliente registram motivo e horário (`Devolucao`), zeram o subtotal cobrado no pedido e incrementam o contador histórico do item no cardápio.
6. **Logística de Entrega:** Agrupa pedidos do tipo `ENTREGA`, aloca um `Entregador` disponível, ordena os endereços na `Rota` e gerencia a disponibilidade do entregador entre a saída (`iniciar()`) e o retorno (`finalizar()`).
7. **Nota, Pagamento Misto e Manobrista:** A `Nota` aceita múltiplas formas de pagamento simultâneas (`Cartao`, `Dinheiro`, `Cheque`), calcula o tempo de permanência e, caso o cliente possua veículo cadastrado, aciona o `Gerente` para emitir uma `Ordem` ao `Manobrista`.
8. **Relatórios Gerenciais:**
   * Tempo médio de atendimento por garçom (identificando o mais eficiente).
   * Ranking de itens mais devolvidos ordenados de forma decrescente.

---

## Estrutura do Arquivo (`ProjetoFinal.java`)

| Seção | Classes / Enums | Responsabilidade |
| :--- | :--- | :--- |
| **Apoio e Enums** | `Formatador`, `TipoPedido`, `StatusPedido` | Formatação de moeda/datas e estados tipados do pedido |
| **Cliente** | `Cliente` | Dados de contato, endereço e placa de veículo |
| **Funcionários** | `Ordem`, `Funcionario`, `Gerente`, `Cozinheiro`, `ChefeCozinha`, `Seguranca`, `Manobrista`, `Entregador`, `ColetorDePedido`, `Garcom`, `GarcomChefe`, `GarcomBebida`, `Telefonista` | Hierarquia de cargos, coleta de pedidos e ordens internas |
| **Cardápio** | `ItemCardapio`, `Prato`, `Bebida`, `Cardapio` | Precificação, disponibilidade semanal e contagem de devoluções |
| **Pedidos** | `Devolucao`, `ItemPedido`, `Pedido` | Itens, cálculo de totais, horários de serviço e agendamento |
| **Salão** | `Mesa`, `Regiao` | Capacidade de ocupação e divisão de atendimento |
| **Pagamento** | `FormaPagamento`, `Dinheiro`, `Cartao`, `Cheque`, `Nota` | Validação de pagamentos e fechamento da conta |
| **Entrega** | `Rota`, `Entrega` | Roteirização e controle de saída/retorno do entregador |
| **Restaurante** | `Restaurante` | Orquestração central, liberação de veículos e relatórios |
| **Testes e Main** | `Testes`, `ProjetoFinal` | Suíte automatizada de asserções e cenários de demonstração |

---

## Como Compilar e Executar

### Pelo IntelliJ IDEA
1. Abra o projeto no IntelliJ IDEA.
2. Localize a classe `ProjetoFinal` (pacote `ProjetoFinal`).
3. Clique no ícone de **Run** (`Shift + F10`) ao lado do método `main`.

### Pelo Terminal (Linha de Comando)
A partir da pasta `src` do projeto, execute:

```bash
javac -encoding UTF-8 ProjetoFinal/ProjetoFinal.java
java ProjetoFinal.ProjetoFinal
```

A execução roda 6 cenários completos de simulação, emite os relatórios gerenciais e executa a suíte de testes unitários da classe `Testes` ao final.
