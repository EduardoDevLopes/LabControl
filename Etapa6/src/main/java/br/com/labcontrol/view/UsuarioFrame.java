package br.com.labcontrol.view;

import br.com.labcontrol.exception.ValidacaoException;
import br.com.labcontrol.model.PerfilUsuario;
import br.com.labcontrol.model.Usuario;
import br.com.labcontrol.service.UsuarioService;
import br.com.labcontrol.util.ServiceFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Tela de cadastro/edição/exclusão de usuários.
 * Mesma refatoração aplicada em EquipamentoFrame: validações movidas
 * para UsuarioService, view responsável apenas por Swing.
 */
public class UsuarioFrame extends JFrame {

    private final PerfilUsuario perfilUsuario;
    private final UsuarioService usuarioService;

    private List<Usuario> listaUsuarios;

    private JTextField txtNome;
    private JTextField txtEmail;
    private JTextField txtLogin;
    private JTextField txtSenha;
    private JComboBox<PerfilUsuario> cbPerfil;
    private JTable tblUsuarios;

    public UsuarioFrame(PerfilUsuario perfilUsuario) {
        this(perfilUsuario, ServiceFactory.usuarioService());
    }

    public UsuarioFrame(PerfilUsuario perfilUsuario, UsuarioService usuarioService) {
        this.perfilUsuario = perfilUsuario;
        this.usuarioService = usuarioService;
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
        setTitle("LabControl - Cadastro de Usuários");
        setLayout(new BorderLayout(8, 8));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtNome = new JTextField(20);
        txtEmail = new JTextField(20);
        txtLogin = new JTextField(20);
        txtSenha = new JPasswordField(20);
        cbPerfil = new JComboBox<>(PerfilUsuario.values());

        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("Nome:"), gbc);
        gbc.gridx = 1; form.add(txtNome, gbc);

        gbc.gridx = 0; gbc.gridy = 1; form.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; form.add(txtEmail, gbc);

        gbc.gridx = 0; gbc.gridy = 2; form.add(new JLabel("Login:"), gbc);
        gbc.gridx = 1; form.add(txtLogin, gbc);

        gbc.gridx = 0; gbc.gridy = 3; form.add(new JLabel("Senha:"), gbc);
        gbc.gridx = 1; form.add(txtSenha, gbc);

        gbc.gridx = 0; gbc.gridy = 4; form.add(new JLabel("Perfil:"), gbc);
        gbc.gridx = 1; form.add(cbPerfil, gbc);

        tblUsuarios = new JTable(new DefaultTableModel(
            new Object[0][0], new String[]{"Nome", "Email", "Login", "Perfil"}) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblUsuarios.getTableHeader().setReorderingAllowed(false);
        tblUsuarios.getSelectionModel().addListSelectionListener(evt -> preencherFormComSelecao());

        JButton btnAdicionar = new JButton("Adicionar");
        btnAdicionar.addActionListener(evt -> adicionar());

        JButton btnEditar = new JButton("Editar");
        btnEditar.addActionListener(evt -> editar());

        JButton btnExcluir = new JButton("Excluir");
        btnExcluir.addActionListener(evt -> excluir());

        JButton btnLimpar = new JButton("Limpar");
        btnLimpar.addActionListener(evt -> limparCampos());

        JButton btnMenu = new JButton("Menu");
        btnMenu.addActionListener(evt -> dispose());

        JPanel botoes = new JPanel();
        botoes.add(btnAdicionar);
        botoes.add(btnEditar);
        botoes.add(btnExcluir);
        botoes.add(btnLimpar);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(form, BorderLayout.NORTH);
        topo.add(botoes, BorderLayout.SOUTH);

        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tblUsuarios), BorderLayout.CENTER);
        add(btnMenu, BorderLayout.SOUTH);

        setPreferredSize(new Dimension(560, 480));
        pack();
    }

    private void carregarTabela() {
        listaUsuarios = usuarioService.listarTodos();
        preencherTabela(listaUsuarios);
    }

    private void preencherTabela(List<Usuario> usuarios) {
        DefaultTableModel modelo = (DefaultTableModel) tblUsuarios.getModel();
        modelo.setRowCount(0);
        for (Usuario u : usuarios) {
            modelo.addRow(new Object[]{u.getNome(), u.getEmail(), u.getLogin(), u.getPerfil()});
        }
    }

    private void adicionar() {
        try {
            usuarioService.cadastrar(lerFormulario());
            carregarTabela();
            limparCampos();
        } catch (ValidacaoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void editar() {
        int linha = tblUsuarios.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um usuário para editar.");
            return;
        }
        try {
            Usuario selecionado = listaUsuarios.get(linha);
            Usuario atualizado = lerFormulario();
            atualizado.setId(selecionado.getId());

            usuarioService.atualizar(atualizado);
            carregarTabela();
            limparCampos();
        } catch (ValidacaoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void excluir() {
        int linha = tblUsuarios.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um usuário.");
            return;
        }
        Usuario u = listaUsuarios.get(linha);
        usuarioService.excluir(u.getId());
        carregarTabela();
        limparCampos();
    }

    private void preencherFormComSelecao() {
        int linha = tblUsuarios.getSelectedRow();
        if (linha < 0) {
            return;
        }
        Usuario u = listaUsuarios.get(linha);
        txtNome.setText(u.getNome());
        txtEmail.setText(u.getEmail());
        txtLogin.setText(u.getLogin());
        txtSenha.setText(u.getSenha());
        cbPerfil.setSelectedItem(u.getPerfil());
    }

    private Usuario lerFormulario() {
        return new Usuario(
            txtNome.getText(),
            txtEmail.getText(),
            (PerfilUsuario) cbPerfil.getSelectedItem(),
            txtLogin.getText(),
            txtSenha.getText()
        );
    }

    private void limparCampos() {
        txtNome.setText("");
        txtEmail.setText("");
        txtLogin.setText("");
        txtSenha.setText("");
        cbPerfil.setSelectedIndex(0);
    }
}
