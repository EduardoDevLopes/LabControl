package br.com.labcontrol.main;

import br.com.labcontrol.view.LoginFrame;

import java.awt.EventQueue;

/**
 * Ponto de entrada da aplicação desktop (Java Swing).
 */
public class Main {

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
