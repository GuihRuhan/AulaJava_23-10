import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

/*
    Test.java
    Demonstração de API de pedidos com padrões: Factory, Template Method e Adapter.
    Contém todas as classes pedidas: Produto, Pedido, ItemPedido, StatusPedido.
*/

/* Entidades */
class Produto {
        private int id;
        private String nome;
        private double preco;

        public Produto(int id, String nome, double preco) {
                this.id = id;
                this.nome = nome;
                this.preco = preco;
        }

        public int getId() { return id; }
        public String getNome() { return nome; }
        public double getPreco() { return preco; }

        @Override
        public String toString() {
                return "Produto{id=" + id + ", nome='" + nome + "', preco=" + preco + "}";
        }
}

class ItemPedido {
        private Produto produto;
        private int quantidade;

        public ItemPedido(Produto produto, int quantidade) {
                this.produto = produto;
                this.quantidade = quantidade;
        }

        public Produto getProduto() { return produto; }
        public int getQuantidade() { return quantidade; }
        public double getTotal() { return produto.getPreco() * quantidade; }

        @Override
        public String toString() {
                return "ItemPedido{produto=" + produto.getNome() + ", quantidade=" + quantidade + "}";
        }
}

enum StatusPedido {
        NOVO,
        EM_PROCESSAMENTO,
        ENVIADO,
        ENTREGUE
}

/* Pedido base e variações (Factory pattern usado para criar tipos) */
abstract class Pedido {
        protected int id;
        protected Date dataCriacao;
        protected StatusPedido status;
        protected List<ItemPedido> itens = new ArrayList<>();

        public Pedido(int id) {
                this.id = id;
                this.dataCriacao = new Date();
                this.status = StatusPedido.NOVO;
        }

        public int getId() { return id; }
        public Date getDataCriacao() { return dataCriacao; }
        public StatusPedido getStatus() { return status; }
        public List<ItemPedido> getItens() { return itens; }

        public void addItem(ItemPedido item) {
                itens.add(item);
        }

        public double calcularTotal() {
                return itens.stream().mapToDouble(ItemPedido::getTotal).sum();
        }

        @Override
        public String toString() {
                return "Pedido{id=" + id + ", dataCriacao=" + dataCriacao + ", status=" + status +
                             ", itens=" + itens + "}";
        }
}

class PedidoComum extends Pedido {
        public PedidoComum(int id) {
                super(id);
        }
}

class PedidoExpresso extends Pedido {
        public PedidoExpresso(int id) {
                super(id);
        }
}

/* Factory simples para criar pedidos */
class PedidoFactory {
        enum Tipo { COMUM, EXPRESSO }

        public static Pedido criarPedido(Tipo tipo, int id) {
                switch (tipo) {
                        case EXPRESSO: return new PedidoExpresso(id);
                        case COMUM:
                        default: return new PedidoComum(id);
                }
        }
}

/* Serviço de logística legado (interface de dados "legada") */
interface LegacyLogisticsService {
        // Espera um mapa com campos legados (ex.: "orderId", "items", "priority")
        String enviarPedidoLegado(Map<String, Object> legacyData);
}

/* Implementação simulada do serviço legado */
class LegacyLogisticsServiceImpl implements LegacyLogisticsService {
        @Override
        public String enviarPedidoLegado(Map<String, Object> legacyData) {
                // Simula comunicação com sistema legado
                System.out.println("[LegacyService] Recebido pedido legado: " + legacyData);
                // Retorna um identificador de remessa
                return "TRACK-" + legacyData.get("orderId") + "-LEGACY";
        }
}

/* Interface moderna que nossa aplicação usa */
interface LogisticsService {
        String enviarPedido(Pedido pedido);
}

/* Adapter que converte Pedido -> formato legado (Adapter pattern) */
class LogisticsAdapter implements LogisticsService {
        private LegacyLogisticsService legacyService;

        public LogisticsAdapter(LegacyLogisticsService legacyService) {
                this.legacyService = legacyService;
        }

        @Override
        public String enviarPedido(Pedido pedido) {
                Map<String, Object> legacyData = new HashMap<>();
                legacyData.put("orderId", pedido.getId());
                legacyData.put("createdAt", pedido.getDataCriacao().toString());
                legacyData.put("status", pedido.getStatus().name());
                // Converte itens para uma representação simples
                List<Map<String, Object>> items = new ArrayList<>();
                for (ItemPedido it : pedido.getItens()) {
                        Map<String, Object> ii = new HashMap<>();
                        ii.put("prodId", it.getProduto().getId());
                        ii.put("prodName", it.getProduto().getNome());
                        ii.put("qty", it.getQuantidade());
                        items.add(ii);
                }
                legacyData.put("items", items);
                // Marca prioridade se for pedido expresso
                boolean prioridade = pedido instanceof PedidoExpresso;
                legacyData.put("priority", prioridade);

                // Chama serviço legado
                return legacyService.enviarPedidoLegado(legacyData);
        }
}

/* Processamento de pedidos (Template Method pattern) */
abstract class PedidoProcessor {
        protected LogisticsService logistics;

        public PedidoProcessor(LogisticsService logistics) {
                this.logistics = logistics;
        }

        // Template method
        public final void processar(Pedido pedido) {
                validar(pedido);
                pedido.status = StatusPedido.EM_PROCESSAMENTO;
                System.out.println("[Processor] Pedido " + pedido.getId() + " em processamento.");
                embalar(pedido);
                String tracking = enviarLogistica(pedido);
                pedido.status = StatusPedido.ENVIADO;
                System.out.println("[Processor] Pedido " + pedido.getId() + " enviado. Tracking: " + tracking);
                posProcessamento(pedido);
        }

        protected void validar(Pedido pedido) {
                if (pedido.getItens().isEmpty()) {
                        throw new IllegalStateException("Pedido sem itens: " + pedido.getId());
                }
        }

        protected void embalar(Pedido pedido) {
                System.out.println("[Processor] Embalando pedido " + pedido.getId() + " (itens=" + pedido.getItens().size() + ")");
        }

        // Hook para envio que pode variar (Strategy inside Template)
        protected String enviarLogistica(Pedido pedido) {
                return logistics.enviarPedido(pedido);
        }

        // Gancho para ações pós-envio (p.ex. notificar cliente)
        protected void posProcessamento(Pedido pedido) {
                System.out.println("[Processor] Pós-processamento do pedido " + pedido.getId());
        }
}

class ComumPedidoProcessor extends PedidoProcessor {
        public ComumPedidoProcessor(LogisticsService logistics) {
                super(logistics);
        }

        @Override
        protected void embalar(Pedido pedido) {
                super.embalar(pedido);
                System.out.println("[Comum] Embalagem padrão aplicada.");
        }
}

class ExpressoPedidoProcessor extends PedidoProcessor {
        public ExpressoPedidoProcessor(LogisticsService logistics) {
                super(logistics);
        }

        @Override
        protected void embalar(Pedido pedido) {
                super.embalar(pedido);
                System.out.println("[Expresso] Embalagem reforçada e etiqueta PRIORITÁRIA.");
        }

        @Override
        protected void posProcessamento(Pedido pedido) {
                System.out.println("[Expresso] Notificar logística expressa e cliente com prioridade.");
        }
}

/* Classe de demonstração com main */
public class Test {
        public static void main(String[] args) {
                // Produtos
                Produto p1 = new Produto(1, "Teclado Mecânico", 199.90);
                Produto p2 = new Produto(2, "Mouse Óptico", 49.90);

                // Criar pedidos via Factory
                Pedido pedido1 = PedidoFactory.criarPedido(PedidoFactory.Tipo.COMUM, 1001);
                pedido1.addItem(new ItemPedido(p1, 1));
                pedido1.addItem(new ItemPedido(p2, 2));

                Pedido pedido2 = PedidoFactory.criarPedido(PedidoFactory.Tipo.EXPRESSO, 1002);
                pedido2.addItem(new ItemPedido(p2, 3));

                // Configurar serviço legado + adapter
                LegacyLogisticsService legacy = new LegacyLogisticsServiceImpl();
                LogisticsService adapter = new LogisticsAdapter(legacy);

                // Processadores
                PedidoProcessor procComum = new ComumPedidoProcessor(adapter);
                PedidoProcessor procExpresso = new ExpressoPedidoProcessor(adapter);

                // Processar pedidos
                System.out.println("=== Processando Pedido Comum ===");
                procComum.processar(pedido1);
                System.out.println();

                System.out.println("=== Processando Pedido Expresso ===");
                procExpresso.processar(pedido2);
                System.out.println();

                // Estado final
                System.out.println("Estado final pedidos:");
                System.out.println(pedido1);
                System.out.println(pedido2);
        }
}