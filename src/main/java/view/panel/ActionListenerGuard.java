package view.panel;

import java.awt.event.ActionListener;
import javax.swing.JComboBox;

final class ActionListenerGuard {

    private ActionListenerGuard() {
    }

    static void tanpaEvent(JComboBox<?> combo, Runnable aksi) {
        ActionListener[] listeners = combo.getActionListeners();
        for (ActionListener l : listeners) {
            combo.removeActionListener(l);
        }
        try {
            aksi.run();
        } finally {
            for (ActionListener l : listeners) {
                combo.addActionListener(l);
            }
        }
    }
}
