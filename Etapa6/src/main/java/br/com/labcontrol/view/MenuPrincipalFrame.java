package br.com.labcontrol.view;

import br.com.labcontrol.model.PerfilUsuario;
import br.com.labcontrol.service.AutorizacaoService;
import br.com.labcontrol.util.ServiceFactory;

import javax.swing.*;
import java.awt.*;

/**
 * Menu principal.
 *
 * Refatoração: o método configurarPermissoes() original comparava
 * Strings ("Administrador", "Técnico de Laboratório", ...) com if/else.
 * Agora a decisão de o que exibir é delegada a AutorizacaoService,
 * mantendo a view responsável apenas por montar e exibir componentes
 * (SRP).
 */
public class MenuPrincipalFrame extends JFrame {

    private final PerfilUsuario perfilUsuario;
    private final AutorizacaoService autorizacaoService;

    public MenuPrincipalFrame(PerfilUsuario perfilUsuario) {
        this(perfilUsuario, ServiceFactory.autorizacaoService());
    }

    public MenuPrincipalFrame(PerfilUsuario perfilUsuario, AutorizacaoService autorizacaoService) {
        this.perfilUsuario = perfilUsuario;
        this.autorizacaoService = autorizacaoService;
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("LabControl - Sistema de Gestão de Equipamentos de Laboratório");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(new GridLayout(0, 1, 8, 8));

        JButton btnUsuarios = new JButton("Gerenciar Usuários");
        btnUsuarios.setVisible(autorizacaoService.podeGerenciarUsuarios(perfilUsuario));
        btnUsuarios.addActionListener(evt -> {
            new UsuarioFrame(perfilUsuario).setVisible(true);
            this.dispose();
        });

        JButton btnEquipamentos = new JButton("Gerenciar Equipamentos");
        btnEquipamentos.setVisible(autorizacaoService.podeGerenciarEquipamentos(perfilUsuario));
        btnEquipamentos.addActionListener(evt -> {
            new EquipamentoFrame(perfilUsuario).setVisible(true);
            this.dispose();
        });

        JButton btnConsultar = new JButton("Consultar Equipamentos");
        btnConsultar.setVisible(autorizacaoService.podeConsultarEquipamentos(perfilUsuario));
        btnConsultar.addActionListener(evt -> {
            new ConsultaEquipamentoFrame(perfilUsuario).setVisible(true);
            this.dispose();
        });

        JButton btnSair = new JButton("Sair");
        btnSair.addActionListener(evt -> {
            new LoginFrame().setVisible(true);
            this.dispose();
        });

        add(btnUsuarios);
        add(btnEquipamentos);
        add(btnConsultar);
        add(btnSair);

        setPreferredSize(new Dimension(320, 220));
        pack();
    }
}
