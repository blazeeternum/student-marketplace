/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.studentmarketplace;

import com.mycompany.studentmarketplace.StudentMarketPlace.MarketplaceItem;
import com.mycompany.studentmarketplace.StudentMarketPlace.MarketplaceManager;
import java.awt.Cursor;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionAdapter;
import java.util.ArrayList;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Item Browsing screen for searching, filtering, inspecting, and selecting
 * items for cart or price negotiation.
 *
 * @author Lau Min Hoong, Lau Zen Hao
 */
public class ItemBrowsing extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(ItemBrowsing.class.getName());
    // OOP [Encapsulation & Classes/Objects]: Private reference to shared MarketplaceManager
    private final MarketplaceManager manager = MarketplaceManager.getInstance();
    // OOP [Polymorphism]: Stores AcademicItem, ElectronicsItem, and LifestyleItem under superclass reference
    private ArrayList<MarketplaceItem> displayedItems = new ArrayList<>();

    /**
     * Creates new form ItemBrowsing
     */
    public ItemBrowsing() {
        initComponents();
        setupForm();
    }

    private void setupForm() {
        setTitle("Student MarketPlace - Browse Items");
        setLocationRelativeTo(null);

        StudentMarketPlace.wireNavigation(
                this,
                StudentMarketPlace.SCREEN_BROWSE,
                btnBrowse,
                btnSell,
                btnOffers,
                btnCart,
                btnCheckout,
                false);

        // Clean category filter model without trailing blank entry
        jComboBox1.setModel(new DefaultComboBoxModel<>(new String[]{
            "All categories", "Books", "Electronics", "Clothing", "Sports", "Stationary"
        }));
        jRadioButton1.setSelected(true);

        jTextArea1.setEditable(false);
        jTextArea1.setLineWrap(true);
        jTextArea1.setWrapStyleWord(true);

        jTable1.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        jTable1.getTableHeader().setReorderingAllowed(false);

        // Live search listener
        jTextField1.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshTable();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshTable();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshTable();
            }
        });
        jTextField1.addActionListener(e -> refreshTable());
        jComboBox1.addActionListener(e -> refreshTable());

        // Remaining price filter radio buttons not pre-bound in NetBeans
        jRadioButton3.addActionListener(e -> refreshTable());
        jRadioButton4.addActionListener(e -> refreshTable());

        // Add to Cart button (not pre-bound in NetBeans)
        jButton2.setForeground(java.awt.Color.WHITE);
        jButton2.addActionListener(e -> handleAddToCart());

        // Table selection listener for keyboard navigation
        jTable1.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                displaySelectedItemDetails();
            }
        });

        // Meaningful MouseListener interaction for inspecting items & hover feedback
        jTable1.addMouseListener(new MouseListener() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = jTable1.rowAtPoint(e.getPoint());
                if (row >= 0 && row < displayedItems.size()) {
                    jTable1.setRowSelectionInterval(row, row);
                    displaySelectedItemDetails();
                    if (e.getClickCount() == 2) {
                        jTextField2.requestFocusInWindow();
                        jTextField2.selectAll();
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
                jTable1.setToolTipText(null);
            }
        });

        jTable1.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int row = jTable1.rowAtPoint(e.getPoint());
                if (row >= 0 && row < displayedItems.size()) {
                    MarketplaceItem hovered = displayedItems.get(row);
                    // OOP [Abstraction & Polymorphism]: Invokes overridden getEntitySummary() and getters
                    jTable1.setToolTipText(hovered.getEntitySummary()
                            + " | Condition: " + hovered.getCondition()
                            + " | Seller: " + hovered.getSellerName());
                } else {
                    jTable1.setToolTipText(null);
                }
            }
        });

        refreshTable();
    }

    private int getSelectedPriceMode() {
        if (jRadioButton2.isSelected()) {
            return 1;
        }
        if (jRadioButton3.isSelected()) {
            return 2;
        }
        if (jRadioButton4.isSelected()) {
            return 3;
        }
        return 0;
    }

    private void refreshTable() {
        String selectedId = null;
        MarketplaceItem current = getSelectedItem();
        if (current != null) {
            selectedId = current.getId();
        }

        String keyword = jTextField1.getText();
        String category = jComboBox1.getSelectedItem() != null
                ? jComboBox1.getSelectedItem().toString()
                : "All categories";
        int priceMode = getSelectedPriceMode();

        displayedItems = manager.searchAndFilterItems(keyword, category, priceMode);

        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        model.setRowCount(0);
        int restoreRow = -1;
        for (int i = 0; i < displayedItems.size(); i++) {
            MarketplaceItem item = displayedItems.get(i);
            model.addRow(new Object[]{
                item.getId(),
                item.getName(),
                item.getCategory(),
                String.format("%.2f", item.getPrice()),
                item.getStock()
            });
            if (selectedId != null && selectedId.equals(item.getId())) {
                restoreRow = i;
            }
        }

        if (restoreRow >= 0) {
            jTable1.setRowSelectionInterval(restoreRow, restoreRow);
        } else {
            jTable1.clearSelection();
            if (displayedItems.isEmpty()) {
                jTextArea1.setText("No matching items found.\nTry clearing filters or search keywords.");
            } else {
                jTextArea1.setText("No Item Selected\n\nClick any row in the table to view full item details.");
            }
        }
    }

    private MarketplaceItem getSelectedItem() {
        int row = jTable1.getSelectedRow();
        if (row >= 0 && row < displayedItems.size()) {
            return displayedItems.get(row);
        }
        return null;
    }

    private void displaySelectedItemDetails() {
        MarketplaceItem item = getSelectedItem();
        if (item == null) {
            jTextArea1.setText("No Item Selected\n\nClick any row in the table to view full item details.");
            return;
        }
        int inCart = manager.getCartQuantityForItem(item.getId());
        // OOP [Overloaded Method & Dynamic Binding]: Calls formatDetails(false) on subclass instance
        String details = item.formatDetails(false);
        if (inCart > 0) {
            details += "In Your Cart : " + inCart + " unit(s)\n";
        }
        jTextArea1.setText(details);
        jTextArea1.setCaretPosition(0);
    }

    private Integer parseValidQuantity(MarketplaceItem item) {
        String rawQty = jTextField2.getText().trim();
        if (rawQty.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a quantity.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            jTextField2.requestFocusInWindow();
            return null;
        }
        int qty;
        try {
            qty = Integer.parseInt(rawQty);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantity must be a whole number.", "Invalid Number", JOptionPane.ERROR_MESSAGE);
            jTextField2.requestFocusInWindow();
            return null;
        }
        if (qty <= 0) {
            JOptionPane.showMessageDialog(this, "Quantity must be at least 1.", "Range Error", JOptionPane.ERROR_MESSAGE);
            jTextField2.requestFocusInWindow();
            return null;
        }
        if (item.getStock() <= 0) {
            JOptionPane.showMessageDialog(this, "Sorry, \"" + item.getName() + "\" is out of stock.", "Out of Stock", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (qty > item.getStock()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Requested quantity (" + qty + ") exceeds available stock (" + item.getStock() + ").",
                    "Stock Limit Exceeded",
                    JOptionPane.ERROR_MESSAGE);
            jTextField2.requestFocusInWindow();
            return null;
        }
        return qty;
    }

    private void handleAddToCart() {
        MarketplaceItem item = getSelectedItem();
        if (item == null) {
            JOptionPane.showMessageDialog(this, "Please select an item from the table first.", "No Item Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Integer qty = parseValidQuantity(item);
        if (qty == null) {
            return;
        }
        try {
            // OOP [Overloaded Method]: Standard-price addToCart(item, qty)
            manager.addToCart(item, qty);
            btnCart.setToolTipText("View Shopping Cart (" + manager.getTotalCartUnits() + " item unit(s))");
            displaySelectedItemDetails();

            // OOP [Overloaded Method & Dynamic Binding]: Subclass bundle discount resolved at runtime
            double lineGross = item.calculateSubtotal(qty);
            double bundleDisc = item.calculateItemDiscount(qty);
            String msg = String.format(
                    "Added %d x \"%s\" to cart.\nLine Subtotal: RM %.2f%s",
                    qty,
                    item.getName(),
                    lineGross,
                    bundleDisc > 0 ? String.format("\nItem Bundle Discount: -RM %.2f", bundleDisc) : "");

            Object[] options = {"Continue Browsing", "Go to Cart"};
            int choice = JOptionPane.showOptionDialog(
                    this,
                    msg,
                    "Added to Cart",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.INFORMATION_MESSAGE,
                    null,
                    options,
                    options[0]);
            if (choice == 1) {
                StudentMarketPlace.navigateTo(this, StudentMarketPlace.SCREEN_CART);
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Add to Cart", JOptionPane.ERROR_MESSAGE);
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
        FlowLayout = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jButton1 = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        jRadioButton1 = new javax.swing.JRadioButton();
        jRadioButton2 = new javax.swing.JRadioButton();
        jRadioButton3 = new javax.swing.JRadioButton();
        jRadioButton4 = new javax.swing.JRadioButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTextArea1 = new javax.swing.JTextArea();
        jLabel5 = new javax.swing.JLabel();
        jTextField2 = new javax.swing.JTextField();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        btnCheckout = new javax.swing.JButton();
        btnCart = new javax.swing.JButton();
        btnOffers = new javax.swing.JButton();
        btnSell = new javax.swing.JButton();
        btnBrowse = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setText("Search");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel3.setText("Category");

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All categories", "Books", "Electronics", "Clothing", "Sports", "Stationary", " " }));

        jButton1.setText("Reset");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel4.setText("Price");

        buttonGroup1.add(jRadioButton1);
        jRadioButton1.setText("Any price");
        jRadioButton1.addActionListener(this::jRadioButton1ActionPerformed);

        buttonGroup1.add(jRadioButton2);
        jRadioButton2.setText("Under RM 50");
        jRadioButton2.addActionListener(this::jRadioButton2ActionPerformed);

        buttonGroup1.add(jRadioButton3);
        jRadioButton3.setText("RM50-150");

        buttonGroup1.add(jRadioButton4);
        jRadioButton4.setText("Over RM150");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "Item", "Category", "Price (RM)", "Stock"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable1.setRowHeight(32);
        jScrollPane1.setViewportView(jTable1);

        jTextArea1.setEditable(false);
        jTextArea1.setColumns(20);
        jTextArea1.setRows(5);
        jTextArea1.setText("No Item Selected\n");
        jScrollPane2.setViewportView(jTextArea1);

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel5.setText("Quantity");

        jTextField2.setText("1");
        jTextField2.addActionListener(this::jTextField2ActionPerformed);

        jButton2.setBackground(new java.awt.Color(0, 102, 102));
        jButton2.setText("Add to Cart");

        jButton3.setText("Make an Offer");
        jButton3.addActionListener(this::jButton3ActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane2))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jButton3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButton2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel5)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE)))))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 296, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout FlowLayoutLayout = new javax.swing.GroupLayout(FlowLayout);
        FlowLayout.setLayout(FlowLayoutLayout);
        FlowLayoutLayout.setHorizontalGroup(
            FlowLayoutLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(FlowLayoutLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(FlowLayoutLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2)
                    .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(FlowLayoutLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(FlowLayoutLayout.createSequentialGroup()
                        .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 296, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jComboBox1, 0, 182, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton1))
                    .addGroup(FlowLayoutLayout.createSequentialGroup()
                        .addComponent(jRadioButton1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jRadioButton2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jRadioButton3)
                        .addGap(18, 18, 18)
                        .addComponent(jRadioButton4)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(FlowLayoutLayout.createSequentialGroup()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        FlowLayoutLayout.setVerticalGroup(
            FlowLayoutLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(FlowLayoutLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(FlowLayoutLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(FlowLayoutLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(jRadioButton1)
                    .addComponent(jRadioButton2)
                    .addComponent(jRadioButton3)
                    .addComponent(jRadioButton4))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(FlowLayoutLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(0, 102, 102));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Student MarketPlace");

        btnCheckout.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnCheckout.setForeground(new java.awt.Color(255, 255, 255));
        btnCheckout.setText("Checkout");
        btnCheckout.setBorderPainted(false);
        btnCheckout.setContentAreaFilled(false);
        btnCheckout.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCheckout.setFocusPainted(false);
        btnCheckout.addActionListener(this::btnCheckoutActionPerformed);

        btnCart.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnCart.setForeground(new java.awt.Color(255, 255, 255));
        btnCart.setText("Cart");
        btnCart.setBorderPainted(false);
        btnCart.setContentAreaFilled(false);
        btnCart.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCart.setFocusPainted(false);

        btnOffers.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnOffers.setForeground(new java.awt.Color(255, 255, 255));
        btnOffers.setText("Offers");
        btnOffers.setBorderPainted(false);
        btnOffers.setContentAreaFilled(false);
        btnOffers.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnOffers.setFocusPainted(false);

        btnSell.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnSell.setForeground(new java.awt.Color(255, 255, 255));
        btnSell.setText("Sell");
        btnSell.setBorderPainted(false);
        btnSell.setContentAreaFilled(false);
        btnSell.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnSell.setFocusPainted(false);

        btnBrowse.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnBrowse.setForeground(new java.awt.Color(255, 255, 255));
        btnBrowse.setText("Browse");
        btnBrowse.setContentAreaFilled(false);
        btnBrowse.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnBrowse.setFocusPainted(false);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnBrowse)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnSell, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnOffers, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnCart, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnCheckout, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(jLabel1)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCheckout)
                    .addComponent(btnSell, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnBrowse)
                    .addComponent(btnCart, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnOffers, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(FlowLayout, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(FlowLayout, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        jTextField1.setText("");
        jComboBox1.setSelectedIndex(0);
        jRadioButton1.setSelected(true);
        jTextField2.setText("1");
        jTable1.clearSelection();
        refreshTable();
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jRadioButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jRadioButton2ActionPerformed
        refreshTable();
    }//GEN-LAST:event_jRadioButton2ActionPerformed

    private void jRadioButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jRadioButton1ActionPerformed
        refreshTable();
    }//GEN-LAST:event_jRadioButton1ActionPerformed

    private void jTextField2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField2ActionPerformed
        handleAddToCart();
    }//GEN-LAST:event_jTextField2ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        MarketplaceItem item = getSelectedItem();
        if (item == null) {
            JOptionPane.showMessageDialog(this, "Please select an item from the table before making an offer.", "No Item Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Integer qty = parseValidQuantity(item);
        if (qty == null) {
            return;
        }
        StudentMarketPlace.navigateToOffersWithItem(this, item.getId(), qty);
    }//GEN-LAST:event_jButton3ActionPerformed

    private void btnCheckoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCheckoutActionPerformed
        StudentMarketPlace.navigateTo(this, StudentMarketPlace.SCREEN_CHECKOUT);
    }//GEN-LAST:event_btnCheckoutActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new ItemBrowsing().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel FlowLayout;
    private javax.swing.JButton btnBrowse;
    private javax.swing.JButton btnCart;
    private javax.swing.JButton btnCheckout;
    private javax.swing.JButton btnOffers;
    private javax.swing.JButton btnSell;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JRadioButton jRadioButton1;
    private javax.swing.JRadioButton jRadioButton2;
    private javax.swing.JRadioButton jRadioButton3;
    private javax.swing.JRadioButton jRadioButton4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextArea jTextArea1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    // End of variables declaration//GEN-END:variables
}
