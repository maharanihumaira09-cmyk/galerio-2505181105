package gui;

import java.awt.Dimension;
import javax.swing.JPanel;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;

/** Wadah kartu yang lebarnya selalu mengikuti jendela sehingga hanya tergulir ke bawah. */
public class PanelKartu extends JPanel implements Scrollable {

    public PanelKartu() {
        super(new LayoutKartu(22));
        setOpaque(false);
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(java.awt.Rectangle r, int o, int d) {
        return 24;
    }

    @Override
    public int getScrollableBlockIncrement(java.awt.Rectangle r, int o, int d) {
        return o == SwingConstants.VERTICAL ? r.height - 40 : r.width;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }
}
