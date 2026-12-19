package com.parking;

import com.parking.service.ParkingLotController;
import com.parking.ui.ParkingLotFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Application entry point for SmartPark - Parking Lot Slot Allocation & Tariff System.
 */
public class Main {
    public static void main(String[] args) {
        configureLookAndFeel();

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                ParkingLotController controller = new ParkingLotController();
                controller.seedDemoData();
                ParkingLotFrame frame = new ParkingLotFrame(controller);
                frame.setVisible(true);
            }
        });
    }

    private static void configureLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing Metal look-and-feel if unavailable.
        }
    }
}
