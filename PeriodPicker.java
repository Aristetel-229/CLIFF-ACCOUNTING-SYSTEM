import java.awt.Dimension;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;

/** The "Period" drop-down used by the General Ledger, the 12 Columnar Worksheet and Financial statements. */
public final class PeriodPicker {
    public final JComboBox<Object> box = Ui.combo(new Object[0]);
    private Runnable onChange = () -> { };
    private boolean loading;

    public PeriodPicker() {
        box.setPreferredSize(new Dimension(330, 44));
        box.getAccessibleContext().setAccessibleName("Accounting period");
        box.setToolTipText("Choose which accounting period to show");
        box.addActionListener(e -> { if (!loading) onChange.run(); });
    }

    public PeriodPicker onChange(Runnable r) { onChange = r; return this; }

    /** Reloads the list, keeping the chosen period (or the current period the first time). */
    public void reload() {
        Db.Period keep = selected();
        List<Db.Period> ps = Db.periods();
        loading = true;
        box.setModel(new DefaultComboBoxModel<>(ps.toArray()));
        Db.Period pick = ps.get(ps.size() - 1);
        if (keep != null) for (Db.Period p : ps) if (p.id == keep.id) pick = p;
        box.setSelectedItem(pick);
        loading = false;
    }

    public void select(Db.Period p) {
        for (int i = 0; i < box.getItemCount(); i++)
            if (box.getItemAt(i).equals(p)) { box.setSelectedIndex(i); return; }
    }

    public Db.Period selected() {
        Object o = box.getSelectedItem();
        return o instanceof Db.Period ? (Db.Period) o : null;
    }
}
