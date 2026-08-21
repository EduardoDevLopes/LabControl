package br.com.labcontrol.view;

import br.com.labcontrol.exception.ValidacaoException;
import br.com.labcontrol.model.Equipamento;
import br.com.labcontrol.model.PerfilUsuario;
import br.com.labcontrol.model.StatusEquipamento;
import br.com.labcontrol.service.EquipamentoService;
import br.com.labcontrol.util.ServiceFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Tela de cadastro/edição/exclusão de equipamentos.
 *
 * Refatoração: toda validação de campos (nome/descrição vazios,
 * conversão da quantidade, checagem de quantidade negativa) que antes
 * ocorria dentro de btnCadastrarActionPerformed/btnAtualizarActionPerformed
 * foi movida para EquipamentoService. A view lida apenas com leitura dos
 * componentes Swing e exibição de mensagens (SRP), e trata
 * NumberFormatException/ValidacaoException de forma centralizada.
 */
public class EquipamentoFrame extends JFrame {

    private final PerfilUsuario perfilUsuario;
    private final EquipamentoService equipamentoService;

    private List<Equipamento> listaEquipamentos;

    private JTextField txtNome;
    private JTextField txtDescricao;
    private JTextField txtQuantidade;
    private JComboBox<StatusEquipamento> cbStatus;
    private JTable tblEquipamentos;

    public EquipamentoFrame(PerfilUsuario perfilUsuario) {
        this(perfilUsuario, ServiceFactory.equipamentoService());
    }

    public EquipamentoFrame(PerfilUsuario perfilUsuario, EquipamentoService equipamentoService) {
        this.perfilUsuario = perfilUsuario;
        this.equipamentoService = equipamentoService;
        initComponents();
        setLocationRelativeTo(null);
        carregarTabela();
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                new MenuPrincipalFrame(perfilUsuario).setVisible(true);
            }
        });
    }

    private void initComponents() {
        setTitle("LabControl - Cadastro de Equipamentos");
        setLayout(new BorderLayout(8, 8));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtNome = new JTextField(20);
        txtDescricao = new JTextField(20);
        txtQuantidade = new JTextField(6);
        cbStatus = new JComboBox<>(StatusEquipamento.values());

        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("Nome:"), gbc);
        gbc.gridx = 1; form.add(txtNome, gbc);

        gbc.gridx = 0; gbc.gridy = 1; form.add(new JLabel("Descrição:"), gbc);
        gbc.gridx = 1; form.add(txtDescricao, gbc);

        gbc.gridx = 0; gbc.gridy = 2; form.add(new JLabel("Quantidade:"), gbc);
        gbc.gridx = 1; form.add(txtQuantidade, gbc);

        gbc.gridx = 0; gbc.gridy = 3; form.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1; form.add(cbStatus, gbc);

        tblEquipamentos = new JTable(new DefaultTableModel(
            new Object[0][0], new String[]{"Nome", "Descrição", "Quantidade", "Status"}) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblEquipamentos.getTableHeader().setReorderingAllowed(false);
        tblEquipamentos.getSelectionModel().addListSelectionListener(evt -> preencherFormComSelecao());

        JButton btnCadastrar = new JButton("Cadastrar");
        btnCadastrar.addActionListener(evt -> cadastrar());

        JButton btnAtualizar = new JButton("Atualizar");
        btnAtualizar.addActionListener(evt -> atualizar());

        JButton btnExcluir = new JButton("Excluir");
        btnExcluir.addActionListener(evt -> excluir());

        JButton btnLimpar = new JButton("Limpar");
        btnLimpar.addActionListener(evt -> limparCampos());

        JButton btnMenu = new JButton("Menu");
        btnMenu.addActionListener(evt -> dispose());

        JPanel botoes = new JPanel();
        botoes.add(btnCadastrar);
        botoes.add(btnAtualizar);
        botoes.add(btnExcluir);
        botoes.add(btnLimpar);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(form, BorderLayout.NORTH);
        topo.add(botoes, BorderLayout.SOUTH);

        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tblEquipamentos), BorderLayout.CENTER);
        add(btnMenu, BorderLayout.SOUTH);

        setPreferredSize(new Dimension(560, 480));
        pack();
    }

    private void carregarTabela() {
        listaEquipamentos = equipamentoService.listarTodos();
        preencherTabela(listaEquipamentos);
    }

    private void preencherTabela(List<Equipamento> equipamentos) {
        DefaultTableModel modelo = (DefaultTableModel) tblEquipamentos.getModel();
        modelo.setRowCount(0);
        for (Equipamento e : equipamentos) {
            modelo.addRow(new Object[]{e.getNome(), e.getDescricao(), e.getQuantidade(), e.getStatus()});
        }
    }

    private void cadastrar() {
        try {
            Equipamento equipamento = lerFormulario();
            equipamentoService.cadastrar(equipamento);
            carregarTabela();
            limparCampos();
        } catch (ValidacaoException | NumberFormatException e) {
            JOptionPane.showMessageDialog(this, mensagemAmigavel(e));
        }
    }

    private void atualizar() {
        int linha = tblEquipamentos.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um equipamento para atualizar.");
            return;
        }
        try {
            Equipamento selecionado = listaEquipamentos.get(linha);
            Equipamento atualizado = lerFormulario();
            atualizado.setId(selecionado.getId());

            equipamentoService.atualizar(atualizado);
            carregarTabela();
            limparCampos();
        } catch (ValidacaoException | NumberFormatException e) {
            JOptionPane.showMessageDialog(this, mensagemAmigavel(e));
        }
    }

    private void excluir() {
        int linha = tblEquipamentos.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um equipamento.");
            return;
        }
        Equipamento e = listaEquipamentos.get(linha);
        equipamentoService.excluir(e.getId());
        carregarTabela();
        limparCampos();
    }

    private void preencherFormComSelecao() {
        int linha = tblEquipamentos.getSelectedRow();
        if (linha < 0) {
            return;
        }
        Equipamento e = listaEquipamentos.get(linha);
        txtNome.setText(e.getNome());
        txtDescricao.setText(e.getDescricao());
        txtQuantidade.setText(String.valueOf(e.getQuantidade()));
        cbStatus.setSelectedItem(e.getStatus());
    }

    private Equipamento lerFormulario() {
        String qtdTexto = txtQuantidade.getText().trim();
        int quantidade = qtdTexto.isEmpty() ? -1 : Integer.parseInt(qtdTexto);

        return new Equipamento(
            txtNome.getText(),
            txtDescricao.getText(),
            quantidade,
            (StatusEquipamento) cbStatus.getSelectedItem()
        );
    }

    private void limparCampos() {
        txtNome.setText("");
        txtDescricao.setText("");
        txtQuantidade.setText("");
        cbStatus.setSelectedIndex(0);
    }

    private String mensagemAmigavel(Exception e) {
        if (e instanceof NumberFormatException) {
            return "Informe uma quantidade numérica válida.";
        }
        return e.getMessage();
    }
}
