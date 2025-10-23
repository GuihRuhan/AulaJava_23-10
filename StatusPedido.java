public class StatusPedido {
    // ○ Enum com os valores NOVO, EM_PROCESSAMENTO, ENVIADO, ENTREGUE
    public enum Status {
        NOVO("NOVO"),
        EM_PROCESSAMENTO("EM_PROCESSAMENTO"),
        ENVIADO("ENVIADO"),
        ENTREGUE("ENTREGUE");

        private String descricao;

        Status(String descricao) {
            this.descricao = descricao;
        }

        public String getDescricao() {
            return descricao;
        }
    }
}