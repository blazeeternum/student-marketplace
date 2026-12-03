/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.studentmarketplace;

import com.mycompany.studentmarketplace.StudentMarketPlace.BillingBreakdown;
import com.mycompany.studentmarketplace.StudentMarketPlace.CartItem;
import com.mycompany.studentmarketplace.StudentMarketPlace.MarketplaceManager;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Shopping Cart & Billing screen supporting line quantity adjustments, stock
 * limit enforcement, polymorphic item/cart bundle discounts, and billing totals.
 *
 * @author Lau Min Hoong, Lau Zen Hao
 */
public class ShoppingCartAndBilling extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(ShoppingCartAndBilling.class.getName());
    private final MarketplaceManager manager = MarketplaceManager.getInstance();

    /**
     * Creates new form ShoppingCartAndBilling
     */
    public ShoppingCartAndBilling() {
        initComponents();
        setupForm();
    }

    private void setupForm() {
        setTitle("Student MarketPlace - Shopping Cart & Billing");
        setLocationRelativeTo(null);

        StudentMarketPlace.wireNavigation(
                this,
                StudentMarketPlace.SCREEN_CART,
                btnBrowse4,
                btnSell4,
                btnOffers4,
                btnCart4,
                btnCheckout4,
                false);

        jTextArea1.setEditable(false);
        jTextArea1.setFont(new Font("Monospaced", Font.PLAIN, 11));
        jTextArea1.setLineWrap(true);
        jTextArea1.setWrapStyleWord(true);

        jTable1.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        jTable1.getTableHeader().setReorderingAllowed(false);

        jButton4.addActionListener(e -> handleRemoveSelected());
        jButton5.addActionListener(e -> handleClearCart());
        jButton6.addActionListener(e -> handleProceedToCheckout());
        jButton7.addActionListener(e -> StudentMarketPlace.navigateTo(this, StudentMarketPlace.SCREEN_BROWSE));

        jTable1.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                syncSelectedRowQtyField();
            }
        });

        // Meaningful MouseListener for selecting cart lines & syncing quantity input
        jTable1.addMouseListener(new MouseListener() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = jTable1.rowAtPoint(e.getPoint());
                List<CartItem> cart = manager.getCart();
                if (row >= 0 && row < cart.size()) {
                    jTable1.setRowSelectionInterval(row, row);
                    syncSelectedRowQtyField();
                    if (e.getClickCount() == 2) {
                        jTextField1.requestFocusInWindow();
                        jTextField1.selectAll();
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

        refreshCartView(-1);
    }

    private void syncSelectedRowQtyField() {
        int row = jTable1.getSelectedRow();
        List<CartItem> cart = manager.getCart();
        if (row >= 0 && row < cart.size()) {
            jTextField1.setText(String.valueOf(cart.get(row).getQuantity()));
        }
    }

    private void refreshCartView(int selectRow) {
        List<CartItem> cart = manager.getCart();
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        model.setRowCount(0);

        for (CartItem line : cart) {
            model.addRow(new Object[]{
                line.getDisplayName(),
                String.format("RM %.2f", line.getUnitPrice()),
                line.getQuantity(),
                String.format("RM %.2f", line.getLineGross())
            });
        }

        if (selectRow >= 0 && selectRow < cart.size()) {
            jTable1.setRowSelectionInterval(selectRow, selectRow);
        } else if (!cart.isEmpty() && jTable1.getSelectedRow() < 0) {
            jTable1.setRowSelectionInterval(0, 0);
        } else if (cart.isEmpty()) {
            jTextField1.setText("1");
        }

        btnCart4.setToolTipText("View Shopping Cart (" + manager.getTotalCartUnits() + " item unit(s))");
        updateBillingSummary();
    }

    private void updateBillingSummary() {
        List<CartItem> cart = manager.getCart();
        if (cart.isEmpty()) {
            jTextArea1.setText(
                    "===== BILLING SUMMARY =====\n\n"
                    + "Your cart is currently empty.\n\n"
                    + "Bundle Rules:\n"
                    + "- Academic (Books/Stationary):\n  10% off when qty >= 2\n"
                    + "- Electronics:\n  8% off when qty >= 2\n"
                    + "- Clothing / Sports:\n  5% off (2) / 12% off (3+)\n"
                    + "- Campus Cart Bundle:\n  Extra 5% off (2+ items or 3+ units)");
            return;
        }

        // OOP [Polymorphism - Dynamic Binding & Encapsulation]: Computes BillingBreakdown via subclass rules
        BillingBreakdown b = manager.calculateBilling();
        StringBuilder sb = new StringBuilder();
        sb.append("===== BILLING SUMMARY =====\n");
        sb.append(String.format("Cart Lines : %d (%d unit(s))\n", b.getLineCount(), b.getTotalUnits()));
        sb.append("---------------------------\n");
        for (CartItem line : cart) {
            sb.append(String.format("* %s\n", line.getDisplayName()));
            sb.append(String.format("  %d x RM %.2f = RM %.2f\n",
                    line.getQuantity(), line.getUnitPrice(), line.getLineGross()));
            // OOP [Polymorphism - Dynamic Binding]: Dispatches to Academic/Electronics/Lifestyle discount
            if (line.getItemBundleDiscount() > 0) {
                sb.append(String.format("  Bundle Disc: -RM %.2f\n", line.getItemBundleDiscount()));
            }
            if (line.getOfferSavings() > 0) {
                sb.append(String.format("  Offer Saved:  RM %.2f\n", line.getOfferSavings()));
            }
        }
        sb.append("---------------------------\n");
        sb.append(String.format("Gross Total   : RM %7.2f\n", b.getGrossTotal()));
        sb.append(String.format("Item Bundles  :-RM %7.2f\n", b.getItemBundleDiscount()));
        sb.append(String.format("Campus 5%% Off :-RM %7.2f\n", b.getCartBundleDiscount()));
        if (b.getOfferSavings() > 0) {
            sb.append(String.format("Offer Savings : RM %7.2f\n", b.getOfferSavings()));
        }
        sb.append("---------------------------\n");
        sb.append(String.format("NET TOTAL     : RM %7.2f\n", b.getNetTotal()));
        sb.append("===========================\n");
        if (!b.isCartBundleApplied()) {
            sb.append("Tip: Add 2+ distinct items\nor 3+ units for extra 5% off!");
        } else {
            sb.append("Campus Bundle 5% applied!");
        }
        jTextArea1.setText(sb.toString());
        jTextArea1.setCaretPosition(0);
    }

    private void adjustSelectedQuantity(int delta) {
        int row = jTable1.getSelectedRow();
        List<CartItem> cart = manager.getCart();
        if (row < 0 || row >= cart.size()) {
            JOptionPane.showMessageDialog(this, "Please select a cart line first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        CartItem line = cart.get(row);
        int targetQty = line.getQuantity() + delta;
        if (targetQty <= 0) {
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Quantity will become 0. Remove \"" + line.getDisplayName() + "\" from cart?",
                    "Remove Item",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                manager.removeCartLine(row);
                refreshCartView(Math.min(row, manager.getCart().size() - 1));
            }
            return;
        }
        try {
            manager.updateCartLineQuantity(row, targetQty);
            refreshCartView(row);
            syncSelectedRowQtyField();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Stock Limit", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleSetQuantity() {
        int row = jTable1.getSelectedRow();
        List<CartItem> cart = manager.getCart();
        if (row < 0 || row >= cart.size()) {
            JOptionPane.showMessageDialog(this, "Please select a cart line first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String raw = jTextField1.getText().trim();
        if (raw.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a quantity.", "Missing Input", JOptionPane.ERROR_MESSAGE);
            jTextField1.requestFocusInWindow();
            return;
        }
        int newQty;
        try {
            newQty = Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantity must be a whole number.", "Invalid Number", JOptionPane.ERROR_MESSAGE);
            jTextField1.requestFocusInWindow();
            return;
        }
        if (newQty <= 0) {
            JOptionPane.showMessageDialog(this, "Quantity must be at least 1 (use Remove to delete line).", "Range Error", JOptionPane.ERROR_MESSAGE);
            jTextField1.requestFocusInWindow();
            return;
        }
        try {
            manager.updateCartLineQuantity(row, newQty);
            refreshCartView(row);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Stock Limit Exceeded", JOptionPane.ERROR_MESSAGE);
            syncSelectedRowQtyField();
        }
    }

    private void handleRemoveSelected() {
        int row = jTable1.getSelectedRow();
        List<CartItem> cart = manager.getCart();
        if (row < 0 || row >= cart.size()) {
            JOptionPane.showMessageDialog(this, "Please select a cart line to remove.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        CartItem line = cart.get(row);
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Remove \"" + line.getDisplayName() + "\" from your cart?",
                "Confirm Remove",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            manager.removeCartLine(row);
            refreshCartView(Math.min(row, manager.getCart().size() - 1));
        }
    }

    private void handleClearCart() {
        if (manager.getCart().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your cart is already empty.", "Cart Empty", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Clear all items from your shopping cart?",
                "Confirm Clear Cart",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            manager.clearCart();
            refreshCartView(-1);
        }
    }

    private void handleProceedToCheckout() {
        if (manager.getCart().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Your cart is empty. Add items from Browse before proceeding to checkout.",
                    "Empty Cart",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        StudentMarketPlace.navigateTo(this, StudentMarketPlace.SCREEN_CHECKOUT);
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
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTextArea1 = new javax.swing.JTextArea();
        jButton6 = new javax.swing.JButton();
        jButton7 = new javax.swing.JButton();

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
        jLabel1.setText("Shopping Cart");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Item", "Unit price", "Qty", "Subtotal"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(jTable1);

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setText("Selected line");

        jButton1.setText("-");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        jButton2.setText("+");
        jButton2.addActionListener(this::jButton2ActionPerformed);

        jLabel3.setText("or quantity");

        jTextField1.setText("1");
        jTextField1.addActionListener(this::jTextField1ActionPerformed);

        jButton3.setText("Set");
        jButton3.addActionListener(this::jButton3ActionPerformed);

        jButton4.setText("Remove");

        jButton5.setText("Clear Cart");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jButton4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton5)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton3)
                    .addComponent(jButton4)
                    .addComponent(jButton5))
                .addContainerGap(27, Short.MAX_VALUE))
        );

        jTextArea1.setColumns(20);
        jTextArea1.setRows(5);
        jScrollPane2.setViewportView(jTextArea1);

        jButton6.setBackground(new java.awt.Color(0, 102, 102));
        jButton6.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton6.setForeground(new java.awt.Color(255, 255, 255));
        jButton6.setText("Proceed to Checkout");

        jButton7.setBackground(new java.awt.Color(0, 102, 102));
        jButton7.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton7.setForeground(new java.awt.Color(255, 255, 255));
        jButton7.setText("Continue Shopping");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jButton7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 362, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton6, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel1)
                            .addComponent(jScrollPane1)
                            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 360, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCheckout4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCheckout4ActionPerformed
        handleProceedToCheckout();
    }//GEN-LAST:event_btnCheckout4ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        adjustSelectedQuantity(-1);
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        adjustSelectedQuantity(1);
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
        handleSetQuantity();
    }//GEN-LAST:event_jTextField1ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        handleSetQuantity();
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
        java.awt.EventQueue.invokeLater(() -> new ShoppingCartAndBilling().setVisible(true));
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
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JButton jButton7;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextArea jTextArea1;
    private javax.swing.JTextField jTextField1;
    // End of variables declaration//GEN-END:variables
}
