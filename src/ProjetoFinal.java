package ProjetoFinal;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// =====================================================================================
// SISTEMA DO RESTAURANTE - POO (GCET1065)
// Arquivo único com todas as classes. Para compilar e executar:
//     javac -encoding UTF-8 Projeto.java
//     java Projeto
// Ordem do arquivo: apoio -> enums -> pessoas -> cardápio -> pedidos -> pagamento ->
//                   entrega -> estrutura do restaurante -> testes -> main.
// =====================================================================================


// =====================================================================================
// CLASSE DE APOIO
// =====================================================================================

// CLASSE FORMATADOR
// Só tem métodos estáticos para formatar texto (dinheiro, tempo, data e hora).
// Existe para não repetir String.format em todas as classes que imprimem valores.
// Não aparece no diagrama porque não representa nada do domínio do restaurante.
class Formatador {

    // Padrões de data usados em todo o sistema.
    private static final DateTimeFormatter PADRAO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final DateTimeFormatter PADRAO_HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

    // Construtor privado: ninguém precisa criar objetos desta classe.
    private Formatador() {
    }

    // Transforma 51.0 em "R$ 51.00" (sempre duas casas decimais).
    public static String moeda(double valor) {
        return String.format("R$ %.2f", valor);
    }

    // Transforma uma Duration em texto, por exemplo "30 min 0 s".
    public static String duracao(Duration duracao) {
        long minutos = duracao.toMinutes();
        long segundos = duracao.getSeconds() % 60;
        return minutos + " min " + segundos + " s";
    }

    // Transforma LocalDateTime em "dd/MM/yyyy HH:mm:ss".
    public static String dataHora(LocalDateTime dataHora) {
        return dataHora.format(PADRAO_DATA_HORA);
    }

    // Transforma LocalDateTime só na hora, "HH:mm:ss".
    public static String hora(LocalDateTime dataHora) {
        return dataHora.format(PADRAO_HORA);
    }
}


// =====================================================================================
// ENUMS
// =====================================================================================

// ENUM TIPO PEDIDO
// Substitui o String "Mesa"/"Entrega" do código antigo.
// Com enum não existe erro de digitação: só dá para usar um dos dois valores.
enum TipoPedido {
    MESA,     // pedido servido no restaurante
    ENTREGA   // pedido levado até o endereço do cliente
}

// ENUM STATUS PEDIDO
// Etapas pelas quais um pedido passa.
enum StatusPedido {
    EM_PREPARO,  // pedido coletado, cozinha trabalhando
    SERVIDO,     // pedido de mesa já entregue ao cliente
    EM_ENTREGA,  // pedido de entrega que saiu com o entregador
    ENTREGUE     // pedido de entrega que chegou ao cliente
}


// =====================================================================================
// CLIENTE
// =====================================================================================

// CLASSE CLIENTE
// Quem faz o pedido. Guarda os dados de contato e a placa do veículo
// (usada quando a nota é emitida e o manobrista precisa buscar o carro).
class Cliente {

    // Atributos privados: só são acessados pelos métodos get/set (encapsulamento).
    private String nome;
    private String telefone;
    private String enderecoEntrega;
    private String placaVeiculo;

    // Construtor completo.
    public Cliente(String nome, String telefone, String enderecoEntrega, String placaVeiculo) {
        this.nome = nome;
        this.telefone = telefone;
        this.enderecoEntrega = enderecoEntrega;
        this.placaVeiculo = placaVeiculo;
    }

    // Construtor do código original (3 parâmetros): reaproveita o completo com placa vazia.
    public Cliente(String nome, String telefone, String enderecoEntrega) {
        this(nome, telefone, enderecoEntrega, "");
    }

    public String getNome() {
        return nome;
    }

    public String getTelefone() {
        return telefone;
    }

    public String getEnderecoEntrega() {
        return enderecoEntrega;
    }

    public String getPlacaVeiculo() {
        return placaVeiculo;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public void setEnderecoEntrega(String enderecoEntrega) {
        this.enderecoEntrega = enderecoEntrega;
    }

    public void setPlacaVeiculo(String placaVeiculo) {
        this.placaVeiculo = placaVeiculo;
    }

    // Diz se o cliente deixou um veículo no restaurante.
    public boolean temVeiculo() {
        return placaVeiculo != null && !placaVeiculo.trim().isEmpty();
    }
}


// =====================================================================================
// FUNCIONÁRIOS
// =====================================================================================

// CLASSE ORDEM
// Uma ordem emitida pelo gerente para um funcionário.
// Associações do diagrama: Gerente "emite" Ordem e a Ordem é "destinada a" um Funcionario.
class Ordem {

    private String descricao;
    private LocalDateTime emitidaEm;
    private Gerente emissor;
    private Funcionario destinatario;

    // A data de emissão é preenchida automaticamente com o momento da criação.
    public Ordem(Gerente emissor, Funcionario destinatario, String descricao) {
        this.emissor = emissor;
        this.destinatario = destinatario;
        this.descricao = descricao;
        this.emitidaEm = LocalDateTime.now();
    }

    public String getDescricao() {
        return descricao;
    }

    public LocalDateTime getEmitidaEm() {
        return emitidaEm;
    }

    public Gerente getEmissor() {
        return emissor;
    }

    public Funcionario getDestinatario() {
        return destinatario;
    }
}

// CLASSE ABSTRATA FUNCIONARIO
// Reúne o que todo trabalhador do restaurante tem em comum (nome, cpf, matrícula e o
// recebimento de ordens). É abstrata porque não existe "funcionário genérico": todo
// funcionário é de um cargo específico (Gerente, Garcom, Cozinheiro...).
abstract class Funcionario {

    private String nome;
    private String cpf;
    private String matricula;

    // Ordens que o gerente já mandou para este funcionário.
    private List<Ordem> ordensRecebidas;

    public Funcionario(String nome, String cpf, String matricula) {
        this.nome = nome;
        this.cpf = cpf;
        this.matricula = matricula;
        this.ordensRecebidas = new ArrayList<>();
    }

    public String getNome() {
        return nome;
    }

    public String getCpf() {
        return cpf;
    }

    public String getMatricula() {
        return matricula;
    }

    // Devolve a lista "somente leitura": quem chamar não consegue apagar ordens por fora.
    public List<Ordem> getOrdensRecebidas() {
        return Collections.unmodifiableList(ordensRecebidas);
    }

    // Método do diagrama: o funcionário guarda a ordem e avisa na tela que recebeu.
    public void receberOrdem(Ordem ordem) {
        ordensRecebidas.add(ordem);
        System.out.println("[ORDEM] " + getCargo() + " " + nome + " recebeu: " + ordem.getDescricao());
    }

    // Método abstrato: cada cargo é obrigado a dizer qual é o seu nome de cargo.
    // Isso permite tratar todos como Funcionario e ainda assim cada um responder o seu (polimorfismo).
    public abstract String getCargo();
}

// CLASSE GERENTE
// Responsável pelo restaurante. Dele saem as ordens para os demais funcionários.
class Gerente extends Funcionario {

    // Ordens que este gerente já emitiu.
    private List<Ordem> ordensEmitidas;

    public Gerente(String nome, String cpf, String matricula) {
        super(nome, cpf, matricula);
        this.ordensEmitidas = new ArrayList<>();
    }

    public List<Ordem> getOrdensEmitidas() {
        return Collections.unmodifiableList(ordensEmitidas);
    }

    // Método do diagrama: cria a ordem, guarda como emitida e entrega para o destinatário.
    public Ordem emitirOrdem(Funcionario destinatario, String descricao) {
        Ordem ordem = new Ordem(this, destinatario, descricao);
        ordensEmitidas.add(ordem);
        destinatario.receberOrdem(ordem);
        return ordem;
    }

    @Override
    public String getCargo() {
        return "Gerente";
    }
}

// CLASSE COZINHEIRO
// Trabalha na cozinha. Só precisa informar o cargo; o resto vem de Funcionario.
class Cozinheiro extends Funcionario {

    public Cozinheiro(String nome, String cpf, String matricula) {
        super(nome, cpf, matricula);
    }

    @Override
    public String getCargo() {
        return "Cozinheiro";
    }
}

// CLASSE CHEFE DE COZINHA
// É um Cozinheiro (herança), mas com cargo próprio.
// Sobrescreve getCargo(): mesmo método, resposta diferente (polimorfismo).
class ChefeCozinha extends Cozinheiro {

    public ChefeCozinha(String nome, String cpf, String matricula) {
        super(nome, cpf, matricula);
    }

    @Override
    public String getCargo() {
        return "Chefe de Cozinha";
    }
}

// CLASSE SEGURANCA
// Faz a segurança do restaurante.
class Seguranca extends Funcionario {

    public Seguranca(String nome, String cpf, String matricula) {
        super(nome, cpf, matricula);
    }

    @Override
    public String getCargo() {
        return "Seguranca";
    }
}

// CLASSE MANOBRISTA
// Guarda os automóveis dos clientes.
class Manobrista extends Funcionario {

    public Manobrista(String nome, String cpf, String matricula) {
        super(nome, cpf, matricula);
    }

    // Método do diagrama: coloca o carro do cliente disponível na portaria.
    public void disponibilizarVeiculo(Cliente cliente) {
        if (cliente.temVeiculo()) {
            System.out.println("[MANOBRISTA] " + getNome() + " deixou o veiculo "
                    + cliente.getPlacaVeiculo() + " de " + cliente.getNome() + " na portaria.");
        }
    }

    @Override
    public String getCargo() {
        return "Manobrista";
    }
}

// CLASSE ENTREGADOR
// Leva os pedidos até o domicílio do cliente.
// O atributo "disponivel" controla se ele pode sair para uma nova entrega.
class Entregador extends Funcionario {

    private boolean disponivel;

    // Todo entregador começa disponível.
    public Entregador(String nome, String cpf, String matricula) {
        super(nome, cpf, matricula);
        this.disponivel = true;
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    public void setDisponivel(boolean disponivel) {
        this.disponivel = disponivel;
    }

    @Override
    public String getCargo() {
        return "Entregador";
    }
}

// INTERFACE COLETOR DE PEDIDO
// Contrato de "quem pode coletar pedidos". Garçom e Telefonista não têm a mesma
// superclasse de coleta, mas ambos assinam este contrato. Assim o Pedido guarda apenas
// um ColetorDePedido, sem precisar saber se foi garçom ou telefonista.
// GarcomBebida NÃO implementa esta interface, porque garçom de bebida não coleta pedidos.
interface ColetorDePedido {

    // Cria um pedido para o cliente informado.
    Pedido coletarPedido(Cliente cliente);

    // Nome de quem coletou (aparece no pedido e nos relatórios).
    String getNome();
}

// CLASSE GARCOM
// Atende as mesas de uma região e coleta pedidos (por isso implementa ColetorDePedido).
class Garcom extends Funcionario implements ColetorDePedido {

    // Todos os pedidos que este garçom coletou.
    private List<Pedido> pedidosColetados;

    public Garcom(String nome, String cpf, String matricula) {
        super(nome, cpf, matricula);
        this.pedidosColetados = new ArrayList<>();
    }

    public List<Pedido> getPedidosColetados() {
        return Collections.unmodifiableList(pedidosColetados);
    }

    // Implementação do contrato da interface: cria o pedido ligado ao cliente e a este garçom.
    @Override
    public Pedido coletarPedido(Cliente cliente) {
        Pedido pedido = new Pedido(cliente, this);
        pedidosColetados.add(pedido);
        return pedido;
    }

    // Conta quantos dos pedidos coletados já foram servidos.
    public int contarPedidosServidos() {
        int quantidade = 0;
        for (Pedido pedido : pedidosColetados) {
            if (pedido.foiServido()) {
                quantidade++;
            }
        }
        return quantidade;
    }

    // Tempo médio de atendimento dos pedidos servidos (usado no relatório para premiar garçons).
    public Duration calcularTempoMedioAtendimento() {
        int servidos = contarPedidosServidos();
        if (servidos == 0) {
            return Duration.ZERO;
        }
        Duration soma = Duration.ZERO;
        for (Pedido pedido : pedidosColetados) {
            if (pedido.foiServido()) {
                soma = soma.plus(pedido.calcularTempoAtendimento());
            }
        }
        return soma.dividedBy(servidos);
    }

    @Override
    public String getCargo() {
        return "Garcom";
    }
}

// CLASSE GARCOM CHEFE
// É um Garcom (coleta pedidos normalmente) que também chefia os demais garçons.
class GarcomChefe extends Garcom {

    // Garçons que ele chefia (associação "chefia" do diagrama).
    private List<Garcom> subordinados;

    public GarcomChefe(String nome, String cpf, String matricula) {
        super(nome, cpf, matricula);
        this.subordinados = new ArrayList<>();
    }

    public void adicionarSubordinado(Garcom garcom) {
        subordinados.add(garcom);
    }

    public List<Garcom> getSubordinados() {
        return Collections.unmodifiableList(subordinados);
    }

    @Override
    public String getCargo() {
        return "Garcom-chefe";
    }
}

// CLASSE GARCOM DE BEBIDA
// Só serve bebidas e NÃO coleta pedidos (regra do enunciado).
// Por isso herda direto de Funcionario e não de Garcom: se herdasse de Garcom,
// receberia coletarPedido() e quebraria a regra de negócio. (Mudança em relação ao diagrama.)
class GarcomBebida extends Funcionario {

    private int bebidasServidas;

    public GarcomBebida(String nome, String cpf, String matricula) {
        super(nome, cpf, matricula);
        this.bebidasServidas = 0;
    }

    public int getBebidasServidas() {
        return bebidasServidas;
    }

    // Serve as bebidas ainda não servidas do pedido, marcando o horário.
    // Regra da casa: bebida sai junto com o prato, então se usa o mesmo "momento" dos pratos.
    // Se o cliente quiser diferente (ex.: a bebida antes), basta chamar com outro momento.
    public int servirBebidas(Pedido pedido, LocalDateTime momento) {
        int servidas = 0;
        for (ItemPedido item : pedido.getItens()) {
            boolean ehBebida = item.getItemCardapio() instanceof Bebida;
            if (ehBebida && item.getServidoEm() == null) {
                item.setServidoEm(momento);
                servidas = servidas + item.getQuantidade();
            }
        }
        bebidasServidas = bebidasServidas + servidas;
        return servidas;
    }

    @Override
    public String getCargo() {
        return "Garcom de Bebida";
    }
}

// CLASSE TELEFONISTA
// Atende ligações e coleta pedidos (por isso implementa ColetorDePedido).
// Herda de Funcionario, igual no diagrama (no código antigo ela não herdava).
class Telefonista extends Funcionario implements ColetorDePedido {

    private List<Pedido> pedidosColetados;

    public Telefonista(String nome, String cpf, String matricula) {
        super(nome, cpf, matricula);
        this.pedidosColetados = new ArrayList<>();
    }

    public List<Pedido> getPedidosColetados() {
        return Collections.unmodifiableList(pedidosColetados);
    }

    @Override
    public Pedido coletarPedido(Cliente cliente) {
        Pedido pedido = new Pedido(cliente, this);
        pedidosColetados.add(pedido);
        return pedido;
    }

    @Override
    public String getCargo() {
        return "Telefonista";
    }
}


// =====================================================================================
// CARDÁPIO
// =====================================================================================

// CLASSE ABSTRATA ITEM CARDAPIO
// Tudo que o restaurante vende (Prato e Bebida) tem nome, preço e dias em que está disponível.
// É abstrata porque ninguém vende "um item qualquer": é sempre um prato ou uma bebida.
abstract class ItemCardapio {

    private String nome;
    private double preco;

    // Dias da semana em que o item pode ser pedido.
    // DayOfWeek é o enum pronto do Java (MONDAY, TUESDAY...), no lugar do "DiaSemana" do diagrama.
    private List<DayOfWeek> diasDisponiveis;

    // Quantas vezes este item já foi devolvido por clientes (alimenta o relatório de devoluções).
    private int totalDevolucoes;

    // Por padrão o item está disponível todos os dias; use limparDias() e adicionarDia() para restringir.
    public ItemCardapio(String nome, double preco) {
        this.nome = nome;
        this.preco = preco;
        this.diasDisponiveis = new ArrayList<>();
        for (DayOfWeek dia : DayOfWeek.values()) {
            this.diasDisponiveis.add(dia);
        }
        this.totalDevolucoes = 0;
    }

    public String getNome() {
        return nome;
    }

    public double getPreco() {
        return preco;
    }

    public int getTotalDevolucoes() {
        return totalDevolucoes;
    }

    public List<DayOfWeek> getDiasDisponiveis() {
        return Collections.unmodifiableList(diasDisponiveis);
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    // O preço não pode ser negativo: o setter protege o atributo.
    public void setPreco(double preco) {
        if (preco >= 0) {
            this.preco = preco;
        }
    }

    // Esvazia a lista de dias (usado antes de definir dias específicos).
    public void limparDias() {
        diasDisponiveis.clear();
    }

    // Libera o item em mais um dia da semana (sem repetir o mesmo dia).
    public void adicionarDia(DayOfWeek dia) {
        if (!diasDisponiveis.contains(dia)) {
            diasDisponiveis.add(dia);
        }
    }

    // Método do diagrama: diz se o item pode ser pedido no dia informado.
    public boolean estaDisponivel(DayOfWeek dia) {
        return diasDisponiveis.contains(dia);
    }

    // Chamado pelo ItemPedido quando o cliente devolve este item.
    public void registrarDevolucao() {
        totalDevolucoes++;
    }

    // Método abstrato: Prato e Bebida dizem qual é a sua categoria (polimorfismo).
    public abstract String getCategoria();
}

// CLASSE PRATO
// Um item de comida do cardápio. Reaproveita tudo de ItemCardapio.
class Prato extends ItemCardapio {

    public Prato(String nome, double preco) {
        super(nome, preco);
    }

    @Override
    public String getCategoria() {
        return "Prato";
    }
}

// CLASSE BEBIDA
// Um item de bebida do cardápio. Reaproveita tudo de ItemCardapio.
// Existe separada de Prato porque quem serve bebida é o GarcomBebida.
class Bebida extends ItemCardapio {

    public Bebida(String nome, double preco) {
        super(nome, preco);
    }

    @Override
    public String getCategoria() {
        return "Bebida";
    }
}

// CLASSE CARDAPIO
// Reúne os itens (pratos e bebidas) que o restaurante vende.
// Agregação: os itens são criados fora e apenas colocados aqui dentro.
class Cardapio {

    private List<ItemCardapio> itens;

    public Cardapio() {
        this.itens = new ArrayList<>();
    }

    public void adicionarItem(ItemCardapio item) {
        itens.add(item);
    }

    public List<ItemCardapio> getItens() {
        return Collections.unmodifiableList(itens);
    }

    // Mostra só os itens que podem ser pedidos no dia informado.
    public void exibirDoDia(DayOfWeek dia) {
        System.out.println("\n========== CARDAPIO (" + dia + ") ==========");
        for (ItemCardapio item : itens) {
            if (item.estaDisponivel(dia)) {
                System.out.println("[" + item.getCategoria() + "] " + item.getNome()
                        + " - " + Formatador.moeda(item.getPreco()));
            }
        }
    }
}


// =====================================================================================
// PEDIDOS
// =====================================================================================

// CLASSE DEVOLUCAO
// Registra que um item foi negado pelo cliente (ex.: "filé mal passado").
// Só existe dentro de um ItemPedido (composição): sem o item, a devolução não faz sentido.
class Devolucao {

    private String motivo;
    private LocalDateTime data;

    // A data é preenchida automaticamente com o momento da devolução.
    public Devolucao(String motivo) {
        this.motivo = motivo;
        this.data = LocalDateTime.now();
    }

    public String getMotivo() {
        return motivo;
    }

    public LocalDateTime getData() {
        return data;
    }
}

// CLASSE ITEM PEDIDO
// Uma linha do pedido: "2x Prato Executivo". Liga o pedido a um item do cardápio
// e guarda a quantidade, o horário em que foi servido e uma possível devolução.
class ItemPedido {

    private int quantidade;
    private LocalDateTime servidoEm;
    private ItemCardapio itemCardapio;

    // Composição: a Devolucao é criada dentro do ItemPedido e vive só com ele (0..1).
    private Devolucao devolucao;

    public ItemPedido(int quantidade, ItemCardapio itemCardapio) {
        // Um item com quantidade zero ou sem produto não faz sentido, então se recusa a ser criado.
        if (quantidade <= 0 || itemCardapio == null) {
            throw new IllegalArgumentException("Item invalido: quantidade deve ser maior que zero e o item nao pode ser nulo.");
        }
        this.quantidade = quantidade;
        this.itemCardapio = itemCardapio;
        this.servidoEm = null;
        this.devolucao = null;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public LocalDateTime getServidoEm() {
        return servidoEm;
    }

    public ItemCardapio getItemCardapio() {
        return itemCardapio;
    }

    public Devolucao getDevolucao() {
        return devolucao;
    }

    public void setServidoEm(LocalDateTime servidoEm) {
        this.servidoEm = servidoEm;
    }

    // Só aceita quantidade válida (maior que zero).
    public void setQuantidade(int quantidade) {
        if (quantidade > 0) {
            this.quantidade = quantidade;
        }
    }

    // O cliente negou o item. Cria a Devolucao e avisa o cardápio para contar no relatório.
    // Devolve false se este item já tinha sido devolvido antes.
    public boolean devolver(String motivo) {
        if (devolucao != null) {
            return false;
        }
        devolucao = new Devolucao(motivo);
        itemCardapio.registrarDevolucao();
        return true;
    }

    public boolean foiDevolvido() {
        return devolucao != null;
    }

    // Método do diagrama. Premissa: item devolvido não é cobrado, então vale zero.
    public double subtotal() {
        if (foiDevolvido()) {
            return 0;
        }
        return quantidade * itemCardapio.getPreco();
    }
}

// CLASSE PEDIDO
// Pedido de um cliente, coletado por um garçom ou pela telefonista.
// Pode ser servido imediatamente ou agendado, na mesa ou entregue em domicílio.
class Pedido {

    // Atributo ESTÁTICO: pertence à classe, não a cada objeto. Garante que o id nunca se repita,
    // não importa quem coletou o pedido (corrige o id duplicado do código antigo).
    private static int proximoId = 1;

    private int id;
    private LocalDateTime dataHora;
    private LocalDateTime dataHoraAgendada;
    private LocalDateTime horaServido;
    private TipoPedido tipo;
    private StatusPedido status;
    private String enderecoEntrega;

    private Cliente cliente;
    private ColetorDePedido coletor;   // garçom OU telefonista (interface)
    private Mesa mesa;                 // 0..1: só existe em pedido de mesa
    private List<ItemPedido> itens;    // composição: os itens vivem dentro do pedido

    public Pedido(Cliente cliente, ColetorDePedido coletor) {
        if (cliente == null || coletor == null) {
            throw new IllegalArgumentException("Pedido precisa de cliente e de quem coletou.");
        }
        this.id = proximoId;
        proximoId++;
        this.cliente = cliente;
        this.coletor = coletor;
        this.dataHora = LocalDateTime.now();
        this.dataHoraAgendada = null;
        this.horaServido = null;
        this.tipo = TipoPedido.MESA;          // cenário mais comum
        this.status = StatusPedido.EM_PREPARO;
        this.enderecoEntrega = "";
        this.mesa = null;
        this.itens = new ArrayList<>();
    }

    // GETTERS

    public int getId() {
        return id;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public LocalDateTime getDataHoraAgendada() {
        return dataHoraAgendada;
    }

    public LocalDateTime getHoraServido() {
        return horaServido;
    }

    public TipoPedido getTipo() {
        return tipo;
    }

    public StatusPedido getStatus() {
        return status;
    }

    public String getEnderecoEntrega() {
        return enderecoEntrega;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public ColetorDePedido getColetor() {
        return coletor;
    }

    public Mesa getMesa() {
        return mesa;
    }

    // Lista "somente leitura": para incluir itens é obrigatório usar adicionarItem().
    public List<ItemPedido> getItens() {
        return Collections.unmodifiableList(itens);
    }

    // SETTERS

    public void setStatus(StatusPedido status) {
        this.status = status;
    }

    // Permite ajustar o horário de coleta (usado na demonstração para simular o tempo passando).
    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    // MÉTODOS DE REGRA DE NEGÓCIO

    // Agenda o pedido para outro dia/horário. Recusa datas que já passaram.
    public boolean agendarPara(LocalDateTime data) {
        if (data.isBefore(LocalDateTime.now())) {
            return false;
        }
        this.dataHoraAgendada = data;
        return true;
    }

    // Pedido servido em uma mesa do restaurante.
    public void definirParaMesa(Mesa mesa) {
        this.tipo = TipoPedido.MESA;
        this.mesa = mesa;
        this.enderecoEntrega = "";
    }

    // Pedido entregue em domicílio. Se nenhum endereço for informado, usa o endereço do cliente.
    public void definirParaEntrega(String endereco) {
        this.tipo = TipoPedido.ENTREGA;
        this.mesa = null;
        if (endereco == null || endereco.trim().isEmpty()) {
            this.enderecoEntrega = cliente.getEnderecoEntrega();
        } else {
            this.enderecoEntrega = endereco;
        }
    }

    // Dia da semana em que o pedido será servido: o dia agendado ou o dia do pedido.
    private DayOfWeek getDiaDoServico() {
        if (dataHoraAgendada != null) {
            return dataHoraAgendada.getDayOfWeek();
        }
        return dataHora.getDayOfWeek();
    }

    // Adiciona um item, mas só se ele estiver disponível no dia do serviço (regra do cardápio).
    // Devolve false quando o item não pode ser pedido.
    public boolean adicionarItem(ItemPedido item) {
        if (!item.getItemCardapio().estaDisponivel(getDiaDoServico())) {
            return false;
        }
        itens.add(item);
        return true;
    }

    // Calcula o valor total do pedido (itens devolvidos valem zero).
    public double calcularTotal() {
        double total = 0;
        for (ItemPedido item : itens) {
            total = total + item.subtotal();
        }
        return total;
    }

    // Marca o pedido como servido (mesa) ou entregue (entrega) em um momento específico.
    // Itens que ainda não tinham horário de servido (ex.: pratos) recebem este momento.
    public void registrarServido(LocalDateTime momento) {
        this.horaServido = momento;
        for (ItemPedido item : itens) {
            if (item.getServidoEm() == null) {
                item.setServidoEm(momento);
            }
        }
        if (tipo == TipoPedido.ENTREGA) {
            this.status = StatusPedido.ENTREGUE;
        } else {
            this.status = StatusPedido.SERVIDO;
        }
    }

    // Mesma coisa, usando o momento atual.
    public void registrarServido() {
        registrarServido(LocalDateTime.now());
    }

    public boolean foiServido() {
        return horaServido != null;
    }

    // Método do diagrama. Tempo entre o início do atendimento e o servido/entregue.
    // Premissa: em pedido agendado, o relógio começa na hora agendada, não na hora da coleta.
    public Duration calcularTempoAtendimento() {
        if (horaServido == null) {
            return Duration.ZERO;
        }
        LocalDateTime inicio = dataHora;
        if (dataHoraAgendada != null) {
            inicio = dataHoraAgendada;
        }
        return Duration.between(inicio, horaServido);
    }

    // Exibe todas as informações do pedido no console.
    public void exibirPedido() {
        System.out.println("\n========== PEDIDO ==========");
        System.out.println("Numero: " + id);
        System.out.println("Cliente: " + cliente.getNome());
        System.out.println("Telefone: " + cliente.getTelefone());
        System.out.println("Coletado por: " + coletor.getNome());
        System.out.println("Tipo: " + tipo);
        System.out.println("Status: " + status);
        System.out.println("Data: " + Formatador.dataHora(dataHora));

        if (dataHoraAgendada != null) {
            System.out.println("Agendado para: " + Formatador.dataHora(dataHoraAgendada));
        }
        if (tipo == TipoPedido.MESA && mesa != null) {
            System.out.println("Mesa: " + mesa.getNumero());
        }
        if (tipo == TipoPedido.ENTREGA) {
            System.out.println("Endereco: " + enderecoEntrega);
        }

        System.out.println("\nItens:");
        for (ItemPedido item : itens) {
            String linha = item.getQuantidade() + "x " + item.getItemCardapio().getNome()
                    + " - " + Formatador.moeda(item.subtotal());
            // Mostra o horário em que cada item foi servido (bebida pode sair em horário diferente).
            if (item.getServidoEm() != null) {
                linha = linha + " (servido as " + Formatador.hora(item.getServidoEm()) + ")";
            }
            if (item.foiDevolvido()) {
                linha = linha + " [DEVOLVIDO: " + item.getDevolucao().getMotivo() + "]";
            }
            System.out.println(linha);
        }

        System.out.println("----------------------------");
        System.out.println("TOTAL: " + Formatador.moeda(calcularTotal()));
        if (foiServido()) {
            System.out.println("Tempo de atendimento: " + Formatador.duracao(calcularTempoAtendimento()));
        }
        System.out.println("============================");
    }
}


// =====================================================================================
// ESTRUTURA DO SALÃO
// =====================================================================================

// CLASSE MESA
// Mesa do restaurante, com número, capacidade e os clientes sentados nela (associação "ocupa").
class Mesa {

    private int numero;
    private int capacidade;
    private List<Cliente> clientes;

    public Mesa(int numero, int capacidade) {
        this.numero = numero;
        this.capacidade = capacidade;
        this.clientes = new ArrayList<>();
    }

    public int getNumero() {
        return numero;
    }

    public int getCapacidade() {
        return capacidade;
    }

    public List<Cliente> getClientes() {
        return Collections.unmodifiableList(clientes);
    }

    // Senta um cliente na mesa. Falha (false) se a mesa estiver cheia ou o cliente já estiver nela.
    public boolean ocupar(Cliente cliente) {
        if (clientes.size() >= capacidade || clientes.contains(cliente)) {
            return false;
        }
        clientes.add(cliente);
        return true;
    }

    // Libera a mesa: todos os clientes saem.
    public void liberar() {
        clientes.clear();
    }

    public boolean estaLivre() {
        return clientes.isEmpty();
    }
}

// CLASSE REGIAO
// Cada região do restaurante define um conjunto de mesas e o conjunto de garçons que as servem.
// Agregação: mesas e garçons existem fora da região e são apenas associados a ela.
class Regiao {

    private String nome;
    private List<Mesa> mesas;
    private List<Garcom> garcons;

    public Regiao(String nome) {
        this.nome = nome;
        this.mesas = new ArrayList<>();
        this.garcons = new ArrayList<>();
    }

    public String getNome() {
        return nome;
    }

    public void adicionarMesa(Mesa mesa) {
        mesas.add(mesa);
    }

    // Aceita Garcom e também GarcomChefe, porque GarcomChefe é um Garcom.
    public void adicionarGarcom(Garcom garcom) {
        garcons.add(garcom);
    }

    public List<Mesa> getMesas() {
        return Collections.unmodifiableList(mesas);
    }

    public List<Garcom> getGarcons() {
        return Collections.unmodifiableList(garcons);
    }
}


// =====================================================================================
// PAGAMENTO E NOTA
// =====================================================================================

// CLASSE ABSTRATA FORMA PAGAMENTO
// Define o que toda forma de pagamento precisa ter: um valor e um jeito de processar.
// Cada forma (Dinheiro, Cartao, Cheque) processa de um jeito, por isso o método é abstrato.
abstract class FormaPagamento {

    // "protected" (como no diagrama): as subclasses enxergam o valor diretamente.
    protected double valor;

    public FormaPagamento(double valor) {
        this.valor = valor;
    }

    public double getValor() {
        return valor;
    }

    // Cada subclasse decide se o pagamento é aceito (true) ou recusado (false).
    public abstract boolean processar();

    // Texto curto para mostrar na nota.
    public abstract String descricao();
}

// CLASSE DINHEIRO
// Pagamento em espécie: aceito se o valor for positivo.
class Dinheiro extends FormaPagamento {

    public Dinheiro(double valor) {
        super(valor);
    }

    @Override
    public boolean processar() {
        return valor > 0;
    }

    @Override
    public String descricao() {
        return "Dinheiro: " + Formatador.moeda(valor);
    }
}

// CLASSE CARTAO
// Pagamento no cartão de crédito. Guarda os 4 últimos dígitos.
// Regra simples do trabalho: aprovado se o valor for positivo e os 4 dígitos estiverem preenchidos.
class Cartao extends FormaPagamento {

    private String ultimosDigitos;

    public Cartao(double valor, String ultimosDigitos) {
        super(valor);
        this.ultimosDigitos = ultimosDigitos;
    }

    public String getUltimosDigitos() {
        return ultimosDigitos;
    }

    @Override
    public boolean processar() {
        return valor > 0 && ultimosDigitos != null && ultimosDigitos.length() == 4;
    }

    @Override
    public String descricao() {
        return "Cartao final " + ultimosDigitos + ": " + Formatador.moeda(valor);
    }
}

// CLASSE CHEQUE
// Pagamento em cheque. Guarda o número do cheque.
// Regra simples do trabalho: aceito se o valor for positivo e o número estiver preenchido.
class Cheque extends FormaPagamento {

    private String numeroCheque;

    public Cheque(double valor, String numeroCheque) {
        super(valor);
        this.numeroCheque = numeroCheque;
    }

    public String getNumeroCheque() {
        return numeroCheque;
    }

    @Override
    public boolean processar() {
        return valor > 0 && numeroCheque != null && !numeroCheque.trim().isEmpty();
    }

    @Override
    public String descricao() {
        return "Cheque n. " + numeroCheque + ": " + Formatador.moeda(valor);
    }
}

// CLASSE NOTA
// Conta emitida ao cliente para pagamento. Reúne um ou mais pedidos (agregação)
// e uma ou mais formas de pagamento (composição), então o cliente pode pagar parte em cartão e parte em dinheiro.
// Mostra o período de permanência do cliente e o tempo médio de atendimento dos pedidos.
class Nota {

    private LocalDateTime entrada;
    private LocalDateTime saida;   // fica nula até a nota ser emitida
    private List<Pedido> pedidos;
    private List<FormaPagamento> pagamentos;

    public Nota(LocalDateTime entrada) {
        this.entrada = entrada;
        this.saida = null;
        this.pedidos = new ArrayList<>();
        this.pagamentos = new ArrayList<>();
    }

    public LocalDateTime getEntrada() {
        return entrada;
    }

    public LocalDateTime getSaida() {
        return saida;
    }

    public List<Pedido> getPedidos() {
        return Collections.unmodifiableList(pedidos);
    }

    public List<FormaPagamento> getPagamentos() {
        return Collections.unmodifiableList(pagamentos);
    }

    public void adicionarPedido(Pedido pedido) {
        pedidos.add(pedido);
    }

    public void registrarSaida(LocalDateTime saida) {
        this.saida = saida;
    }

    // Recebe QUALQUER FormaPagamento (Dinheiro, Cartao ou Cheque) e pede para ela se processar.
    // Cada uma responde do seu jeito (polimorfismo). Só pagamentos aceitos entram na nota.
    public boolean registrarPagamento(FormaPagamento forma) {
        if (forma.processar()) {
            pagamentos.add(forma);
            return true;
        }
        return false;
    }

    // Método do diagrama: soma o total de todos os pedidos da nota.
    public double total() {
        double soma = 0;
        for (Pedido pedido : pedidos) {
            soma = soma + pedido.calcularTotal();
        }
        return soma;
    }

    public double totalPago() {
        double soma = 0;
        for (FormaPagamento forma : pagamentos) {
            soma = soma + forma.getValor();
        }
        return soma;
    }

    // A pequena folga (0.001) evita erro de arredondamento do tipo double.
    public boolean estaPaga() {
        return totalPago() + 0.001 >= total();
    }

    // Método do diagrama: tempo entre a entrada e a saída do cliente.
    // Se a saída ainda não foi registrada, considera até agora.
    public Duration calcularPermanencia() {
        LocalDateTime fim = saida;
        if (fim == null) {
            fim = LocalDateTime.now();
        }
        return Duration.between(entrada, fim);
    }

    // Método do diagrama: média do tempo de atendimento dos pedidos servidos desta nota.
    public Duration calcularTempoMedioAtendimento() {
        Duration soma = Duration.ZERO;
        int servidos = 0;
        for (Pedido pedido : pedidos) {
            if (pedido.foiServido()) {
                soma = soma.plus(pedido.calcularTempoAtendimento());
                servidos++;
            }
        }
        if (servidos == 0) {
            return Duration.ZERO;
        }
        return soma.dividedBy(servidos);
    }

    public void exibir() {
        System.out.println("\n============== NOTA ==============");
        for (Pedido pedido : pedidos) {
            System.out.println("Pedido " + pedido.getId() + " (" + pedido.getCliente().getNome() + "): "
                    + Formatador.moeda(pedido.calcularTotal()));
        }
        System.out.println("Entrada: " + Formatador.dataHora(entrada));
        if (saida != null) {
            System.out.println("Saida:   " + Formatador.dataHora(saida));
        }
        System.out.println("Permanencia: " + Formatador.duracao(calcularPermanencia()));
        System.out.println("Tempo medio de atendimento: " + Formatador.duracao(calcularTempoMedioAtendimento()));
        System.out.println("----------------------------------");
        System.out.println("TOTAL: " + Formatador.moeda(total()));
        System.out.println("Pagamentos:");
        for (FormaPagamento forma : pagamentos) {
            System.out.println("  - " + forma.descricao());
        }
        if (estaPaga()) {
            System.out.println("Situacao: PAGA");
        } else {
            System.out.println("Situacao: PENDENTE");
        }
        System.out.println("==================================");
    }
}


// =====================================================================================
// ENTREGA
// =====================================================================================

// CLASSE ROTA
// Lista de endereços que o entregador percorre em uma saída.
// Composição: a Rota é criada dentro da Entrega e só existe com ela.
class Rota {

    private List<String> enderecosOrdenados;

    public Rota() {
        this.enderecosOrdenados = new ArrayList<>();
    }

    public void adicionarEndereco(String endereco) {
        enderecosOrdenados.add(endereco);
    }

    public List<String> getEnderecosOrdenados() {
        return Collections.unmodifiableList(enderecosOrdenados);
    }

    // Método do diagrama. Premissa: sem mapa real, ordenamos os endereços em ordem alfabética,
    // o que agrupa endereços da mesma rua/avenida e evita idas e vindas.
    // Se um dia houver outro critério, só este método precisa mudar.
    public void otimizar() {
        Collections.sort(enderecosOrdenados);
    }
}

// CLASSE ENTREGA
// Uma saída do entregador com vários pedidos de entrega.
// Tem um Entregador, vários Pedidos (agregação) e uma Rota (composição).
class Entrega {

    private LocalDateTime saidaPrevista;
    private Entregador entregador;
    private Rota rota;
    private List<Pedido> pedidos;
    private boolean iniciada;

    public Entrega(Entregador entregador, LocalDateTime saidaPrevista) {
        this.entregador = entregador;
        this.saidaPrevista = saidaPrevista;
        this.rota = new Rota();   // composição: a rota nasce junto com a entrega
        this.pedidos = new ArrayList<>();
        this.iniciada = false;
    }

    public LocalDateTime getSaidaPrevista() {
        return saidaPrevista;
    }

    public Entregador getEntregador() {
        return entregador;
    }

    public Rota getRota() {
        return rota;
    }

    public List<Pedido> getPedidos() {
        return Collections.unmodifiableList(pedidos);
    }

    // Só aceita pedidos do tipo ENTREGA e só antes de a entrega sair.
    public boolean adicionarPedido(Pedido pedido) {
        if (iniciada || pedido.getTipo() != TipoPedido.ENTREGA) {
            return false;
        }
        pedidos.add(pedido);
        return true;
    }

    // O entregador sai: monta e otimiza a rota, marca os pedidos como "em entrega"
    // e deixa o entregador indisponível.
    public void iniciar() {
        if (iniciada) {
            return;
        }
        for (Pedido pedido : pedidos) {
            rota.adicionarEndereco(pedido.getEnderecoEntrega());
            pedido.setStatus(StatusPedido.EM_ENTREGA);
        }
        rota.otimizar();
        entregador.setDisponivel(false);
        iniciada = true;
    }

    // O entregador volta: todos os pedidos contam como entregues no momento informado
    // e ele fica disponível para a próxima saída.
    public void finalizar(LocalDateTime momento) {
        for (Pedido pedido : pedidos) {
            pedido.registrarServido(momento);
        }
        entregador.setDisponivel(true);
    }

    public void exibir() {
        System.out.println("\n========== ENTREGA ==========");
        System.out.println("Entregador: " + entregador.getNome());
        System.out.println("Saida prevista: " + Formatador.dataHora(saidaPrevista));
        System.out.println("Rota (na ordem de visita):");
        int parada = 1;
        for (String endereco : rota.getEnderecosOrdenados()) {
            System.out.println("  " + parada + ". " + endereco);
            parada++;
        }
        System.out.println("=============================");
    }
}


// =====================================================================================
// RESTAURANTE
// =====================================================================================

// CLASSE RESTAURANTE
// Classe central: reúne cardápio, regiões e funcionários e coordena as regras que envolvem
// vários objetos (criar entrega, emitir nota e emitir relatórios).
class Restaurante {

    private String nome;
    private String endereco;

    // Composição: o cardápio e as regiões nascem e morrem com o restaurante.
    private Cardapio cardapio;
    private List<Regiao> regioes;

    // Agregação: os funcionários existem por conta própria e são "contratados".
    private List<Funcionario> funcionarios;

    public Restaurante(String nome, String endereco) {
        this.nome = nome;
        this.endereco = endereco;
        this.cardapio = new Cardapio();
        this.regioes = new ArrayList<>();
        this.funcionarios = new ArrayList<>();
    }

    public String getNome() {
        return nome;
    }

    public String getEndereco() {
        return endereco;
    }

    public Cardapio getCardapio() {
        return cardapio;
    }

    public List<Regiao> getRegioes() {
        return Collections.unmodifiableList(regioes);
    }

    public List<Funcionario> getFuncionarios() {
        return Collections.unmodifiableList(funcionarios);
    }

    public void adicionarRegiao(Regiao regiao) {
        regioes.add(regiao);
    }

    // Aceita qualquer tipo de funcionário (polimorfismo): Gerente, Garcom, Manobrista...
    public void contratar(Funcionario funcionario) {
        funcionarios.add(funcionario);
    }

    // REGRA DE REGIÃO

    // Regra do enunciado: garçons atendem conforme a região.
    // Diz se o garçom e a mesa pertencem à mesma região.
    public boolean garcomAtendeMesa(Garcom garcom, Mesa mesa) {
        for (Regiao regiao : regioes) {
            if (regiao.getMesas().contains(mesa) && regiao.getGarcons().contains(garcom)) {
                return true;
            }
        }
        return false;
    }

    // ENTREGAS

    // Procura o primeiro entregador disponível. Devolve null se todos estiverem ocupados.
    public Entregador buscarEntregadorDisponivel() {
        for (Funcionario funcionario : funcionarios) {
            if (funcionario instanceof Entregador) {
                Entregador entregador = (Entregador) funcionario;
                if (entregador.isDisponivel()) {
                    return entregador;
                }
            }
        }
        return null;
    }

    // Monta uma entrega com o entregador disponível e os pedidos informados.
    // Devolve null se não houver entregador livre.
    public Entrega criarEntrega(List<Pedido> pedidos, LocalDateTime saidaPrevista) {
        Entregador entregador = buscarEntregadorDisponivel();
        if (entregador == null) {
            return null;
        }
        Entrega entrega = new Entrega(entregador, saidaPrevista);
        for (Pedido pedido : pedidos) {
            entrega.adicionarPedido(pedido);
        }
        return entrega;
    }

    // NOTA E VEÍCULO

    private Gerente buscarGerente() {
        for (Funcionario funcionario : funcionarios) {
            if (funcionario instanceof Gerente) {
                return (Gerente) funcionario;
            }
        }
        return null;
    }

    private Manobrista buscarManobrista() {
        for (Funcionario funcionario : funcionarios) {
            if (funcionario instanceof Manobrista) {
                return (Manobrista) funcionario;
            }
        }
        return null;
    }

    // Emite a nota: registra a saída do cliente, mostra a nota e então
    // (regra da casa) o gerente ordena ao manobrista que deixe o carro do cliente na portaria.
    public void emitirNota(Nota nota, Cliente cliente, LocalDateTime saida) {
        nota.registrarSaida(saida);
        nota.exibir();
        liberarVeiculo(cliente);
    }

    private void liberarVeiculo(Cliente cliente) {
        if (!cliente.temVeiculo()) {
            return;
        }
        Gerente gerente = buscarGerente();
        Manobrista manobrista = buscarManobrista();
        if (gerente == null || manobrista == null) {
            System.out.println("Aviso: sem gerente ou manobrista para liberar o veiculo.");
            return;
        }
        gerente.emitirOrdem(manobrista, "Colocar na portaria o veiculo " + cliente.getPlacaVeiculo()
                + " de " + cliente.getNome());
        manobrista.disponibilizarVeiculo(cliente);
    }

    // RELATÓRIOS

    // Método do diagrama: emite as duas listagens pedidas no enunciado.
    public void emitirRelatorios() {
        relatorioTempoMedioPorGarcom();
        relatorioItensMaisDevolvidos();
    }

    // Relatório (a): tempo médio de atendimento por garçom, para premiar o mais eficiente.
    private void relatorioTempoMedioPorGarcom() {
        System.out.println("\n===== RELATORIO: TEMPO MEDIO DE ATENDIMENTO POR GARCOM =====");
        Garcom melhor = null;
        Duration melhorMedia = Duration.ZERO;

        for (Regiao regiao : regioes) {
            for (Garcom garcom : regiao.getGarcons()) {
                int servidos = garcom.contarPedidosServidos();
                if (servidos == 0) {
                    System.out.println(garcom.getNome() + " (" + regiao.getNome() + "): sem pedidos servidos");
                } else {
                    Duration media = garcom.calcularTempoMedioAtendimento();
                    System.out.println(garcom.getNome() + " (" + regiao.getNome() + "): "
                            + Formatador.duracao(media) + " em " + servidos + " pedido(s)");
                    // Guarda o garçom com a MENOR média (o mais rápido).
                    if (melhor == null || media.compareTo(melhorMedia) < 0) {
                        melhor = garcom;
                        melhorMedia = media;
                    }
                }
            }
        }

        if (melhor != null) {
            System.out.println("Garcom mais eficiente (candidato ao premio): " + melhor.getNome());
        }
        System.out.println("=============================================================");
    }

    // Relatório (b): itens (pratos e bebidas) mais devolvidos, do mais para o menos devolvido.
    private void relatorioItensMaisDevolvidos() {
        System.out.println("\n===== RELATORIO: ITENS MAIS DEVOLVIDOS =====");

        // Cópia da lista, para ordenar sem mexer na ordem do cardápio.
        List<ItemCardapio> ordenados = new ArrayList<>(cardapio.getItens());

        // Ordenação "bolha": compara vizinhos e troca quando o da frente foi devolvido menos vezes.
        for (int i = 0; i < ordenados.size() - 1; i++) {
            for (int j = 0; j < ordenados.size() - 1 - i; j++) {
                if (ordenados.get(j).getTotalDevolucoes() < ordenados.get(j + 1).getTotalDevolucoes()) {
                    ItemCardapio temporario = ordenados.get(j);
                    ordenados.set(j, ordenados.get(j + 1));
                    ordenados.set(j + 1, temporario);
                }
            }
        }

        boolean houveDevolucao = false;
        for (ItemCardapio item : ordenados) {
            if (item.getTotalDevolucoes() > 0) {
                System.out.println("[" + item.getCategoria() + "] " + item.getNome()
                        + ": " + item.getTotalDevolucoes() + " devolucao(oes)");
                houveDevolucao = true;
            }
        }
        if (!houveDevolucao) {
            System.out.println("Nenhuma devolucao registrada.");
        }
        System.out.println("============================================");
    }
}


// =====================================================================================
// TESTES
// =====================================================================================

// CLASSE TESTES
// A apresentação final pede "execução dos testes". Em vez de usar uma biblioteca externa,
// os testes são feitos aqui com um método simples: verificar(descrição, condição).
// Cada teste cria seus próprios objetos, então não depende do cenário do main.
class Testes {

    private static int passaram = 0;
    private static int falharam = 0;

    // Registra e imprime o resultado de um teste.
    private static void verificar(String descricao, boolean condicao) {
        if (condicao) {
            passaram++;
            System.out.println("[PASSOU] " + descricao);
        } else {
            falharam++;
            System.out.println("[FALHOU] " + descricao);
        }
    }

    // Compara dois valores double com uma pequena tolerância.
    private static boolean iguais(double a, double b) {
        return Math.abs(a - b) < 0.001;
    }

    public static void executar() {
        System.out.println("\n############ EXECUCAO DOS TESTES ############");

        Cliente cliente = new Cliente("Cliente Teste", "(75) 90000-0000", "Rua Teste, 1");
        Garcom garcom = new Garcom("Garcom Teste", "000", "T1");
        Prato prato = new Prato("Prato Teste", 25.50);
        Bebida bebida = new Bebida("Bebida Teste", 8.00);

        // ---- Pedido, itens e devolução ----
        Pedido pedido = garcom.coletarPedido(cliente);
        ItemPedido item1 = new ItemPedido(2, prato);
        ItemPedido item2 = new ItemPedido(1, bebida);
        pedido.adicionarItem(item1);
        pedido.adicionarItem(item2);
        verificar("Total do pedido = 2x25.50 + 8.00 = 59.00", iguais(pedido.calcularTotal(), 59.00));

        item2.devolver("teste");
        verificar("Item devolvido nao e cobrado (total passa a 51.00)", iguais(pedido.calcularTotal(), 51.00));
        verificar("O mesmo item nao pode ser devolvido duas vezes", !item2.devolver("de novo"));
        verificar("Devolucao e contada no item do cardapio", bebida.getTotalDevolucoes() == 1);

        boolean lancou = false;
        try {
            new ItemPedido(0, prato);
        } catch (IllegalArgumentException e) {
            lancou = true;
        }
        verificar("Item com quantidade zero e recusado", lancou);

        // ---- Ids e coletores ----
        Telefonista telefonista = new Telefonista("Telefonista Teste", "000", "T2");
        Pedido pedidoTelefone = telefonista.coletarPedido(cliente);
        verificar("Ids de pedidos sao unicos (garcom e telefonista)", pedido.getId() != pedidoTelefone.getId());
        verificar("Pedido guarda quem coletou", pedido.getColetor() == garcom && pedidoTelefone.getColetor() == telefonista);

        Object garcomBebida = new GarcomBebida("Bebida Teste", "000", "T3");
        verificar("Garcom de bebida NAO coleta pedidos (nao e ColetorDePedido)", !(garcomBebida instanceof ColetorDePedido));

        // ---- Disponibilidade por dia e agendamento ----
        DayOfWeek hoje = pedido.getDataHora().getDayOfWeek();
        Prato especial = new Prato("Especial de amanha", 10.00);
        especial.limparDias();
        especial.adicionarDia(hoje.plus(1));
        verificar("Item indisponivel hoje e recusado no pedido", !pedido.adicionarItem(new ItemPedido(1, especial)));

        Pedido agendado = garcom.coletarPedido(cliente);
        verificar("Agendar para o passado e recusado", !agendado.agendarPara(LocalDateTime.now().minusDays(1)));
        verificar("Agendar para o futuro e aceito", agendado.agendarPara(LocalDateTime.now().plusDays(1)));
        verificar("Item do dia seguinte e aceito em pedido agendado para amanha", agendado.adicionarItem(new ItemPedido(1, especial)));

        // ---- Tempo de atendimento ----
        LocalDateTime base = LocalDateTime.now();
        Pedido rapido = garcom.coletarPedido(cliente);
        rapido.setDataHora(base.minusMinutes(30));
        rapido.registrarServido(base);
        verificar("Tempo de atendimento = 30 minutos", rapido.calcularTempoAtendimento().toMinutes() == 30);

        Garcom garcom2 = new Garcom("Garcom Media", "000", "T4");
        Pedido a = garcom2.coletarPedido(cliente);
        a.setDataHora(base.minusMinutes(20));
        a.registrarServido(base);
        Pedido b = garcom2.coletarPedido(cliente);
        b.setDataHora(base.minusMinutes(40));
        b.registrarServido(base);
        verificar("Tempo medio do garcom (20 e 40 min) = 30 minutos", garcom2.calcularTempoMedioAtendimento().toMinutes() == 30);

        // ---- Mesa e região ----
        Mesa mesa = new Mesa(1, 1);
        verificar("Mesa aceita cliente dentro da capacidade", mesa.ocupar(cliente));
        verificar("Mesa lotada recusa outro cliente", !mesa.ocupar(new Cliente("Outro", "1", "x")));

        Restaurante restaurante = new Restaurante("Restaurante Teste", "Rua Teste, 2");
        Regiao regiao = new Regiao("Regiao Teste");
        regiao.adicionarMesa(mesa);
        regiao.adicionarGarcom(garcom);
        restaurante.adicionarRegiao(regiao);
        verificar("Garcom da regiao atende a mesa da regiao", restaurante.garcomAtendeMesa(garcom, mesa));
        verificar("Garcom de outra regiao nao atende a mesa", !restaurante.garcomAtendeMesa(garcom2, mesa));

        // ---- Entrega e rota ----
        Rota rota = new Rota();
        rota.adicionarEndereco("Rua B, 2");
        rota.adicionarEndereco("Avenida A, 1");
        rota.otimizar();
        verificar("Rota otimizada fica ordenada", rota.getEnderecosOrdenados().get(0).equals("Avenida A, 1"));

        Entregador entregador = new Entregador("Entregador Teste", "000", "T5");
        restaurante.contratar(entregador);
        Pedido pedidoEntrega = telefonista.coletarPedido(cliente);
        pedidoEntrega.definirParaEntrega("");
        verificar("Entrega sem endereco usa o endereco do cliente", pedidoEntrega.getEnderecoEntrega().equals("Rua Teste, 1"));

        List<Pedido> lista = new ArrayList<>();
        lista.add(pedidoEntrega);
        Entrega entrega = restaurante.criarEntrega(lista, LocalDateTime.now());
        verificar("Entrega e criada com entregador disponivel", entrega != null);
        entrega.iniciar();
        verificar("Entregador fica indisponivel durante a entrega", !entregador.isDisponivel());
        verificar("Sem entregador livre, nao cria nova entrega", restaurante.criarEntrega(lista, LocalDateTime.now()) == null);
        entrega.finalizar(LocalDateTime.now());
        verificar("Entregador volta a ficar disponivel", entregador.isDisponivel());
        verificar("Pedido de entrega termina como ENTREGUE", pedidoEntrega.getStatus() == StatusPedido.ENTREGUE);
        verificar("Pedido de mesa nao entra em Entrega", !new Entrega(entregador, LocalDateTime.now()).adicionarPedido(pedido));

        // ---- Nota e pagamento ----
        Nota nota = new Nota(LocalDateTime.now().minusMinutes(50));
        nota.adicionarPedido(pedido);
        verificar("Cartao valido e aceito", nota.registrarPagamento(new Cartao(30.00, "4321")));
        verificar("Cartao com digitos invalidos e recusado", !nota.registrarPagamento(new Cartao(10.00, "12")));
        verificar("Nota com pagamento parcial continua pendente", !nota.estaPaga());
        nota.registrarPagamento(new Dinheiro(21.00));
        verificar("Cartao + dinheiro quitam a nota (51.00)", nota.estaPaga());
        verificar("Cheque sem numero e recusado", !new Nota(LocalDateTime.now()).registrarPagamento(new Cheque(5.00, "")));

        // ---- Ordens e polimorfismo ----
        Gerente gerente = new Gerente("Gerente Teste", "000", "T6");
        Manobrista manobrista = new Manobrista("Manobrista Teste", "000", "T7");
        gerente.emitirOrdem(manobrista, "Ordem de teste");
        verificar("Funcionario recebe a ordem emitida pelo gerente", manobrista.getOrdensRecebidas().size() == 1);

        Funcionario chefe = new ChefeCozinha("Chefe Teste", "000", "T8");
        verificar("Polimorfismo: ChefeCozinha responde o seu proprio cargo", chefe.getCargo().equals("Chefe de Cozinha"));

        // ---- Resumo ----
        System.out.println("\nResultado: " + passaram + " passaram, " + falharam + " falharam.");
        System.out.println("#############################################");
    }
}


// =====================================================================================
// CLASSE PRINCIPAL
// =====================================================================================

// Roda o exemplo do Luis Felipe (o mesmo do código original) e depois estende o cenário
// com as demais regras do trabalho: devolução, bebida separada, agendamento, entregas,
// nota, ordem do gerente, relatórios e testes.
public class ProjetoFinal {

    public static void main(String[] args) {

        // "agora" é a referência de tempo do cenário.
        LocalDateTime agora = LocalDateTime.now();

        // ============ MONTAGEM DO RESTAURANTE ============

        Restaurante restaurante = new Restaurante("Sabor da Casa", "Av. Central, 100");

        // Funcionários: cada um é de uma subclasse diferente de Funcionario.
        Gerente gerente = new Gerente("Carlos", "111.111.111-11", "M001");
        ChefeCozinha chefeCozinha = new ChefeCozinha("Roberto", "222.222.222-22", "M002");
        Cozinheiro cozinheiro = new Cozinheiro("Sandra", "333.333.333-33", "M003");
        Manobrista manobrista = new Manobrista("Julio", "444.444.444-44", "M004");
        Seguranca seguranca = new Seguranca("Marcos", "555.555.555-55", "M005");
        GarcomChefe marta = new GarcomChefe("Marta", "666.666.666-66", "M006");
        Garcom garcom = new Garcom("João", "777.777.777-77", "M007");   // o garçom do exemplo original
        Garcom pedro = new Garcom("Pedro", "888.888.888-88", "M008");
        GarcomBebida anaBebida = new GarcomBebida("Ana", "999.999.999-99", "M009");
        Telefonista lia = new Telefonista("Lia", "101.101.101-01", "M010");
        Entregador paulo = new Entregador("Paulo", "202.202.202-02", "M011");

        // Contrata todos (o método aceita qualquer Funcionario).
        restaurante.contratar(gerente);
        restaurante.contratar(chefeCozinha);
        restaurante.contratar(cozinheiro);
        restaurante.contratar(manobrista);
        restaurante.contratar(seguranca);
        restaurante.contratar(marta);
        restaurante.contratar(garcom);
        restaurante.contratar(pedro);
        restaurante.contratar(anaBebida);
        restaurante.contratar(lia);
        restaurante.contratar(paulo);

        // A Marta é a garçom-chefe: chefia os outros garçons.
        marta.adicionarSubordinado(garcom);
        marta.adicionarSubordinado(pedro);

        // Regiões: cada uma com suas mesas e seus garçons.
        Regiao salao = new Regiao("Salao Principal");
        Mesa mesa1 = new Mesa(1, 4);
        Mesa mesa2 = new Mesa(2, 4);
        salao.adicionarMesa(mesa1);
        salao.adicionarMesa(mesa2);
        salao.adicionarGarcom(marta);
        salao.adicionarGarcom(garcom);

        Regiao varanda = new Regiao("Varanda");
        Mesa mesa3 = new Mesa(3, 2);
        varanda.adicionarMesa(mesa3);
        varanda.adicionarGarcom(pedro);

        restaurante.adicionarRegiao(salao);
        restaurante.adicionarRegiao(varanda);

        // Cardápio: os dois itens do exemplo original + alguns extras.
        Prato prato = new Prato("Prato Executivo", 25.50);
        Bebida bebida = new Bebida("Suco Natural 500ml", 8.00);
        Prato file = new Prato("File a Parmegiana", 38.90);
        Bebida refrigerante = new Bebida("Refrigerante", 6.00);

        // A feijoada só está disponível "amanhã" (dia da semana seguinte ao de hoje),
        // assim a demonstração sempre mostra a regra de disponibilidade por dia funcionando.
        DayOfWeek hoje = agora.toLocalDate().getDayOfWeek();
        Prato feijoada = new Prato("Feijoada", 42.00);
        feijoada.limparDias();
        feijoada.adicionarDia(hoje.plus(1));

        restaurante.getCardapio().adicionarItem(prato);
        restaurante.getCardapio().adicionarItem(bebida);
        restaurante.getCardapio().adicionarItem(file);
        restaurante.getCardapio().adicionarItem(refrigerante);
        restaurante.getCardapio().adicionarItem(feijoada);

        restaurante.getCardapio().exibirDoDia(hoje);

        // ============ CENARIO 1: O EXEMPLO ORIGINAL DO LUIS FELIPE ============

        System.out.println("\n##### CENARIO 1: PEDIDO DO LUIS FELIPE (exemplo original) #####");

        // Instanciação de cliente (igual ao original) + a placa do carro, usada na saída.
        Cliente cliente = new Cliente("Luis Felipe", "(75) 98675-5020", "Rua das Flores, 123");
        cliente.setPlacaVeiculo("ABC-1D23");

        // O cliente senta na mesa 1, que é atendida pelo garçom João (mesma região).
        mesa1.ocupar(cliente);
        if (!restaurante.garcomAtendeMesa(garcom, mesa1)) {
            System.out.println("Aviso: o garcom nao atende a regiao desta mesa.");
        }

        // Coleta e preenchimento do pedido (igual ao original).
        Pedido pedido = garcom.coletarPedido(cliente);
        pedido.definirParaMesa(mesa1);

        ItemPedido item1 = new ItemPedido(2, prato);
        ItemPedido item2 = new ItemPedido(1, bebida);

        pedido.adicionarItem(item1);
        pedido.adicionarItem(item2);

        // Exibição do resumo no console (igual ao original): 2x Prato Executivo + 1x Suco = R$ 59.00.
        pedido.exibirPedido();

        // A partir daqui simulamos o tempo passando: o pedido foi feito há 50 minutos.
        pedido.setDataHora(agora.minusMinutes(50));

        // Regra do cardápio: a feijoada não está disponível hoje, então o pedido recusa.
        boolean aceitou = pedido.adicionarItem(new ItemPedido(1, feijoada));
        if (!aceitou) {
            System.out.println("\nFeijoada nao esta disponivel hoje: item nao foi adicionado ao pedido.");
        }

        // Regra das bebidas: o cliente quis o suco ANTES do prato, então o garçom de bebida
        // serve às 30 min atrás; o prato sai depois, 20 min atrás.
        anaBebida.servirBebidas(pedido, agora.minusMinutes(30));
        pedido.registrarServido(agora.minusMinutes(20));

        // Regra de devolução: o cliente nega o suco (com açúcar). Item devolvido não é cobrado.
        item2.devolver("Suco veio com acucar");
        System.out.println("\n>>> Luis Felipe devolveu o suco. Pedido atualizado:");
        pedido.exibirPedido();

        // Outro pedido do João (cliente Paulo Neto, mesa 2) com filé devolvido, para o relatório.
        Cliente paulo2 = new Cliente("Paulo Neto", "(75) 98888-2222", "Rua Sergipe, 77");
        mesa2.ocupar(paulo2);
        Pedido pedidoPaulo = garcom.coletarPedido(paulo2);
        pedidoPaulo.definirParaMesa(mesa2);
        ItemPedido itemFilePaulo = new ItemPedido(1, file);
        pedidoPaulo.adicionarItem(itemFilePaulo);
        pedidoPaulo.setDataHora(agora.minusMinutes(40));
        pedidoPaulo.registrarServido(agora.minusMinutes(20));
        itemFilePaulo.devolver("File veio frio");

        // ============ CENARIO 2: OUTRA REGIAO E OUTRO GARCOM ============

        System.out.println("\n##### CENARIO 2: PEDIDO NA VARANDA (Pedro) #####");

        Cliente maria = new Cliente("Maria Oliveira", "(75) 99999-1111", "Rua Bahia, 9", "XYZ-9K88");
        mesa3.ocupar(maria);

        Pedido pedidoMaria = pedro.coletarPedido(maria);
        pedidoMaria.definirParaMesa(mesa3);
        ItemPedido itemFileMaria = new ItemPedido(1, file);
        pedidoMaria.adicionarItem(itemFileMaria);
        pedidoMaria.adicionarItem(new ItemPedido(1, refrigerante));
        pedidoMaria.setDataHora(agora.minusMinutes(45));

        // Bebida e prato juntos (regra da casa): mesmo momento.
        LocalDateTime servidoMaria = agora.minusMinutes(33);
        anaBebida.servirBebidas(pedidoMaria, servidoMaria);
        pedidoMaria.registrarServido(servidoMaria);
        itemFileMaria.devolver("File veio mal passado");
        pedidoMaria.exibirPedido();

        // ============ CENARIO 3: PEDIDO AGENDADO ============

        System.out.println("\n##### CENARIO 3: PEDIDO AGENDADO PARA AMANHA #####");

        Pedido agendado = garcom.coletarPedido(cliente);
        agendado.agendarPara(agora.plusDays(1));   // agendar ANTES de adicionar itens
        agendado.definirParaMesa(mesa1);
        boolean aceitouAmanha = agendado.adicionarItem(new ItemPedido(4, feijoada));
        System.out.println("Feijoada aceita para amanha? " + aceitouAmanha);
        agendado.exibirPedido();

        // ============ CENARIO 4: ENTREGAS EM DOMICILIO ============

        System.out.println("\n##### CENARIO 4: PEDIDOS PARA ENTREGA (telefonista) #####");

        Cliente bruna = new Cliente("Bruna Costa", "(75) 97777-3333", "Rua das Flores, 123");
        Cliente diego = new Cliente("Diego Lima", "(75) 96666-4444", "Avenida Brasil, 50");
        Cliente carla = new Cliente("Carla Dias", "(75) 95555-5555", "Rua Bahia, 9");

        Pedido entrega1 = lia.coletarPedido(bruna);
        entrega1.definirParaEntrega("Rua das Flores, 123");
        entrega1.adicionarItem(new ItemPedido(1, prato));
        entrega1.setDataHora(agora.minusMinutes(40));

        Pedido entrega2 = lia.coletarPedido(diego);
        entrega2.definirParaEntrega("Avenida Brasil, 50");
        entrega2.adicionarItem(new ItemPedido(2, prato));
        entrega2.adicionarItem(new ItemPedido(2, refrigerante));
        entrega2.setDataHora(agora.minusMinutes(38));

        Pedido entrega3 = lia.coletarPedido(carla);
        entrega3.definirParaEntrega("");   // vazio: usa o endereço cadastrado do cliente
        entrega3.adicionarItem(new ItemPedido(1, file));
        entrega3.setDataHora(agora.minusMinutes(36));

        List<Pedido> paraEntregar = new ArrayList<>();
        paraEntregar.add(entrega1);
        paraEntregar.add(entrega2);
        paraEntregar.add(entrega3);

        // O restaurante escolhe o entregador disponível e monta a entrega.
        Entrega entrega = restaurante.criarEntrega(paraEntregar, agora.minusMinutes(35));
        if (entrega != null) {
            entrega.iniciar();   // monta e otimiza a rota; o entregador fica indisponível
            entrega.exibir();
            System.out.println("Paulo disponivel durante a entrega? " + paulo.isDisponivel());
            entrega.finalizar(agora);   // entregas concluídas; Paulo volta a ficar disponível
            System.out.println("Paulo disponivel depois da entrega? " + paulo.isDisponivel());
            entrega1.exibirPedido();
        } else {
            System.out.println("Nenhum entregador disponivel.");
        }

        // ============ CENARIO 5: NOTAS E LIBERACAO DO VEICULO ============

        System.out.println("\n##### CENARIO 5: EMISSAO DE NOTAS #####");

        // Nota do Luis Felipe: pagamento dividido entre cartão e dinheiro (total R$ 51.00 sem o suco).
        Nota nota = new Nota(pedido.getDataHora());
        nota.adicionarPedido(pedido);
        nota.registrarPagamento(new Cartao(30.00, "4321"));
        nota.registrarPagamento(new Dinheiro(21.00));
        restaurante.emitirNota(nota, cliente, agora);   // o gerente ordena e o manobrista traz o carro
        mesa1.liberar();

        // Nota da Maria: pagamento em cheque.
        Nota notaMaria = new Nota(pedidoMaria.getDataHora());
        notaMaria.adicionarPedido(pedidoMaria);
        notaMaria.registrarPagamento(new Cheque(6.00, "000123"));
        restaurante.emitirNota(notaMaria, maria, agora);
        mesa3.liberar();

        // ============ CENARIO 6: ORDEM DO GERENTE E FUNCIONARIOS ============

        System.out.println("\n##### CENARIO 6: ORDEM DO GERENTE #####");
        gerente.emitirOrdem(chefeCozinha, "Priorizar os pedidos agendados de amanha");

        // Polimorfismo: a lista é de Funcionario, mas cada objeto responde com o seu próprio cargo.
        System.out.println("\n===== FUNCIONARIOS DO RESTAURANTE =====");
        for (Funcionario funcionario : restaurante.getFuncionarios()) {
            System.out.println(funcionario.getCargo() + ": " + funcionario.getNome());
        }

        // ============ RELATORIOS ============

        restaurante.emitirRelatorios();

        // ============ TESTES ============

        Testes.executar();



    }
}
