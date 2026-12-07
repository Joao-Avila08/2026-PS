
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LeitorDAO {

    public boolean adicionarLeitor(String nome, String matricula, int limite)
            throws PersistenciaException {

        if (buscarLeitorPorMatricula(matricula) != null) {
            return false;
        }

        String sql = "INSERT INTO leitores (nome, matricula, limite_emprestimos) VALUES (?, ?, ?)";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nome);
            stmt.setString(2, matricula);
            stmt.setInt(3, limite);
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao adicionar leitor.", e);
        }
    }

    public Leitor buscarLeitorPorMatricula(String matricula)
            throws PersistenciaException {

        String sql = "SELECT * FROM leitores WHERE matricula = ?";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, matricula);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar leitor.", e);
        }
    }

    public List<Leitor> listarLeitores() throws PersistenciaException {
        List<Leitor> leitores = new ArrayList<>();
        String sql = "SELECT * FROM leitores ORDER BY nome";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                leitores.add(montar(rs));
            }

            return leitores;

        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar leitores.", e);
        }
    }

    public boolean excluirLeitor(int id) throws PersistenciaException {
        String sql = "DELETE FROM leitores WHERE id = ?";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao excluir leitor.", e);
        }
    }

    public boolean excluirLeitorPorMatricula(String matricula)
            throws PersistenciaException {

        String sql = "DELETE FROM leitores WHERE matricula = ?";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, matricula);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao excluir leitor.", e);
        }
    }

    private Leitor montar(ResultSet rs) throws SQLException {
        return new Leitor(
            rs.getInt("id"),
            rs.getString("nome"),
            rs.getString("matricula"),
            rs.getInt("limite_emprestimos")
        );
    }
}
