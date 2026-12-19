package com.parking.ui;

import com.parking.service.ParkingLotController;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * Modal dialog displaying either an entry ticket, a checkout billing preview,
 * or a finalized tax invoice with options to confirm payment or save as text.
 */
public class ReceiptDialog extends JDialog {
    private boolean paymentConfirmed = false;
    private String selectedPaymentMethod = "UPI";

    public ReceiptDialog(Frame owner,
                         String title,
                         final String contentText,
                         boolean showPaymentControls,
                         final ParkingLotController controller,
                         final String defaultFileName) {
        super(owner, title, true);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(Theme.BG_APP);

        JTextArea textArea = new JTextArea(contentText);
        textArea.setEditable(false);
        textArea.setFont(Theme.FONT_MONO);
        textArea.setBackground(Theme.BG_CARD);
        textArea.setForeground(Theme.TEXT_PRIMARY);
        textArea.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        textArea.setCaretPosition(0);

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(Theme.BORDER_LIGHT));

        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setBackground(Theme.BG_APP);
        centerWrapper.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 12));
        centerWrapper.add(scrollPane, BorderLayout.CENTER);
        add(centerWrapper, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(8, 8));
        bottomPanel.setBackground(Theme.BG_APP);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));

        final JComboBox<String> paymentBox = new JComboBox<String>(new String[]{"UPI", "Cash", "Debit/Credit Card"});
        paymentBox.setFont(Theme.FONT_BODY);

        if (showPaymentControls) {
            JPanel payPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            payPanel.setBackground(Theme.BG_APP);
            JLabel payLabel = new JLabel("Payment Method:");
            payLabel.setFont(Theme.FONT_LABEL);
            payPanel.add(payLabel);
            payPanel.add(paymentBox);
            bottomPanel.add(payPanel, BorderLayout.NORTH);
        }

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonPanel.setBackground(Theme.BG_APP);

        JButton saveBtn = new JButton("Save as .txt");
        saveBtn.setFont(Theme.FONT_BODY);
        saveBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFileChooser chooser = new JFileChooser();
                chooser.setSelectedFile(new File(defaultFileName));
                if (chooser.showSaveDialog(ReceiptDialog.this) == JFileChooser.APPROVE_OPTION) {
                    try {
                        controller.saveReceiptText(contentText, chooser.getSelectedFile());
                        JOptionPane.showMessageDialog(ReceiptDialog.this,
                                "Saved to " + chooser.getSelectedFile().getAbsolutePath(),
                                "Export Successful", JOptionPane.INFORMATION_MESSAGE);
                    } catch (IOException ex) {
                        JOptionPane.showMessageDialog(ReceiptDialog.this,
                                "Failed to save file: " + ex.getMessage(),
                                "Export Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });
        buttonPanel.add(saveBtn);

        if (showPaymentControls) {
            JButton confirmBtn = new JButton("Confirm Payment & Release Slot");
            confirmBtn.setFont(Theme.FONT_LABEL);
            confirmBtn.setBackground(Theme.STATUS_AVAILABLE_BORDER);
            confirmBtn.setForeground(Theme.TEXT_WHITE);
            confirmBtn.setOpaque(true);
            confirmBtn.setBorderPainted(false);
            confirmBtn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    selectedPaymentMethod = (String) paymentBox.getSelectedItem();
                    paymentConfirmed = true;
                    dispose();
                }
            });
            buttonPanel.add(confirmBtn);
        }

        JButton closeBtn = new JButton(showPaymentControls ? "Cancel" : "Close");
        closeBtn.setFont(Theme.FONT_BODY);
        closeBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        buttonPanel.add(closeBtn);

        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(bottomPanel, BorderLayout.SOUTH);

        setSize(470, showPaymentControls ? 540 : 490);
        setLocationRelativeTo(owner);
    }

    public boolean isPaymentConfirmed() {
        return paymentConfirmed;
    }

    public String getSelectedPaymentMethod() {
        return selectedPaymentMethod;
    }
}
