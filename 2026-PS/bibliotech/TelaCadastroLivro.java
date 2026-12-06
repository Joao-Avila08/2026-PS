
import javax.swing.*;
import java.awt.*;

public class TelaCadastroLivro extends JDialog {

    private final JTextField campoTitulo = new JTextField(20);
    private final JTextField campoAutor = new JTextField(20);
    private final JTextField campoAno = new JTextField(20);

    private final LivroDAO dao = new LivroDAO();

    public TelaCadastroLivro(JFrame owner) {

        super(owner, "Cadastrar novo livro", true);

        setSize(400, 280);
        setLocationRelativeTo(owner);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel painel = new JPanel(new GridLayout(4, 2, 10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        painel.add(new JLabel("Título:"));
        painel.add(campoTitulo);

        painel.add(new JLabel("Autor:"));
        painel.add(campoAutor);

        painel.add(new JLabel("Ano:"));
        painel.add(campoAno);

        JButton salvar = new JButton("Salvar");
        JButton cancelar = new JButton("Cancelar");

        painel.add(salvar);
        painel.add(cancelar);

        salvar.addActionListener(e -> salvar());
        cancelar.addActionListener(e -> dispose());

        add(painel);
    }

    private void salvar() {

        String titulo = campoTitulo.getText().trim();
        String autor = campoAutor.getText().trim();

        int ano;

        try {
            ano = Integer.parseInt(campoAno.getText().trim());

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                this,
                "O ano deve ser um número inteiro.",
                "Entrada inválida",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            ValidadorLivro.validar(titulo, autor, ano);

            boolean salvo = dao.adicionarLivro(titulo, autor, ano);

            if (salvo) {
                JOptionPane.showMessageDialog(
                    this,
                    "Livro cadastrado.",
                    "Sucesso",
                    JOptionPane.INFORMATION_MESSAGE
                );

                dispose();

            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível cadastrar o livro.",
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (LivroInvalidoException e) {
            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Dados inválidos",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }
}
