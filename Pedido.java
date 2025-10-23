public class Pedido {

    
// ○ id (inteiro)
// ○ dataCriacao (Date)
// ○ status (enum StatusPedido)
// ○ itens (Lista<ItemPedido>)


    private int id;
    private Date dataCriacao;
    private StatusPedido status;
    private List<ItemPedido> itens;

    public Pedido() {
    }

    public Pedido(int id, Date dataCriacao, StatusPedido status, List<ItemPedido> itens) {
        this.id = id;
        this.dataCriacao = dataCriacao;
        this.status = status;
        this.itens = itens;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    public double getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(double valorTotal) {
        this.valorTotal = valorTotal;
    }

    @Override
    public String toString() {
        return "Pedido{" +
                "id=" + id +
                ", cliente='" + cliente + '\'' +
                ", valorTotal=" + valorTotal +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pedido)) return false;
        Pedido pedido = (Pedido) o;
        return id == pedido.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}