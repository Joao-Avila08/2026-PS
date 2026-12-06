
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class TelaBiblioteca extends JFrame {
    private Biblioteca biblioteca;
    private JTextField campoTitulo;
    private JTextField campoMatricula;
    private JTextArea areaAcervo;

    private final Color fundo = new Color(18, 25, 38);
    private final Color painel = new Color(29, 39, 56);
    private final Color destaque = new Color(59, 130, 246);
    private final Color texto = new Color(235, 240, 248);

    public TelaBiblioteca(Biblioteca biblioteca) {
        this.biblioteca = biblioteca;

        setTitle("BiblioTech | Gerenciamento de empréstimos");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(fundo);
        setLayout(new BorderLayout(15, 15));

        JPanel topo = new JPanel(new BorderLayout());
        topo.setBackground(fundo);
        topo.setBorder(new EmptyBorder(20, 25, 5, 25));

        JLabel titulo = new JLabel("Gerenciamento de empréstimos");
        titulo.setForeground(texto);
        titulo.setFont(new Font("Arial", Font.BOLD, 24));

        JLabel subtitulo = new JLabel("BIBLIOTECH  /  CONTROLE DE ACERVO");
        subtitulo.setForeground(new Color(150, 165, 185));
        subtitulo.setFont(new Font("Arial", Font.PLAIN, 12));

        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 5));
        textos.setBackground(fundo);
        textos.add(titulo);
        textos.add(subtitulo);
        topo.add(textos, BorderLayout.CENTER);

        add(topo, BorderLayout.NORTH);

        JPanel principal = new JPanel(new BorderLayout(12, 12));
        principal.setBackground(fundo);
        principal.setBorder(new EmptyBorder(10, 25, 10, 25));

        JPanel formulario = new JPanel(new GridLayout(2, 2, 12, 12));
        formulario.setBackground(painel);
        formulario.setBorder(new EmptyBorder(18, 18, 18, 18));

        campoTitulo = new JTextField();
        campoMatricula = new JTextField();

        estilizarCampo(campoTitulo);
        estilizarCampo(campoMatricula);

        formulario.add(criarLabel("Título do livro"));
        formulario.add(campoTitulo);
        formulario.add(criarLabel("Matrícula do leitor"));
        formulario.add(campoMatricula);

        principal.add(formulario, BorderLayout.NORTH);

        areaAcervo = new JTextArea();
        areaAcervo.setEditable(false);
        areaAcervo.setLineWrap(true);
        areaAcervo.setWrapStyleWord(true);
        areaAcervo.setBackground(painel);
        areaAcervo.setForeground(texto);
        areaAcervo.setFont(new Font("Monospaced", Font.PLAIN, 14));
        areaAcervo.setBorder(new EmptyBorder(15, 15, 15, 15));

        JScrollPane scroll = new JScrollPane(areaAcervo);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(55, 70, 90)));
        scroll.getViewport().setBackground(painel);

        principal.add(scroll, BorderLayout.CENTER);
        add(principal, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 15));
        botoes.setBackground(fundo);
        botoes.setBorder(new EmptyBorder(0, 25, 10, 25));

        JButton botaoEmprestar = criarBotao("Emprestar", destaque);
        JButton botaoDevolver = criarBotao("Devolver", new Color(16, 150, 110));
        JButton botaoAtualizar = criarBotao("Atualizar acervo", new Color(75, 90, 110));

        botaoEmprestar.addActionListener(e -> emprestar());
        botaoDevolver.addActionListener(e -> devolver());
        botaoAtualizar.addActionListener(e -> atualizarAcervo());

        botoes.add(botaoAtualizar);
        botoes.add(botaoDevolver);
        botoes.add(botaoEmprestar);

        add(botoes, BorderLayout.SOUTH);

        atualizarAcervo();
    }

    private JLabel criarLabel(String textoLabel) {
        JLabel label = new JLabel(textoLabel);
        label.setForeground(texto);
        label.setFont(new Font("Arial", Font.BOLD, 13));
        return label;
    }

    private void estilizarCampo(JTextField campo) {
        campo.setBackground(new Color(39, 52, 72));
        campo.setForeground(texto);
        campo.setCaretColor(texto);
        campo.setFont(new Font("Arial", Font.PLAIN, 14));
        campo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(65, 85, 110)),
            new EmptyBorder(8, 10, 8, 10)
        ));
    }

    private JButton criarBotao(String nome, Color cor) {
        JButton botao = new JButton(nome);
        botao.setBackground(cor);
        botao.setForeground(Color.WHITE);
        botao.setFont(new Font("Arial", Font.BOLD, 13));
        botao.setFocusPainted(false);
        botao.setBorder(new EmptyBorder(11, 18, 11, 18));
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return botao;
    }

    private void atualizarAcervo() {
        areaAcervo.setText(biblioteca.obterAcervoComoTexto());
        areaAcervo.setCaretPosition(0);
    }

    private void emprestar() {
        String titulo = campoTitulo.getText().trim();
        String matricula = campoMatricula.getText().trim();

        if (titulo.isEmpty() || matricula.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Preencha o título e a matrícula.");
            return;
        }

        boolean resultado = biblioteca.emprestar(titulo, matricula);
        atualizarAcervo();

        JOptionPane.showMessageDialog(this,
            resultado ? "Empréstimo realizado."
            : "Empréstimo recusado. Confira os dados e os limites.");
    }

    private void devolver() {
        String titulo = campoTitulo.getText().trim();

        if (titulo.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Preencha o título do livro.");
            return;
        }

        boolean resultado = biblioteca.devolver(titulo);
        atualizarAcervo();

        JOptionPane.showMessageDialog(this,
            resultado ? "Devolução registrada."
            : "Nenhum empréstimo ativo encontrado para esse título.");
    }

    public static void main(String[] args) {
        Biblioteca biblioteca = new Biblioteca();

        biblioteca.cadastrarLivro(
            new Livro("Dom Casmurro", "Machado de Assis", 1899)
        );
        biblioteca.cadastrarLivro(
            new Livro("Capitaes da Areia", "Jorge Amado", 1937)
        );

        biblioteca.cadastrarLeitor(
            new Leitor("Pedro Alves", "2026010", 1)
        );
        biblioteca.cadastrarLeitor(
            new Leitor("Ana Lima", "2026011", 2)
        );

        SwingUtilities.invokeLater(() -> {
            TelaBiblioteca tela = new TelaBiblioteca(biblioteca);
            tela.setVisible(true);
        });
    }
}
