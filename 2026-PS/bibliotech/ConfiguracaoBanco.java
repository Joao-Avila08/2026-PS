public class ConfiguracaoBanco {

    private static final ConfiguracaoBanco INSTANCIA =
            new ConfiguracaoBanco();

    private final String url =
            "jdbc:mariadb://localhost:3306/bibliotech";

    private final String usuario = System.getenv("DB_USER");
    private final String senha = System.getenv("DB_PASSWORD");

    private ConfiguracaoBanco() {
    }

    public static ConfiguracaoBanco getInstancia() {
        return INSTANCIA;
    }

    public String getUrl() {
        return url;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getSenha() {
        return senha;
    }
}