
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TelaLeitores extends JFrame {

    private final LeitorDAO dao = new LeitorDAO();
    private final DefaultTableModel modelo;
    private final JTable tabela;

    private final JTextField campoNome = new JTextField(15);
    private final JTextField campoMatricula = new JTextField(10);
    private final JTextField campoLimite = new JTextField("3", 3);

    private final JLabel status = new JLabel("Pronto.");

    public TelaLeitores() {

        setTitle("BiblioTech - Cadastro de Leitores");
        setSize(820, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        getContentPane().setBackground(new Color(15, 23, 42));

        modelo = new DefaultTableModel(
            new Object[]{"ID", "Nome", "Matrícula", "Limite"}, 0
        ) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };

        tabela = new JTable(modelo);
        tabela.setRowHeight(30);
        tabela.setFont(new Font("SansSerif", Font.PLAIN, 14));
        tabela.setBackground(new Color(30, 41, 59));
        tabela.setForeground(Color.WHITE);
        tabela.setSelectionBackground(new Color(37, 99, 235));
        tabela.setSelectionForeground(Color.WHITE);
        tabela.setGridColor(new Color(51, 65, 85));
        tabela.setFillsViewportHeight(true);

        tabela.getTableHeader().setFont(
            new Font("SansSerif", Font.BOLD, 14)
        );
        tabela.getTableHeader().setBackground(new Color(30, 64, 175));
        tabela.getTableHeader().setForeground(Color.WHITE);
        tabela.getTableHeader().setReorderingAllowed(false);

        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.getViewport().setBackground(new Color(30, 41, 59));
        add(rolagem, BorderLayout.CENTER);

        JPanel formulario = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 10, 15)
        );
        formulario.setBackground(new Color(15, 23, 42));

        JButton cadastrar = new JButton("Cadastrar leitor");
        JButton atualizar = new JButton("Atualizar listagem");

        formulario.add(texto("Nome:"));
        formulario.add(campoNome);

        formulario.add(texto("Matrícula:"));
        formulario.add(campoMatricula);

        formulario.add(texto("Limite:"));
        formulario.add(campoLimite);

        formulario.add(cadastrar);
        formulario.add(atualizar);

        add(formulario, BorderLayout.NORTH);

        status.setForeground(Color.WHITE);
        status.setFont(new Font("SansSerif", Font.PLAIN, 13));
        status.setBorder(
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        );

        add(status, BorderLayout.SOUTH);

        cadastrar.addActionListener(e -> cadastrar());
        atualizar.addActionListener(e -> carregarLeitores());

        carregarLeitores();
    }

    private JLabel texto(String conteudo) {
        JLabel label = new JLabel(conteudo);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        return label;
    }

    private void carregarLeitores() {
        try {
            List<Leitor> leitores = dao.listarLeitores();

            modelo.setRowCount(0);

            for (Leitor leitor : leitores) {
                modelo.addRow(new Object[]{
                    leitor.getId(),
                    leitor.getNome(),
                    leitor.getMatricula(),
                    leitor.getLimiteEmprestimos()
                });
            }

            status.setText("Leitores apresentados: " + leitores.size());

        } catch (PersistenciaException e) {
            status.setText("Erro ao consultar o banco.");
            e.printStackTrace();

            JOptionPane.showMessageDialog(
                this,
                "Não foi possível consultar os leitores. Verifique a conexão com o banco.",
                "Erro de persistência",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void cadastrar() {

        String nome = campoNome.getText().trim();
        String matricula = campoMatricula.getText().trim();

        int limite;

        try {
            limite = Integer.parseInt(campoLimite.getText().trim());

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                this,
                "Informe um limite inteiro.",
                "Entrada inválida",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            ValidadorLeitor.validar(nome, matricula, limite);

        } catch (LeitorInvalidoException e) {
            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Dados inválidos",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            boolean cadastrado = dao.adicionarLeitor(
                nome, matricula, limite
            );

            if (!cadastrado) {
                JOptionPane.showMessageDialog(
                    this,
                    "Já existe um leitor com essa matrícula.",
                    "Matrícula duplicada",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            campoNome.setText("");
            campoMatricula.setText("");
            campoLimite.setText("3");

            carregarLeitores();
            status.setText("Leitor cadastrado com sucesso.");

        } catch (PersistenciaException e) {
            status.setText("Erro ao cadastrar leitor.");
            e.printStackTrace();

            JOptionPane.showMessageDialog(
                this,
                "Não foi possível cadastrar o leitor. Verifique a conexão com o banco.",
                "Erro de persistência",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new TelaLeitores().setVisible(true);
        });
    }
}
