package com.zuanda.client;

import com.formdev.flatlaf.FlatLightLaf;
import com.zuanda.client.ui.MainFrame;

import javax.swing.*;

public class ClientApplication {
    public static void main(String[] args) {
        FlatLightLaf.setup();

        // Локализация стандартных кнопок диалогов Swing
        UIManager.put("OptionPane.yesButtonText", "Да");
        UIManager.put("OptionPane.noButtonText", "Нет");
        UIManager.put("OptionPane.cancelButtonText", "Отмена");
        UIManager.put("OptionPane.okButtonText", "ОК");

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
