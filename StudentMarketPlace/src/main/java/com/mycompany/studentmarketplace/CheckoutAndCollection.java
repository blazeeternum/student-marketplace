/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.studentmarketplace;

import com.mycompany.studentmarketplace.StudentMarketPlace.BillingBreakdown;
import com.mycompany.studentmarketplace.StudentMarketPlace.CartItem;
import com.mycompany.studentmarketplace.StudentMarketPlace.MarketplaceManager;
import com.mycompany.studentmarketplace.StudentMarketPlace.OrderReceipt;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Checkout & Collection screen for selecting campus pickup details, confirming
 * purchase, generating a receipt, and updating in-memory item stock.
 *
 * @author Lau Min Hoong, Lau Zen Hao
 */
public class CheckoutAndCollection extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(CheckoutAndCollection.class.getName());
    private final MarketplaceManager manager = MarketplaceManager.getInstance();
    private String pickupDayText;
    private OrderReceipt activeReceipt;

    /**
     * Creates new form CheckoutAndCollection
     */
    public CheckoutAndCollection() {
        initComponents();
        setupForm();
    }

    private void setupForm() {
        setTitle("Student MarketPlace - Checkout & Collection");
        setLocationRelativeTo(null);

        StudentMarketPlace.wireNavigation(
                this,
                StudentMarketPlace.SCREEN_CHECKOUT,
                btnBrowse4,
                btnSell4,
                btnOffers4,
                btnCart4,
                btnCheckout4,
                false);

        pickupDayText = "Tomorrow (" + LocalDate.now().plusDays(1) + ")";
        jLabel4.setText("Pickup day: " + pickupDayText);

        jComboBox1.setModel(new DefaultComboBoxModel<>(MarketplaceManager.PICKUP_LOCATIONS));

        jTextArea1.setEditable(false);
        jTextArea1.setFont(new Font("Monospaced", Font.PLAIN, 12));
        jTextArea1.setLineWrap(true);
        jTextArea1.setWrapStyleWord(true);

        jTextField1.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateOrderPreview();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateOrderPreview();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateOrderPreview();
            }
        });

        ActionListener previewUpdater = e -> updateOrderPreview();
        jComboBox1.addActionListener(previewUpdater);
        jRadioButton1.addActionListener(previewUpdater);
        jRadioButton2.addActionListener(previewUpdater);
        jRadioButton3.addActionListener(previewUpdater);
        jRadioButton4.addActionListener(previewUpdater);
        jRadioButton5.addActionListener(previewUpdater);
        jRadioButton7.addActionListener(previewUpdater);

        jButton1.addActionListener(e -> handleConfirmPurchase());
        jButton2.addActionListener(e -> StudentMarketPlace.navigateTo(this, StudentMarketPlace.SCREEN_CART));

        updateOrderPreview();
    }

    private String getSelectedPickupTime() {
        if (jRadioButton1.isSelected()) {
            return jRadioButton1.getText();
        }
        if (jRadioButton2.isSelected()) {
            return jRadioButton2.getText();
        }
        if (jRadioButton3.isSelected()) {
            return jRadioButton3.getText();
        }
        if (jRadioButton4.isSelected()) {
            return jRadioButton4.getText();
        }
        return null;
    }

    private String getSelectedPaymentMethod() {
        if (jRadioButton5.isSelected()) {
            return jRadioButton5.getText();
        }
        if (jRadioButton6.isSelected()) {
            return jRadioButton6.getText();
        }
        if (jRadioButton7.isSelected()) {
            return jRadioButton7.getText();
        }
        return null;
    }

    private void updateOrderPreview() {
        List<CartItem> cart = manager.getCart();
        if (cart.isEmpty()) {
            if (activeReceipt != null) {
                jLabel8.setText("Official Receipt");
                jTextArea1.setText(activeReceipt.formatReceiptText());
            } else {
                jLabel8.setText("Order preview");
                jTextArea1.setText(
                        "Your shopping cart is currently empty.\n\n"
                        + "Please browse items and add them to your cart\n"
                        + "before confirming a campus collection order.");
            }
            jTextArea1.setCaretPosition(0);
            return;
        }

        activeReceipt = null;
        jLabel8.setText("Order preview");

        String buyer = jTextField1.getText().trim();
        String location = jComboBox1.getSelectedItem() != null
                ? jComboBox1.getSelectedItem().toString()
                : "(not selected)";
        String time = getSelectedPickupTime();
        String payment = getSelectedPaymentMethod();
        BillingBreakdown b = manager.calculateBilling();

        StringBuilder sb = new StringBuilder();
        sb.append("========== ORDER PREVIEW ==========\n");
        sb.append("Buyer        : ").append(buyer.isEmpty() ? "(enter your name)" : buyer).append("\n");
        sb.append("Location     : ").append(location).append("\n");
        sb.append("Pickup Day   : ").append(pickupDayText).append("\n");
        sb.append("Pickup Time  : ").append(time != null ? time : "(select pickup time)").append("\n");
        sb.append("Payment      : ").append(payment != null ? payment : "(select payment)").append("\n");
        sb.append("-----------------------------------\n");
        for (CartItem line : cart) {
            sb.append(String.format("  %s x%d -> RM %.2f\n",
                    line.getDisplayName(), line.getQuantity(), line.getLineGross()));
        }
        sb.append("-----------------------------------\n");
        sb.append(String.format("Gross Subtotal   : RM %7.2f\n", b.getGrossTotal()));
        sb.append(String.format("Item Bundles     :-RM %7.2f\n", b.getItemBundleDiscount()));
        sb.append(String.format("Campus Bundle 5%% :-RM %7.2f\n", b.getCartBundleDiscount()));
        sb.append("-----------------------------------\n");
        sb.append(String.format("TOTAL PAYABLE    : RM %7.2f\n", b.getNetTotal()));
        sb.append("===================================");
        jTextArea1.setText(sb.toString());
        jTextArea1.setCaretPosition(0);
    }

    private void handleConfirmPurchase() {
        if (manager.getCart().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Your shopping cart is empty. Add items before checking out.",
                    "Empty Cart",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String buyerName = jTextField1.getText().trim();
        if (buyerName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your name.", "Missing Input", JOptionPane.ERROR_MESSAGE);
            jTextField1.requestFocusInWindow();
            return;
        }
        if (buyerName.length() < 2) {
            JOptionPane.showMessageDialog(this, "Name must be at least 2 characters.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            jTextField1.requestFocusInWindow();
            return;
        }

        String location = jComboBox1.getSelectedItem() != null ? jComboBox1.getSelectedItem().toString() : "";
        if (location.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a campus pickup location.", "Missing Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String pickupTime = getSelectedPickupTime();
        if (pickupTime == null) {
            JOptionPane.showMessageDialog(this, "Please select a pickup time slot.", "Missing Selection", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String paymentMethod = getSelectedPaymentMethod();
        if (paymentMethod == null) {
            JOptionPane.showMessageDialog(this, "Please select a payment method.", "Missing Selection", JOptionPane.ERROR_MESSAGE);
            return;
        }

        BillingBreakdown billing = manager.calculateBilling();
        int confirm = JOptionPane.showConfirmDialog(
                this,
                String.format("Confirm purchase of RM %.2f?\nPickup: %s (%s, %s)\nPayment: %s",
                        billing.getNetTotal(), location, pickupDayText, pickupTime, paymentMethod),
                "Confirm Purchase",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            // OOP [Classes & Objects & Encapsulation]: Produces OrderReceipt & deducts encapsulated item stock
            OrderReceipt receipt = manager.confirmCheckout(
                    buyerName, location, pickupDayText, pickupTime, paymentMethod);
            this.activeReceipt = receipt;
            btnCart4.setToolTipText("View Shopping Cart (0 item unit(s))");
            updateOrderPreview();

            JOptionPane.showMessageDialog(
                    this,
                    String.format("Purchase confirmed!\nReceipt No: %s\nTotal Paid: RM %.2f\nItem stock has been updated.",
                            receipt.getId(), billing.getNetTotal()),
                    "Checkout Complete",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Checkout Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        buttonGroup2 = new javax.swing.ButtonGroup();
        jPanel6 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        btnCheckout4 = new javax.swing.JButton();
        btnCart4 = new javax.swing.JButton();
        btnOffers4 = new javax.swing.JButton();
        btnSell4 = new javax.swing.JButton();
        btnBrowse4 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jComboBox1 = new javax.swing.JComboBox<>();
        jRadioButton1 = new javax.swing.JRadioButton();
        jRadioButton2 = new javax.swing.JRadioButton();
        jRadioButton3 = new javax.swing.JRadioButton();
        jRadioButton4 = new javax.swing.JRadioButton();
        jRadioButton5 = new javax.swing.JRadioButton();
        jRadioButton6 = new javax.swing.JRadioButton();
        jRadioButton7 = new javax.swing.JRadioButton();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTextArea1 = new javax.swing.JTextArea();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel6.setBackground(new java.awt.Color(0, 102, 102));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Student MarketPlace");

        btnCheckout4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnCheckout4.setForeground(new java.awt.Color(255, 255, 255));
        btnCheckout4.setText("Checkout");
        btnCheckout4.setBorderPainted(false);
        btnCheckout4.setContentAreaFilled(false);
        btnCheckout4.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCheckout4.setFocusPainted(false);
        btnCheckout4.addActionListener(this::btnCheckout4ActionPerformed);

        btnCart4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnCart4.setForeground(new java.awt.Color(255, 255, 255));
        btnCart4.setText("Cart");
        btnCart4.setBorderPainted(false);
        btnCart4.setContentAreaFilled(false);
        btnCart4.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCart4.setFocusPainted(false);

        btnOffers4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnOffers4.setForeground(new java.awt.Color(255, 255, 255));
        btnOffers4.setText("Offers");
        btnOffers4.setBorderPainted(false);
        btnOffers4.setContentAreaFilled(false);
        btnOffers4.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnOffers4.setFocusPainted(false);

        btnSell4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnSell4.setForeground(new java.awt.Color(255, 255, 255));
        btnSell4.setText("Sell");
        btnSell4.setBorderPainted(false);
        btnSell4.setContentAreaFilled(false);
        btnSell4.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnSell4.setFocusPainted(false);

        btnBrowse4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnBrowse4.setForeground(new java.awt.Color(255, 255, 255));
        btnBrowse4.setText("Browse");
        btnBrowse4.setContentAreaFilled(false);
        btnBrowse4.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnBrowse4.setFocusPainted(false);

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnBrowse4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnSell4, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnOffers4, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnCart4, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnCheckout4, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addComponent(jLabel5)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCheckout4)
                    .addComponent(btnSell4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnBrowse4)
                    .addComponent(btnCart4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnOffers4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 102, 102));
        jLabel1.setText("Checkout & Collection");

        jLabel2.setText("Your name");

        jLabel3.setText("Pickup location");

        jLabel4.setText("Pickup day");

        jLabel6.setText("Pickup time");

        jLabel7.setText("Payment");

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        buttonGroup1.add(jRadioButton1);
        jRadioButton1.setText("10:00 A.M.");

        buttonGroup1.add(jRadioButton2);
        jRadioButton2.setText("12:00 P.M.");

        buttonGroup1.add(jRadioButton3);
        jRadioButton3.setText("3:00 P.M.");

        buttonGroup1.add(jRadioButton4);
        jRadioButton4.setText("5.30 P.M.");

        buttonGroup2.add(jRadioButton5);
        jRadioButton5.setText("Cash on collection");

        buttonGroup2.add(jRadioButton6);
        jRadioButton6.setText("Touch 'n Go eWallet");
        jRadioButton6.addActionListener(this::jRadioButton6ActionPerformed);

        buttonGroup2.add(jRadioButton7);
        jRadioButton7.setText("Online banking");

        jButton1.setBackground(new java.awt.Color(0, 102, 102));
        jButton1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("Comfirm Purchase");

        jButton2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton2.setForeground(new java.awt.Color(0, 102, 102));
        jButton2.setText("Back to Cart");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jTextField1))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jComboBox1, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel4)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel6)
                                    .addComponent(jLabel7))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(jRadioButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(jRadioButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(jRadioButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(jRadioButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(jRadioButton7)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                        .addComponent(jButton1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jRadioButton6, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jRadioButton5, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                    .addComponent(jButton2))))
                        .addGap(0, 19, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jLabel4)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(jRadioButton1)
                    .addComponent(jRadioButton2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jRadioButton3)
                    .addComponent(jRadioButton4))
                .addGap(38, 38, 38)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(jRadioButton5))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jRadioButton6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jRadioButton7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton2)
                .addContainerGap(26, Short.MAX_VALUE))
        );

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(0, 102, 102));
        jLabel8.setText("Order preview");

        jTextArea1.setColumns(20);
        jTextArea1.setRows(5);
        jScrollPane1.setViewportView(jTextArea1);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 359, Short.MAX_VALUE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel8)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel1)
                                .addGap(0, 0, Short.MAX_VALUE)))
                        .addContainerGap())))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel1)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(17, 17, 17)
                        .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCheckout4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCheckout4ActionPerformed
        // Already on Checkout screen; refresh preview
        updateOrderPreview();
    }//GEN-LAST:event_btnCheckout4ActionPerformed

    private void jRadioButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jRadioButton6ActionPerformed
        updateOrderPreview();
    }//GEN-LAST:event_jRadioButton6ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new CheckoutAndCollection().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBrowse4;
    private javax.swing.JButton btnCart4;
    private javax.swing.JButton btnCheckout4;
    private javax.swing.JButton btnOffers4;
    private javax.swing.JButton btnSell4;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.ButtonGroup buttonGroup2;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JRadioButton jRadioButton1;
    private javax.swing.JRadioButton jRadioButton2;
    private javax.swing.JRadioButton jRadioButton3;
    private javax.swing.JRadioButton jRadioButton4;
    private javax.swing.JRadioButton jRadioButton5;
    private javax.swing.JRadioButton jRadioButton6;
    private javax.swing.JRadioButton jRadioButton7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextArea jTextArea1;
    private javax.swing.JTextField jTextField1;
    // End of variables declaration//GEN-END:variables
}
