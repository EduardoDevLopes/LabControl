package br.com.labcontrol.view;

import br.com.labcontrol.model.Equipamento;
import br.com.labcontrol.model.PerfilUsuario;
import br.com.labcontrol.service.EquipamentoService;
import br.com.labcontrol.util.ServiceFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Tela de consulta/busca de equipamentos (somente leitura).
 * A lógica de filtragem (LIKE %nome%) permanece encapsulada em
 * EquipamentoService#buscarPorNome, mantendo a view livre de SQL.
 */
public class ConsultaEquipamentoFrame extends JFrame {

    private final PerfilUsuario perfilUsuario;
    private final EquipamentoService equipamentoService;

    private JTextField txtBuscar;
    private JTable tblConsulta;
    private JLabel lblMensagem;

    public ConsultaEquipamentoFrame(PerfilUsuario perfilUsuario) {
        this(perfilUsuario, ServiceFactory.equipamentoService());
    }

    public ConsultaEquipamentoFrame(PerfilUsuario perfilUsuario, EquipamentoService equipamentoService) {
        this.perfilUsuario = perfilUsuario;
        this.equipamentoService = equipamentoService;
        initComponents();
        setLocationRelativeTo(null);
        carregarTabelaCompleta();
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                new MenuPrincipalFrame(perfilUsuario).setVisible(true);
            }
        });
    }

    private void initComponents() {
        setTitle("LabControl - Consulta de Equipamentos");
        setLayout(new BorderLayout(8, 8));

        txtBuscar = new JTextField(20);
        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.addActionListener(evt -> buscar());

        JButton btnMenu = new JButton("Menu");
        btnMenu.addActionListener(evt -> dispose());

        JPanel topo = new JPanel();
        topo.add(new JLabel("Buscar:"));
        topo.add(txtBuscar);
        topo.add(btnBuscar);
        topo.add(btnMenu);

        tblConsulta = new JTable(new DefaultTableModel(
            new Object[0][0], new String[]{"Nome", "Descrição", "Status"}) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblConsulta.getTableHeader().setReorderingAllowed(false);

        lblMensagem = new JLabel(" ");

        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tblConsulta), BorderLayout.CENTER);
        add(lblMensagem, BorderLayout.SOUTH);

        setPreferredSize(new Dimension(520, 400));
        pack();
    }

    private void carregarTabelaCompleta() {
        preencherTabela(equipamentoService.listarTodos());
        lblMensagem.setText(" ");
    }

    private void buscar() {
        List<Equipamento> resultados = equipamentoService.buscarPorNome(txtBuscar.getText());
        preencherTabela(resultados);
        lblMensagem.setText(resultados.isEmpty() ? "Nenhum equipamento encontrado." : " ");
    }

    private void preencherTabela(List<Equipamento> equipamentos) {
        DefaultTableModel modelo = (DefaultTableModel) tblConsulta.getModel();
        modelo.setRowCount(0);
        for (Equipamento e : equipamentos) {
            modelo.addRow(new Object[]{e.getNome(), e.getDescricao(), e.getStatus()});
        }
    }
}
