import java.util.List;

public class TesteCorrecoes {

    private static int passaram = 0;
    private static int falharam = 0;

    private static void verificar(String nome, boolean resultado) {
        if (resultado) {
            System.out.println("PASSOU " + nome);
            passaram++;
        } else {
            System.out.println("FALHOU " + nome);
            falharam++;
        }
    }

    public static void main(String[] args) {

        LivroDAO dao = new LivroDAO();

        System.out.println("=== TESTES DAS CORREÇÕES ===");

        // P1 - Livro da listagem nasce disponível
        try {
            List<Livro> livros = dao.listarLivros();

            verificar(
                "P1 livro da listagem nasce disponivel",
                !livros.isEmpty() && livros.get(0).estaDisponivel()
            );

            // P1 - Livro da busca por ID nasce disponível
            if (!livros.isEmpty()) {
                int id = livros.get(0).getId();
                Livro livro = dao.buscarLivroPorId(id);

                verificar(
                    "P1 livro da busca por id nasce disponivel",
                    livro != null && livro.estaDisponivel()
                );
            } else {
                verificar(
                    "P1 livro da busca por id nasce disponivel",
                    false
                );
            }

        } catch (Exception e) {
            System.out.println("Erro nos testes P1: " + e.getMessage());
            verificar("P1 livro da listagem nasce disponivel", false);
            verificar("P1 livro da busca por id nasce disponivel", false);
        }

        // P3 - Cadastro de livro válido
        String titulo = "Teste Aula 47 " + System.currentTimeMillis();
        String autor = "Autor Teste";
        int ano = 2020;

        int idCadastrado = -1;

        try {
            boolean cadastrado = dao.adicionarLivro(titulo, autor, ano);

            verificar(
                "P3 cadastro de livro valido",
                cadastrado
            );

            // P3 - Livro cadastrado pode ser encontrado pelo título
            List<Livro> encontrados = dao.buscarLivrosPorTitulo(titulo);

            boolean encontrado = !encontrados.isEmpty();

            verificar(
                "P3 livro cadastrado encontrado por titulo",
                encontrado
            );

            if (encontrado) {
                idCadastrado = encontrados.get(0).getId();
            }

        } catch (Exception e) {
            System.out.println("Erro nos testes P3: " + e.getMessage());
            verificar("P3 cadastro de livro valido", false);
            verificar("P3 livro cadastrado encontrado por titulo", false);
        }

        // P3 - Limpeza do livro de teste
        boolean removido = idCadastrado != -1
                && dao.excluirLivro(idCadastrado);

        verificar(
            "P3 livro de teste removido",
            removido
        );

        System.out.println("\n==============================");
        System.out.println(passaram + " passaram, "
                + falharam + " falharam.");
        System.out.println("==============================");
    }
}