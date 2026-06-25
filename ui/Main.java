package ui;

import ui.gui.GuiApp;
import javax.swing.SwingUtilities;

/**
 * 统一入口。通过命令行参数切换控制台模式和 GUI 模式。
 *
 * 用法：
 *   java ui.Main           控制台模式（默认）
 *   java ui.Main --gui     GUI 模式
 */
public class Main {
    public static void main(String[] args) {
        if (args.length > 0 && "--gui".equals(args[0])) {
            // GUI 模式：在事件分发线程启动
            SwingUtilities.invokeLater(() -> {
                GuiApp app = new GuiApp();
                app.start();
            });
        } else {
            // 控制台模式（向后兼容）
            ConsoleUI.main(args);
        }
    }
}
