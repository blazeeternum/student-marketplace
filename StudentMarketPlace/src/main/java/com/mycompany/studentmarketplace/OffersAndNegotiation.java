/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.studentmarketplace;

import com.mycompany.studentmarketplace.StudentMarketPlace.MarketplaceItem;
import com.mycompany.studentmarketplace.StudentMarketPlace.MarketplaceManager;
import com.mycompany.studentmarketplace.StudentMarketPlace.Offer;
import java.awt.Cursor;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Offers & Negotiation screen allowing buyers to submit offers evaluated
 * against a seller's private minimum price (accept, counter, or reject).
 *
 * @author Lau Min Hoong, Lau Zen Hao
 */
public class OffersAndNegotiation extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(OffersAndNegotiation.class.getName());
    private final MarketplaceManager manager = MarketplaceManager.getInstance();
    private List<MarketplaceItem> catalogItems;

    /**
     * Creates new form OffersAndNegotiation
     */
    public OffersAndNegotiation() {
        initComponents();
        setupForm();
    }

    private void setupForm() {
        setTitle("Student MarketPlace - Offers & Negotiation");
        setLocationRelativeTo(null);

        StudentMarketPlace.wireNavigation(
                this,
                StudentMarketPlace.SCREEN_OFFERS,
                btnBrowse4,
                btnSell4,
                btnOffers4,
                btnCart4,
                btnCheckout4,
                false);

        jTable1.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        jTable1.getTableHeader().setReorderingAllowed(false);

        refreshItemDropdown();

        jTable1.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateSelectedOfferStatusLabel();
            }
        });

        // Meaningful MouseListener for selecting and inspecting offer rows
        jTable1.addMouseListener(new MouseListener() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = jTable1.rowAtPoint(e.getPoint());
                List<Offer> offers = manager.getOffers();
                if (row >= 0 && row < offers.size()) {
                    jTable1.setRowSelectionInterval(row, row);
                    updateSelectedOfferStatusLabel();
                    if (e.getClickCount() == 2) {
                        Offer clicked = offers.get(row);
                        JOptionPane.showMessageDialog(
                                OffersAndNegotiation.this,
                                String.format("Offer %s\nItem: %s\nQty: %d\nYour Offer: RM %.2f/unit\nResult: %s\n%s",
                                        clicked.getId(),
                                        clicked.getItem().getName(),
                                        clicked.getQuantity(),
                                        clicked.getOfferPrice(),
                                        clicked.getStatus(),
                                        clicked.getSellerNote()),
                                "Offer Details",
                                JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
            }

            @Override
            public void mouseReleased(MouseEvent e) {
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                jTable1.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                jTable1.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }
        });

        refreshOffersTable();
    }

    private void refreshItemDropdown() {
        catalogItems = manager.getCatalog();
        String[] labels = new String[catalogItems.size()];
        String preselectId = manager.consumePendingOfferItemId();
        int preselectQty = manager.consumePendingOfferQty();
        int targetIdx = 0;

        for (int i = 0; i < catalogItems.size(); i++) {
            MarketplaceItem item = catalogItems.get(i);
            labels[i] = String.format("%s | %s (RM %.2f, Stock: %d)",
                    item.getId(), item.getName(), item.getPrice(), item.getStock());
            if (preselectId != null && preselectId.equals(item.getId())) {
                targetIdx = i;
            }
        }
        jComboBox1.setModel(new DefaultComboBoxModel<>(labels));
        if (!catalogItems.isEmpty()) {
            jComboBox1.setSelectedIndex(targetIdx);
        }
        if (preselectId != null) {
            jTextField2.setText(String.valueOf(preselectQty));
            jTextField1.requestFocusInWindow();
        }
    }

    private void refreshOffersTable() {
        List<Offer> offers = manager.getOffers();
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        model.setRowCount(0);
        for (int i = 0; i < offers.size(); i++) {
            Offer offer = offers.get(i);
            String dealStr = offer.getDealPrice() > 0
                    ? String.format("RM %.2f", offer.getDealPrice())
                    : "-";
            model.addRow(new Object[]{
                i + 1,
                offer.getItem().getName(),
                offer.getQuantity(),
                String.format("RM %.2f", offer.getOfferPrice()),
                offer.getStatus(),
                dealStr
            });
        }
        updateSelectedOfferStatusLabel();
    }

    private void updateSelectedOfferStatusLabel() {
        int row = jTable1.getSelectedRow();
        List<Offer> offers = manager.getOffers();
        if (row < 0 || row >= offers.size()) {
            jLabel7.setText(offers.isEmpty() ? "No offers submitted yet." : "Select an offer.");
            return;
        }
        Offer selected = offers.get(row);
        jLabel7.setText(selected.getStatus() + ": " + selected.getSellerNote());
    }

    private void handleSubmitOffer() {
        int idx = jComboBox1.getSelectedIndex();
        if (catalogItems == null || idx < 0 || idx >= catalogItems.size()) {
            JOptionPane.showMessageDialog(this, "No items available to make an offer on.", "No Item", JOptionPane.WARNING_MESSAGE);
            return;
        }
        MarketplaceItem item = catalogItems.get(idx);

        String offerRaw = jTextField1.getText().trim();
        String qtyRaw = jTextField2.getText().trim();
        if (offerRaw.isEmpty() || qtyRaw.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both an Offer amount (RM) and Quantity.", "Missing Input", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (item.getStock() <= 0) {
            JOptionPane.showMessageDialog(this, "Sorry, \"" + item.getName() + "\" is currently out of stock.", "Out of Stock", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double offerAmount;
        try {
            offerAmount = Double.parseDouble(offerRaw);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Offer price must be a valid number.", "Invalid Number", JOptionPane.ERROR_MESSAGE);
            jTextField1.requestFocusInWindow();
            return;
        }
        if (!Double.isFinite(offerAmount) || offerAmount <= 0 || offerAmount > item.getPrice()) {
            JOptionPane.showMessageDialog(
                    this,
                    String.format("Offer must be > RM 0.00 and <= listed price (RM %.2f).", item.getPrice()),
                    "Range Error",
                    JOptionPane.ERROR_MESSAGE);
            jTextField1.requestFocusInWindow();
            return;
        }

        int qty;
        try {
            qty = Integer.parseInt(qtyRaw);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantity must be a whole number.", "Invalid Number", JOptionPane.ERROR_MESSAGE);
            jTextField2.requestFocusInWindow();
            return;
        }
        if (qty < 1 || qty > item.getStock()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Quantity must be between 1 and available stock (" + item.getStock() + ").",
                    "Stock Limit Exceeded",
                    JOptionPane.ERROR_MESSAGE);
            jTextField2.requestFocusInWindow();
            return;
        }

        // OOP [Classes & Objects & Encapsulation]: Creates Offer domain object evaluated vs private minimumPrice
        Offer created = manager.submitOffer(item, offerAmount, qty);
        refreshOffersTable();
        int lastRow = manager.getOffers().size() - 1;
        if (lastRow >= 0) {
            jTable1.setRowSelectionInterval(lastRow, lastRow);
            updateSelectedOfferStatusLabel();
        }
        jTextField1.setText("");

        int msgType = Offer.STATUS_REJECTED.equals(created.getStatus())
                ? JOptionPane.WARNING_MESSAGE
                : JOptionPane.INFORMATION_MESSAGE;
        JOptionPane.showMessageDialog(
                this,
                String.format("Offer Result: %s\n%s", created.getStatus().toUpperCase(), created.getSellerNote()),
                "Offer Evaluated",
                msgType);
    }

    private void handleAcceptDealToCart() {
        int row = jTable1.getSelectedRow();
        List<Offer> offers = manager.getOffers();
        if (row < 0 || row >= offers.size()) {
            JOptionPane.showMessageDialog(this, "Please select an offer from the table first.", "No Offer Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Offer selected = offers.get(row);
        if (Offer.STATUS_COUNTERED.equals(selected.getStatus())) {
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    String.format("Accept seller's counter-offer of RM %.2f/unit x %d for \"%s\"?",
                            selected.getDealPrice(), selected.getQuantity(), selected.getItem().getName()),
                    "Confirm Counter Offer",
                    JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
        }
        try {
            // OOP [Overloaded Method]: Calls overloaded addToCart(item, qty, dealPrice) via Offer
            Offer accepted = manager.acceptOfferToCart(row);
            refreshOffersTable();
            jTable1.setRowSelectionInterval(row, row);
            updateSelectedOfferStatusLabel();
            btnCart4.setToolTipText("View Shopping Cart (" + manager.getTotalCartUnits() + " item unit(s))");

            Object[] options = {"Stay Here", "Go to Cart"};
            int choice = JOptionPane.showOptionDialog(
                    this,
                    String.format("Deal added to cart!\n%s x %d @ RM %.2f/unit",
                            accepted.getItem().getName(), accepted.getQuantity(), accepted.getDealPrice()),
                    "Added Deal to Cart",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.INFORMATION_MESSAGE,
                    null,
                    options,
                    options[1]);
            if (choice == 1) {
                StudentMarketPlace.navigateTo(this, StudentMarketPlace.SCREEN_CART);
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Accept Deal", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleWithdrawOffer() {
        int row = jTable1.getSelectedRow();
        List<Offer> offers = manager.getOffers();
        if (row < 0 || row >= offers.size()) {
            JOptionPane.showMessageDialog(this, "Please select an offer to withdraw.", "No Offer Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Offer selected = offers.get(row);
        if (Offer.STATUS_ADDED_TO_CART.equals(selected.getStatus())) {
            JOptionPane.showMessageDialog(
                    this,
                    "This offer has already been added to your cart. Remove it from the Cart screen if needed.",
                    "Already in Cart",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Withdraw your offer on \"" + selected.getItem().getName() + "\"?",
                "Confirm Withdraw",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            manager.withdrawOffer(row);
            refreshOffersTable();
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
        jComboBox1 = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jTextField2 = new javax.swing.JTextField();
        jButton1 = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jLabel7 = new javax.swing.JLabel();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();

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
        jLabel1.setText("Offers & Negotiation");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setText("Item");

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel3.setText("Offer (RM)");

        jTextField1.addActionListener(this::jTextField1ActionPerformed);

        jLabel4.setText("QTY");

        jTextField2.setText("1");
        jTextField2.addActionListener(this::jTextField2ActionPerformed);

        jButton1.setBackground(new java.awt.Color(0, 102, 102));
        jButton1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("Submit Offer");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 362, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton1)
                .addContainerGap(55, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4)
                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton1))
                .addContainerGap(18, Short.MAX_VALUE))
        );

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(0, 102, 102));
        jLabel6.setText("Your offers");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "No", "Item", "Qty", "Your offer", "Result", "Deal price"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(jTable1);

        jLabel7.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel7.setText("Select an offer.");

        jButton2.setBackground(new java.awt.Color(0, 102, 102));
        jButton2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton2.setForeground(new java.awt.Color(255, 255, 255));
        jButton2.setText("Accept Deal & Add to Cart");
        jButton2.addActionListener(this::jButton2ActionPerformed);

        jButton3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton3.setText("Withdraw Offer");
        jButton3.addActionListener(this::jButton3ActionPerformed);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel6)
                            .addComponent(jLabel7))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jButton2)))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 339, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7))
                .addGap(17, 17, 17))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCheckout4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCheckout4ActionPerformed
        StudentMarketPlace.navigateTo(this, StudentMarketPlace.SCREEN_CHECKOUT);
    }//GEN-LAST:event_btnCheckout4ActionPerformed

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
        handleSubmitOffer();
    }//GEN-LAST:event_jTextField1ActionPerformed

    private void jTextField2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField2ActionPerformed
        handleSubmitOffer();
    }//GEN-LAST:event_jTextField2ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        handleSubmitOffer();
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        handleAcceptDealToCart();
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        handleWithdrawOffer();
    }//GEN-LAST:event_jButton3ActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new OffersAndNegotiation().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBrowse4;
    private javax.swing.JButton btnCart4;
    private javax.swing.JButton btnCheckout4;
    private javax.swing.JButton btnOffers4;
    private javax.swing.JButton btnSell4;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    // End of variables declaration//GEN-END:variables
}
