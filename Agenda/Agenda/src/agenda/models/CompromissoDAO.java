
package agenda.models;

import agenda.db.Conexao;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class CompromissoDAO {
    private static final Logger LOG = Logger.getLogger(CompromissoDAO.class.getName());

    public void inserir(Compromisso c) throws SQLException {
        String sql = "INSERT INTO compromisso (descricao, data, horario, contato, telefone, situacao) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, c);
            LOG.fine("Executando INSERT: " + c.descricao);
            int linhas = ps.executeUpdate();
            LOG.finer("Linhas inseridas: " + linhas);
        }
    }

    public void alterar(Compromisso c) throws SQLException {
        String sql = "UPDATE compromisso SET descricao=?, data=?, horario=?, contato=?, telefone=?, "
                + "situacao=? WHERE codigo=?";
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, c);
            ps.setInt(7, c.codigo);
            LOG.fine("Executando UPDATE do código " + c.codigo);
            int linhas = ps.executeUpdate();
            LOG.finer("Linhas alteradas: " + linhas);
        }
    }

    public void excluir(int codigo) throws SQLException {
        String sql = "DELETE FROM compromisso WHERE codigo=?";
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, codigo);
            LOG.fine("Executando DELETE do código " + codigo);
            int linhas = ps.executeUpdate();
            LOG.finer("Linhas excluídas: " + linhas);
        }
    }

    // filtro: Todos, Pendentes, Concluídos, Atrasados ou Por data
    public List<Compromisso> listar(String filtro, LocalDate data) throws SQLException {
        String sql = "SELECT * FROM compromisso";
        if (filtro.equals("Pendentes")) {
            sql += " WHERE situacao = 'Pendente'";
        } else if (filtro.equals("Concluídos")) {
            sql += " WHERE situacao = 'Concluído'";
        } else if (filtro.equals("Por data")) {
            sql += " WHERE data = ?";
        }
        sql += " ORDER BY data, horario";

        List<Compromisso> lista = new ArrayList<>();
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (filtro.equals("Por data")) {
                ps.setDate(1, Date.valueOf(data));
            }
            LOG.fine("Executando SELECT com filtro: " + filtro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Compromisso c = new Compromisso();
                    c.codigo = rs.getInt("codigo");
                    c.descricao = rs.getString("descricao");
                    c.data = rs.getDate("data").toLocalDate();
                    c.horario = rs.getTime("horario").toLocalTime();
                    c.contato = rs.getString("contato");
                    c.telefone = rs.getString("telefone");
                    c.situacao = rs.getString("situacao");
                    LOG.finest("Registro lido: " + c.codigo + " - " + c.descricao);
                    // "atrasado" depende da data e hora atuais, então é filtrado aqui
                    if (!filtro.equals("Atrasados") || c.estaAtrasado()) {
                        lista.add(c);
                    }
                }
            }
        }
        LOG.finer("Total de registros retornados: " + lista.size());
        return lista;
    }

    private void preencher(PreparedStatement ps, Compromisso c) throws SQLException {
        ps.setString(1, c.descricao);
        ps.setDate(2, Date.valueOf(c.data));
        ps.setTime(3, Time.valueOf(c.horario));
        ps.setString(4, c.contato);
        ps.setString(5, c.telefone);
        ps.setString(6, c.situacao);
    }
}
