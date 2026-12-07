package agenda.UI;

import agenda.commands.*;
import agenda.models.Compromisso;
import agenda.models.CompromissoDAO;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class TelaPrincipal extends JFrame {
    private static final Logger LOG = Logger.getLogger(TelaPrincipal.class.getName());
    private static final DateTimeFormatter DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final CompromissoDAO dao = new CompromissoDAO();
    private List<Compromisso> lista = new ArrayList<>(); // mesma ordem das linhas da tabela

    private final JTextField txtDescricao = new JTextField();
    private final JTextField txtData = new JTextField();
    private final JTextField txtHorario = new JTextField();
    private final JTextField txtContato = new JTextField();
    private final JTextField txtTelefone = new JTextField();
    private final JComboBox<String> cbSituacao = new JComboBox<>(new String[]{"Pendente", "Concluído"});

    private final JComboBox<String> cbFiltro = new JComboBox<>(
            new String[]{"Todos", "Pendentes", "Concluídos", "Atrasados", "Por data"});
    private final JTextField txtFiltroData = new JTextField(8);

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"Código", "Descrição", "Data", "Horário", "Contato", "Telefone", "Situação"}, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);

    public TelaPrincipal() {
        super("Meus Compromissos");
        setSize(850, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel formulario = new JPanel(new GridLayout(0, 2, 5, 5));
        adicionarCampo(formulario, "Descrição:", txtDescricao);
        adicionarCampo(formulario, "Data (dd/mm/aaaa):", txtData);
        adicionarCampo(formulario, "Horário (hh:mm):", txtHorario);
        adicionarCampo(formulario, "Contato:", txtContato);
        adicionarCampo(formulario, "WhatsApp (com DDD):", txtTelefone);
        adicionarCampo(formulario, "Situação:", cbSituacao);

        JPanel botoes = new JPanel();
        adicionarBotao(botoes, "Cadastrar", this::cadastrar);
        adicionarBotao(botoes, "Alterar", this::alterar);
        adicionarBotao(botoes, "Excluir", this::excluir);
        adicionarBotao(botoes, "Concluir", this::concluir);
        adicionarBotao(botoes, "Lembrete WhatsApp", this::lembrete);
        adicionarBotao(botoes, "Limpar", this::limpar);

        JPanel filtro = new JPanel();
        filtro.add(new JLabel("Filtro:"));
        filtro.add(cbFiltro);
        filtro.add(new JLabel("Data:"));
        filtro.add(txtFiltroData);
        adicionarBotao(filtro, "Filtrar", this::carregarTabela);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(formulario, BorderLayout.NORTH);
        topo.add(botoes, BorderLayout.CENTER);
        topo.add(filtro, BorderLayout.SOUTH);

        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                preencherFormulario();
            }
        });

        // Destaca em vermelho os compromissos atrasados
        tabela.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean selecionado,
                    boolean foco, int linha, int coluna) {
                Component comp = super.getTableCellRendererComponent(
                        t, valor, selecionado, foco, linha, coluna);
                if (!selecionado) {
                    comp.setForeground(lista.get(linha).estaAtrasado() ? Color.RED : Color.BLACK);
                }
                return comp;
            }
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                LOG.fine("Aplicação encerrada pelo usuário");
            }
        });

        carregarTabela();
    }

    private void adicionarCampo(JPanel painel, String rotulo, JComponent campo) {
        painel.add(new JLabel(rotulo));
        painel.add(campo);
    }

    private void adicionarBotao(JPanel painel, String texto, Runnable acao) {
        JButton botao = new JButton(texto);
        botao.addActionListener(e -> {
            LOG.fine("Evento: clique no botão " + texto);
            acao.run();
        });
        painel.add(botao);
    }

    private void cadastrar() {
        Compromisso c = lerFormulario();
        if (c != null) {
            executar(new CadastrarCommand(dao, c));
        }
    }

    private void alterar() {
        Compromisso atual = selecionado();
        if (atual == null) {
            return;
        }
        Compromisso c = lerFormulario();
        if (c != null) {
            c.codigo = atual.codigo;
            executar(new AlterarCommand(dao, c));
        }
    }

    private void excluir() {
        Compromisso c = selecionado();
        if (c == null) {
            return;
        }
        int resposta = JOptionPane.showConfirmDialog(this, "Excluir \"" + c.descricao + "\"?",
                "Confirmação", JOptionPane.YES_NO_OPTION);
        LOG.finer("Resposta da confirmação de exclusão: " + resposta);
        if (resposta == JOptionPane.YES_OPTION) {
            executar(new ExcluirCommand(dao, c));
        }
    }

    private void concluir() {
        Compromisso c = selecionado();
        if (c != null) {
            c.situacao = "Concluído";
            executar(new AlterarCommand(dao, c));
        }
    }

    private void lembrete() {
        Compromisso c = selecionado();
        if (c != null) {
            try {
                new LembreteWhatsAppCommand(c).execute();
            } catch (Exception e) {
                erro("Não foi possível abrir o WhatsApp", e);
            }
        }
    }

    // Executa um comando que altera o banco e atualiza a tela
    private void executar(Command comando) {
        try {
            comando.execute();
            limpar();
            carregarTabela();
        } catch (Exception e) {
            erro("Erro ao executar a operação", e);
        }
    }

    private void carregarTabela() {
        String filtro = (String) cbFiltro.getSelectedItem();
        LOG.finer("Carregando tabela com filtro: " + filtro);
        try {
            LocalDate data = null;
            if (filtro.equals("Por data")) {
                data = LocalDate.parse(txtFiltroData.getText().trim(), DATA);
            }
            List<Compromisso> nova = dao.listar(filtro, data);
            modelo.setRowCount(0);
            lista = nova;
            for (Compromisso c : lista) {
                modelo.addRow(new Object[]{c.codigo, c.descricao, c.data.format(DATA),
                    c.horario.format(HORA), c.contato, c.telefone, c.situacao});
            }
        } catch (DateTimeParseException e) {
            aviso("Informe a data do filtro no formato dd/mm/aaaa.");
        } catch (Exception e) {
            erro("Erro ao consultar o banco", e);
        }
    }

    // Lê e valida os campos; retorna null se algo estiver errado
    private Compromisso lerFormulario() {
        Compromisso c = new Compromisso();
        c.descricao = txtDescricao.getText().trim();
        c.contato = txtContato.getText().trim();
        c.telefone = txtTelefone.getText().replaceAll("\\D", ""); // deixa só os números
        c.situacao = (String) cbSituacao.getSelectedItem();

        if (c.descricao.isEmpty() || c.contato.isEmpty()) {
            aviso("Preencha a descrição e o contato.");
            return null;
        }
        if (c.telefone.length() == 10 || c.telefone.length() == 11) {
            c.telefone = "55" + c.telefone; // código do Brasil
        }
        if (c.telefone.length() < 12 || c.telefone.length() > 13) {
            aviso("Telefone inválido. Informe o DDD e o número.");
            return null;
        }
        try {
            c.data = LocalDate.parse(txtData.getText().trim(), DATA);
            c.horario = LocalTime.parse(txtHorario.getText().trim(), HORA);
        } catch (DateTimeParseException e) {
            aviso("Data (dd/mm/aaaa) ou horário (hh:mm) inválido.");
            return null;
        }
        LOG.finer("Formulário validado: " + c.descricao);
        return c;
    }

    private Compromisso selecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            aviso("Selecione um compromisso na tabela.");
            return null;
        }
        return lista.get(linha);
    }

    private void preencherFormulario() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            return;
        }
        Compromisso c = lista.get(linha);
        LOG.fine("Evento: seleção do compromisso " + c.codigo);
        txtDescricao.setText(c.descricao);
        txtData.setText(c.data.format(DATA));
        txtHorario.setText(c.horario.format(HORA));
        txtContato.setText(c.contato);
        txtTelefone.setText(c.telefone);
        cbSituacao.setSelectedItem(c.situacao);
    }

    private void limpar() {
        LOG.finer("Limpando formulário");
        txtDescricao.setText("");
        txtData.setText("");
        txtHorario.setText("");
        txtContato.setText("");
        txtTelefone.setText("");
        cbSituacao.setSelectedIndex(0);
        tabela.clearSelection();
    }

    private void aviso(String mensagem) {
        LOG.fine("Aviso ao usuário: " + mensagem);
        JOptionPane.showMessageDialog(this, mensagem);
    }

    private void erro(String mensagem, Exception e) {
        LOG.log(Level.SEVERE, mensagem + ": " + e);
        JOptionPane.showMessageDialog(this, mensagem + ":\n" + e.getMessage(),
                "Erro", JOptionPane.ERROR_MESSAGE);
    }
}
