
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

public class TelaLivros extends JFrame {

    private final LivroDAO dao = new LivroDAO();
    private final DefaultTableModel modelo;
    private final JTable tabela;

    private final JTextField campoId = new JTextField(6);
    private final JTextField campoTitulo = new JTextField(12);
    private final JLabel status = new JLabel("Pronto.");

    public TelaLivros() {

        setTitle("BiblioTech - Gerenciamento de Livros");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        getContentPane().setBackground(new Color(15, 23, 42));

        modelo = new DefaultTableModel(
            new Object[]{"ID", "Capa", "Título", "Autor", "Ano"}, 0
        ) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };

        tabela = new JTable(modelo);
        tabela.setRowHeight(100);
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

        tabela.getColumnModel().getColumn(1).setCellRenderer(
            new RenderizadorCapa()
        );

        tabela.getColumnModel().getColumn(1).setPreferredWidth(90);

        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.getViewport().setBackground(new Color(30, 41, 59));
        add(rolagem, BorderLayout.CENTER);

        JPanel controles = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 10, 15)
        );
        controles.setBackground(new Color(15, 23, 42));

        JButton buscarId = new JButton("Buscar por ID");
        JButton buscarTitulo = new JButton("Buscar por título");
        JButton atualizar = new JButton("Atualizar listagem");
        JButton mostrarTodos = new JButton("Mostrar todos");
        JButton adicionarCapa = new JButton("Adicionar capa");
        JButton novoLivro = new JButton("Novo livro");

        controles.add(texto("ID:"));
        controles.add(campoId);
        controles.add(buscarId);

        controles.add(texto("Título:"));
        controles.add(campoTitulo);
        controles.add(buscarTitulo);

        controles.add(atualizar);
        controles.add(mostrarTodos);
        controles.add(adicionarCapa);
        controles.add(novoLivro);

        add(controles, BorderLayout.NORTH);

        status.setForeground(Color.WHITE);
        status.setFont(new Font("SansSerif", Font.PLAIN, 13));
        status.setBorder(
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        );
        add(status, BorderLayout.SOUTH);

        buscarId.addActionListener(e -> buscarLivro());
        buscarTitulo.addActionListener(e -> buscarPorTitulo());
        atualizar.addActionListener(e -> carregarLivros());
        mostrarTodos.addActionListener(e -> carregarLivros());
        adicionarCapa.addActionListener(e -> selecionarCapa());
        novoLivro.addActionListener(e -> novoLivro());

        campoId.addActionListener(e -> buscarLivro());
        campoTitulo.addActionListener(e -> buscarPorTitulo());

        carregarLivros();
    }

    private JLabel texto(String conteudo) {
        JLabel label = new JLabel(conteudo);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        return label;
    }

    private void novoLivro() {
        TelaCadastroLivro cadastro = new TelaCadastroLivro(this);
        cadastro.setVisible(true);
        carregarLivros();
    }

    private void carregarLivros() {
        try {
            List<Livro> livros = dao.listarLivros();

            modelo.setRowCount(0);

            for (Livro livro : livros) {
                adicionarLinha(livro);
            }

            status.setText("Livros apresentados: " + livros.size());

        } catch (PersistenciaException e) {
            status.setText("Erro ao consultar o banco.");
            e.printStackTrace();

            JOptionPane.showMessageDialog(
                this,
                "Não foi possível consultar os livros. Verifique a conexão com o banco.",
                "Erro de persistência",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void adicionarLinha(Livro livro) {
        modelo.addRow(new Object[]{
            livro.getId(),
            livro.getCapa(),
            livro.getTitulo(),
            livro.getAutor(),
            livro.getAno()
        });
    }

    private void buscarLivro() {
        String texto = campoId.getText().trim();

        int id;

        try {
            id = Integer.parseInt(texto);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Informe um ID inteiro positivo.",
                "Entrada inválida",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (id <= 0) {
            JOptionPane.showMessageDialog(
                this,
                "O ID deve ser positivo.",
                "Entrada inválida",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Livro livro;

        try {
            livro = dao.buscarLivroPorId(id);

        } catch (PersistenciaException e) {
            status.setText("Erro ao consultar o banco.");
            e.printStackTrace();

            JOptionPane.showMessageDialog(
                this,
                "Não foi possível buscar o livro. Verifique a conexão com o MariaDB.",
                "Erro de persistência",
                JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        modelo.setRowCount(0);

        if (livro == null) {
            status.setText("Nenhum livro encontrado para o ID " + id);
            JOptionPane.showMessageDialog(this, "Livro não encontrado.");
        } else {
            adicionarLinha(livro);
            status.setText("Livro encontrado: " + livro.getTitulo());
        }
    }

    private void buscarPorTitulo() {
        String titulo = campoTitulo.getText().trim();

        if (titulo.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Informe o título do livro.",
                "Campo obrigatório",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        List<Livro> livros;

        try {
            livros = dao.buscarLivrosPorTitulo(titulo);

        } catch (PersistenciaException e) {
            status.setText("Erro ao consultar o banco.");
            e.printStackTrace();

            JOptionPane.showMessageDialog(
                this,
                "Não foi possível buscar os livros. Verifique a conexão com o MariaDB.",
                "Erro de persistência",
                JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        modelo.setRowCount(0);

        for (Livro livro : livros) {
            adicionarLinha(livro);
        }

        status.setText("Livros encontrados: " + livros.size());

        if (livros.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Nenhum livro encontrado."
            );
        }
    }

    private void selecionarCapa() {

        int linha = tabela.getSelectedRow();

        if (linha == -1) {
            JOptionPane.showMessageDialog(
                this, "Selecione um livro primeiro."
            );
            return;
        }

        int id = (int) modelo.getValueAt(linha, 0);

        JFileChooser seletor = new JFileChooser();

        seletor.setFileFilter(
            new FileNameExtensionFilter(
                "Imagens JPG e PNG", "jpg", "jpeg", "png"
            )
        );

        if (seletor.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {

            File arquivo = seletor.getSelectedFile();

            String nomeOriginal = arquivo.getName();
            int ponto = nomeOriginal.lastIndexOf(".");

            if (ponto == -1) {
                JOptionPane.showMessageDialog(
                    this, "Arquivo sem extensão."
                );
                return;
            }

            String extensao = nomeOriginal.substring(ponto).toLowerCase();

            if (!extensao.equals(".jpg")
                    && !extensao.equals(".jpeg")
                    && !extensao.equals(".png")) {
                JOptionPane.showMessageDialog(
                    this, "Selecione uma imagem JPG ou PNG."
                );
                return;
            }

            try {
                Path pasta = Paths.get("imagens", "livros");
                Files.createDirectories(pasta);

                String nome = "livro_" + id + extensao;
                Path destino = pasta.resolve(nome);

                Files.copy(
                    arquivo.toPath(),
                    destino,
                    StandardCopyOption.REPLACE_EXISTING
                );

                String caminho = destino.toString();

                if (dao.atualizarCapa(id, caminho)) {
                    carregarLivros();

                    JOptionPane.showMessageDialog(
                        this, "Capa salva com sucesso!"
                    );
                } else {
                    JOptionPane.showMessageDialog(
                        this, "Não foi possível atualizar o banco."
                    );
                }

            } catch (IOException e) {
                e.printStackTrace();

                JOptionPane.showMessageDialog(
                    this,
                    "Erro ao salvar imagem: " + e.getMessage(),
                    "Erro de arquivo",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    private static class RenderizadorCapa
            extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
            JTable tabela,
            Object valor,
            boolean selecionado,
            boolean foco,
            int linha,
            int coluna
        ) {

            JLabel label = new JLabel();
            label.setHorizontalAlignment(JLabel.CENTER);
            label.setOpaque(true);

            label.setBackground(
                selecionado
                    ? tabela.getSelectionBackground()
                    : tabela.getBackground()
            );

            if (valor != null && !valor.toString().isEmpty()) {

                ImageIcon imagem = new ImageIcon(valor.toString());

                if (imagem.getIconWidth() > 0) {
                    Image redimensionada = imagem.getImage()
                        .getScaledInstance(65, 85, Image.SCALE_SMOOTH);

                    label.setIcon(new ImageIcon(redimensionada));
                } else {
                    label.setText("Imagem não encontrada");
                }

            } else {
                label.setText("Sem capa");
            }

            return label;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new TelaLivros().setVisible(true);
        });
    }
}
