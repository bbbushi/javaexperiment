package ui.gui;

import javax.swing.*;

/**
 * 主窗口菜单栏。提供文件操作和帮助入口。
 */
public class MainMenuBar extends JMenuBar {
    private final MainWindow mainWindow;

    public MainMenuBar(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
        initMenus();
    }

    private void initMenus() {
        // ---- 文件菜单 ----
        JMenu fileMenu = new JMenu("文件(F)");
        fileMenu.setMnemonic('F');

        JMenuItem loadItem = new JMenuItem("加载数据");
        loadItem.setMnemonic('L');
        loadItem.addActionListener(e -> mainWindow.loadData());
        fileMenu.add(loadItem);

        JMenuItem saveItem = new JMenuItem("保存数据");
        saveItem.setMnemonic('S');
        saveItem.addActionListener(e -> mainWindow.saveData());
        fileMenu.add(saveItem);

        fileMenu.addSeparator();

        JMenuItem exitItem = new JMenuItem("退出");
        exitItem.setMnemonic('X');
        exitItem.addActionListener(e -> mainWindow.dispatchEvent(
                new java.awt.event.WindowEvent(mainWindow,
                        java.awt.event.WindowEvent.WINDOW_CLOSING)));
        fileMenu.add(exitItem);

        add(fileMenu);

        // ---- 帮助菜单 ----
        JMenu helpMenu = new JMenu("帮助(H)");
        helpMenu.setMnemonic('H');

        JMenuItem aboutItem = new JMenuItem("关于");
        aboutItem.setMnemonic('A');
        aboutItem.addActionListener(e ->
                JOptionPane.showMessageDialog(mainWindow,
                        "学生成绩管理系统 v1.0\n\n"
                                + "基于 Swing 的图形化管理工具。\n"
                                + "支持学生管理、成绩录入和统计报表。",
                        "关于",
                        JOptionPane.INFORMATION_MESSAGE));
        helpMenu.add(aboutItem);

        add(helpMenu);
    }
}
