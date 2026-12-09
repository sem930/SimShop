import model.SimShopModel;
import view.SimShopFrame;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SimShopModel model = new SimShopModel();
            new SimShopFrame(model).setVisible(true);
        });
    }
}
