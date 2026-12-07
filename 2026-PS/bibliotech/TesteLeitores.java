
public class TesteLeitores {

    private static int passou = 0;
    private static int falhou = 0;

    private static void verificar(String descricao, boolean resultado) {
        if (resultado) {
            passou++;
            System.out.println("[PASSOU] " + descricao);
        } else {
            falhou++;
            System.out.println("[FALHOU] " + descricao);
        }
    }

    public static void main(String[] args) {
        LeitorDAO dao = new LeitorDAO();
        String matricula = "TESTE-48";

        try {
            dao.excluirLeitorPorMatricula(matricula);

            boolean cadastrado = dao.adicionarLeitor(
                "Leitor de Teste", matricula, 3
            );
            verificar("Cadastrar leitor", cadastrado);

            Leitor leitor = dao.buscarLeitorPorMatricula(matricula);
            verificar("Buscar por matrícula", leitor != null);

            verificar("ID gerado pelo banco",
                leitor != null && leitor.getId() > 0);

            verificar("Leitor pode pegar emprestado",
                leitor != null && leitor.podePegarEmprestado());

            boolean duplicado = dao.adicionarLeitor(
                "Outro Leitor", matricula, 3
            );
            verificar("Rejeitar matrícula duplicada", !duplicado);

            boolean apareceNaLista = dao.listarLeitores().stream()
                .anyMatch(l -> l.getMatricula().equals(matricula));
            verificar("Leitor aparece na listagem", apareceNaLista);

            dao.excluirLeitorPorMatricula(matricula);
            verificar("Limpar leitor de teste",
                dao.buscarLeitorPorMatricula(matricula) == null);

        } catch (PersistenciaException e) {
            e.printStackTrace();
            falhou++;
        }

        System.out.println("\nResultado: " + passou
            + " passaram, " + falhou + " falharam.");
    }
}
