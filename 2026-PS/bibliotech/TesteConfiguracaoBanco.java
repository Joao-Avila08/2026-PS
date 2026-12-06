public class TesteConfiguracaoBanco {

    public static void main(String[] args) {

        ConfiguracaoBanco a = ConfiguracaoBanco.getInstancia();
        ConfiguracaoBanco b = ConfiguracaoBanco.getInstancia();

        System.out.println("Mesma instância? " + (a == b));
        System.out.println("URL: " + a.getUrl());

        try (java.sql.Connection conexao = Conexao.conectar()) {
            System.out.println("Conexão com banco realizada!");
        } catch (java.sql.SQLException e) {
            System.err.println("Erro na conexão: " + e.getMessage());
        }
    }
}