package br.com.labcontrol.view;

import br.com.labcontrol.exception.AutenticacaoException;
import br.com.labcontrol.exception.ValidacaoException;
import br.com.labcontrol.model.Usuario;
import br.com.labcontrol.service.UsuarioService;
import br.com.labcontrol.util.ServiceFactory;

import javax.swing.*;
import java.awt.*;

/**
 * Tela de login.
 *
 * Refatoração em relação à versão original: o método
 * btnEntrarActionPerformed não instancia mais um DAO diretamente nem
 * decide o que fazer com um retorno "null" — toda a regra de
 * autenticação (campos obrigatórios, verificação de credenciais) foi
 * movida para UsuarioService#autenticar, que agora sinaliza falhas por
 * exceção. A view apenas captura a exceção e mostra a mensagem.
 */
public class LoginFrame extends JFrame {

    private final UsuarioService usuarioService;

    private JTextField txtUsuario;
    private JTextField txtSenha;

    public LoginFrame() {
        this(ServiceFactory.usuarioService());
    }

    public LoginFrame(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
        initComponents();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    }

    private void initComponents() {
        setTitle("LabControl - Login");
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);

        gbc.gridx = 0;
        gbc.gridy = 0;
        add(new JLabel("Usuário:"), gbc);

        txtUsuario = new JTextField(20);
        gbc.gridx = 1;
        add(txtUsuario, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        add(new JLabel("Senha:"), gbc);

        txtSenha = new JPasswordField(20);
        gbc.gridx = 1;
        add(txtSenha, gbc);

        JButton btnEntrar = new JButton("Entrar");
        btnEntrar.addActionListener(evt -> autenticar());
        gbc.gridx = 1;
        gbc.gridy = 2;
        add(btnEntrar, gbc);

        pack();
    }

    private void autenticar() {
        try {
            Usuario usuario = usuarioService.autenticar(txtUsuario.getText(), txtSenha.getText());
            new MenuPrincipalFrame(usuario.getPerfil()).setVisible(true);
            this.dispose();
        } catch (ValidacaoException | AutenticacaoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}
