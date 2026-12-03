/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
// OOP [Encapsulation - Package]: Organises all domain, manager, and GUI classes into one package.
package com.mycompany.studentmarketplace;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.UIManager;

/**
 * Main entry point, OOP domain hierarchy, shared in-memory store, and screen
 * navigation coordinator for the Student MarketPlace application.
 *
 * @author Lau Min Hoong, Lau Zen Hao
 */
public class StudentMarketPlace {

    public static final String SCREEN_BROWSE = "Browse";
    public static final String SCREEN_SELL = "Sell";
    public static final String SCREEN_OFFERS = "Offers";
    public static final String SCREEN_CART = "Cart";
    public static final String SCREEN_CHECKOUT = "Checkout";

    private static final Color NAV_DEFAULT_COLOR = Color.WHITE;
    private static final Color NAV_ACTIVE_COLOR = new Color(255, 240, 150);
    private static final Color NAV_HOVER_COLOR = new Color(185, 245, 235);

    /**
     * Application entry point.
     *
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(StudentMarketPlace.class.getName())
                    .log(java.util.logging.Level.SEVERE, null, ex);
        }

        MarketplaceManager.getInstance();
        java.awt.EventQueue.invokeLater(() -> {
            ItemBrowsing frame = new ItemBrowsing();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    /**
     * Navigates from the current frame to the requested screen while preserving
     * window placement on screen.
     *
     * @param currentFrame currently visible frame
     * @param targetScreen screen constant (Browse, Sell, Offers, Cart, Checkout)
     */
    public static void navigateTo(JFrame currentFrame, String targetScreen) {
        Point location = currentFrame != null ? currentFrame.getLocation() : null;
        JFrame nextFrame;
        switch (targetScreen) {
            case SCREEN_BROWSE -> nextFrame = new ItemBrowsing();
            case SCREEN_SELL -> nextFrame = new ItemListing();
            case SCREEN_OFFERS -> nextFrame = new OffersAndNegotiation();
            case SCREEN_CART -> nextFrame = new ShoppingCartAndBilling();
            case SCREEN_CHECKOUT -> nextFrame = new CheckoutAndCollection();
            default -> nextFrame = new ItemBrowsing();
        }
        if (location != null) {
            nextFrame.setLocation(location);
        } else {
            nextFrame.setLocationRelativeTo(null);
        }
        nextFrame.setVisible(true);
        if (currentFrame != null) {
            currentFrame.dispose();
        }
    }

    /**
     * Stores an item preselection and opens the Offers & Negotiation screen.
     *
     * @param currentFrame source frame
     * @param itemId selected item ID
     * @param quantity requested quantity
     */
    public static void navigateToOffersWithItem(JFrame currentFrame, String itemId, int quantity) {
        MarketplaceManager.getInstance().setPendingOfferSelection(itemId, quantity);
        navigateTo(currentFrame, SCREEN_OFFERS);
    }

    /**
     * Wires shared navigation bar styling, hover MouseListeners, and click
     * ActionListeners across all five JFrame screens.
     *
     * @param frame current JFrame
     * @param activeScreen currently active screen identifier
     * @param btnBrowse Browse nav button
     * @param btnSell Sell nav button
     * @param btnOffers Offers nav button
     * @param btnCart Cart nav button
     * @param btnCheckout Checkout nav button
     * @param attachCheckoutAction false when the form already binds Checkout in generated code
     */
    public static void wireNavigation(
            JFrame frame,
            String activeScreen,
            JButton btnBrowse,
            JButton btnSell,
            JButton btnOffers,
            JButton btnCart,
            JButton btnCheckout,
            boolean attachCheckoutAction) {

        styleNavButton(frame, btnBrowse, SCREEN_BROWSE, SCREEN_BROWSE.equals(activeScreen), true);
        styleNavButton(frame, btnSell, SCREEN_SELL, SCREEN_SELL.equals(activeScreen), true);
        styleNavButton(frame, btnOffers, SCREEN_OFFERS, SCREEN_OFFERS.equals(activeScreen), true);
        styleNavButton(frame, btnCart, SCREEN_CART, SCREEN_CART.equals(activeScreen), true);
        styleNavButton(frame, btnCheckout, SCREEN_CHECKOUT, SCREEN_CHECKOUT.equals(activeScreen), attachCheckoutAction);

        int cartQty = MarketplaceManager.getInstance().getTotalCartUnits();
        btnCart.setToolTipText("View Shopping Cart (" + cartQty + " item unit(s))");
    }

    private static void styleNavButton(
            JFrame frame,
            JButton button,
            String targetScreen,
            boolean isActive,
            boolean attachAction) {
        if (button == null) {
            return;
        }
        final Color baseColor = isActive ? NAV_ACTIVE_COLOR : NAV_DEFAULT_COLOR;
        button.setForeground(baseColor);
        button.setFont(button.getFont().deriveFont(isActive ? Font.BOLD : Font.PLAIN));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setToolTipText("Go to " + targetScreen);

        if (attachAction) {
            button.addActionListener(e -> {
                if (!isActive) {
                    navigateTo(frame, targetScreen);
                }
            });
        }

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!isActive) {
                    button.setForeground(NAV_HOVER_COLOR);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setForeground(baseColor);
            }
        });
    }

    // =========================================================================
    // OOP ARCHITECTURE: Interface, Abstract Class, Superclass, Subclasses
    // =========================================================================

    /**
     * OOP [Abstraction - Interface]: Defines pricing/discount contract implemented
     * by MarketplaceItem and customized by subclasses via dynamic binding.
     */
    public interface Discountable {
        /**
         * Calculates the bundle or volume discount for a given purchase quantity.
         *
         * @param quantity number of units
         * @return discount amount in RM
         */
        double calculateItemDiscount(int quantity);

        /**
         * Returns a human-readable description of the discount rule.
         *
         * @return discount policy label
         */
        String getDiscountPolicyLabel();
    }

    /**
     * OOP [Abstraction - Abstract Class & Encapsulation]: Base abstract class
     * holding private identity fields, a protected constructor, and abstract getEntitySummary().
     */
    public static abstract class MarketplaceEntity {
        // OOP [Encapsulation]: Private fields accessed only through public getters.
        private final String id;
        private final LocalDateTime createdAt;

        // OOP [Encapsulation - Protected Access]: Accessible to subclasses and same package.
        protected MarketplaceEntity(String id) {
            if (id == null || id.trim().isEmpty()) {
                throw new IllegalArgumentException("Entity ID cannot be blank.");
            }
            this.id = id.trim();
            this.createdAt = LocalDateTime.now();
        }

        public String getId() {
            return id;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        /**
         * OOP [Abstraction]: Abstract method implemented polymorphically by subclasses.
         *
         * @return formatted entity summary
         */
        public abstract String getEntitySummary();
    }

    /**
     * OOP [Inheritance - Superclass & Encapsulation]: Superclass extending abstract
     * MarketplaceEntity and implementing Discountable, with private fields,
     * overloaded constructors/methods, and protected helper methods.
     */
    public static class MarketplaceItem extends MarketplaceEntity implements Discountable {
        // OOP [Encapsulation]: Private item fields protected by validated setters.
        private String name;
        private String category;
        private String sellerName;
        private String condition;
        private String description;
        private double price;
        private double minimumPrice;
        private int stock;

        /**
         * OOP [Classes & Objects - Constructor + super]: Initializes all item properties
         * and delegates ID/timestamp initialization to superclass MarketplaceEntity.
         */
        public MarketplaceItem(
                String id,
                String name,
                String category,
                String sellerName,
                String condition,
                String description,
                double price,
                double minimumPrice,
                int stock) {
            super(id); // OOP [Inheritance - super]: Invoke abstract superclass constructor
            setName(name);
            setCategory(category);
            setSellerName(sellerName);
            setCondition(condition);
            setDescription(description);
            setPrice(price);
            setMinimumPrice(minimumPrice);
            setStock(stock);
        }

        /**
         * OOP [Classes & Objects - Overloaded Constructor]: Defaults condition to "Good".
         */
        public MarketplaceItem(
                String id,
                String name,
                String category,
                String sellerName,
                String description,
                double price,
                double minimumPrice,
                int stock) {
            this(id, name, category, sellerName, "Good", description, price, minimumPrice, stock);
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            if (name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException("Item name cannot be empty.");
            }
            this.name = name.trim();
        }

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            if (category == null || category.trim().isEmpty()) {
                throw new IllegalArgumentException("Category cannot be empty.");
            }
            this.category = category.trim();
        }

        public String getSellerName() {
            return sellerName;
        }

        public void setSellerName(String sellerName) {
            if (sellerName == null || sellerName.trim().isEmpty()) {
                throw new IllegalArgumentException("Seller name cannot be empty.");
            }
            this.sellerName = sellerName.trim();
        }

        public String getCondition() {
            return condition;
        }

        public void setCondition(String condition) {
            this.condition = (condition == null || condition.trim().isEmpty()) ? "Good" : condition.trim();
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            if (description == null || description.trim().isEmpty()) {
                throw new IllegalArgumentException("Description cannot be empty.");
            }
            this.description = description.trim();
        }

        public double getPrice() {
            return price;
        }

        public void setPrice(double price) {
            if (price <= 0) {
                throw new IllegalArgumentException("Price must be greater than RM 0.");
            }
            this.price = roundCurrency(price);
        }

        public double getMinimumPrice() {
            return minimumPrice;
        }

        public void setMinimumPrice(double minimumPrice) {
            if (minimumPrice <= 0 || minimumPrice > this.price) {
                throw new IllegalArgumentException("Minimum price must be > RM 0 and <= listed price.");
            }
            this.minimumPrice = roundCurrency(minimumPrice);
        }

        public int getStock() {
            return stock;
        }

        public void setStock(int stock) {
            if (stock < 0) {
                throw new IllegalArgumentException("Stock cannot be negative.");
            }
            this.stock = stock;
        }

        public void reduceStock(int quantity) {
            if (quantity <= 0) {
                throw new IllegalArgumentException("Quantity must be at least 1.");
            }
            if (quantity > this.stock) {
                throw new IllegalStateException("Insufficient stock for " + this.name);
            }
            this.stock -= quantity;
        }

        // OOP [Encapsulation - Protected Access]: Currency rounding helper for subclasses.
        protected double roundCurrency(double amount) {
            return Math.round(amount * 100.0) / 100.0;
        }

        /**
         * OOP [Classes & Objects - Overloaded Method #1]: Calculates line subtotal
         * using the item's standard listed price.
         *
         * @param quantity number of units
         * @return gross subtotal in RM
         */
        public double calculateSubtotal(int quantity) {
            return roundCurrency(this.price * Math.max(0, quantity));
        }

        /**
         * OOP [Classes & Objects - Overloaded Method #2]: Calculates line subtotal
         * using a custom (negotiated deal) unit price.
         *
         * @param quantity number of units
         * @param customUnitPrice agreed deal price per unit
         * @return gross subtotal in RM
         */
        public double calculateSubtotal(int quantity, double customUnitPrice) {
            return roundCurrency(customUnitPrice * Math.max(0, quantity));
        }

        // OOP [Polymorphism - Interface Implementation]: Default rule overridden by subclasses.
        @Override
        public double calculateItemDiscount(int quantity) {
            return 0.0;
        }

        // OOP [Polymorphism - Interface Implementation]: Default label overridden by subclasses.
        @Override
        public String getDiscountPolicyLabel() {
            return "Standard Marketplace Pricing";
        }

        /**
         * OOP [Classes & Objects - Overloaded Method #1]: Formats buyer details
         * while hiding private minimum price.
         *
         * @return formatted item details
         */
        public String formatDetails() {
            return formatDetails(false);
        }

        /**
         * OOP [Classes & Objects - Overloaded Method #2]: Formats item details,
         * optionally showing the seller's private minimum price.
         *
         * @param includePrivateMinPrice true to include seller minimum price
         * @return formatted item details
         */
        public String formatDetails(boolean includePrivateMinPrice) {
            StringBuilder sb = new StringBuilder();
            sb.append("Item ID      : ").append(getId()).append("\n");
            sb.append("Name         : ").append(name).append("\n");
            sb.append("Category     : ").append(category).append("\n");
            sb.append("Seller       : ").append(sellerName).append("\n");
            sb.append("Condition    : ").append(condition).append("\n");
            sb.append("Price        : RM ").append(String.format("%.2f", price)).append("\n");
            if (includePrivateMinPrice) {
                sb.append("Min Price    : RM ").append(String.format("%.2f", minimumPrice)).append("\n");
            }
            sb.append("Stock Avail. : ").append(stock > 0 ? stock + " unit(s)" : "OUT OF STOCK").append("\n");
            sb.append("Bundle Rule  : ").append(getDiscountPolicyLabel()).append("\n");
            sb.append("Description  :\n").append(description).append("\n");
            return sb.toString();
        }

        // OOP [Inheritance - Method Overriding]: Implements abstract MarketplaceEntity.getEntitySummary().
        @Override
        public String getEntitySummary() {
            return String.format("[%s] %s (%s) - RM %.2f | Stock: %d",
                    getId(), name, category, price, stock);
        }
    }

    /**
     * OOP [Inheritance - Subclass 1]: Academic materials (Books, Stationary) extending
     * MarketplaceItem with a 10% bundle discount for 2+ units.
     */
    public static class AcademicItem extends MarketplaceItem {
        public AcademicItem(
                String id,
                String name,
                String category,
                String sellerName,
                String condition,
                String description,
                double price,
                double minimumPrice,
                int stock) {
            // OOP [Inheritance - super]: Chain to superclass MarketplaceItem constructor
            super(id, name, category, sellerName, condition, description, price, minimumPrice, stock);
        }

        // OOP [Inheritance - Method Overriding + super + Dynamic Binding]: 10% off 2+ units
        @Override
        public double calculateItemDiscount(int quantity) {
            if (quantity >= 2) {
                return roundCurrency(calculateSubtotal(quantity) * 0.10);
            }
            return super.calculateItemDiscount(quantity);
        }

        // OOP [Inheritance - Method Overriding]: Subclass-specific policy label
        @Override
        public String getDiscountPolicyLabel() {
            return "Academic Bundle: 10% off (2+ units)";
        }

        // OOP [Inheritance - Method Overriding + super]: Extends superclass formatDetails()
        @Override
        public String formatDetails(boolean includePrivateMinPrice) {
            return super.formatDetails(includePrivateMinPrice)
                    + "Item Class   : Academic Supply (10% off when buying 2+)\n";
        }
    }

    /**
     * OOP [Inheritance - Subclass 2]: Electronics & gadgets extending MarketplaceItem
     * with an 8% tech bundle discount for 2+ units.
     */
    public static class ElectronicsItem extends MarketplaceItem {
        public ElectronicsItem(
                String id,
                String name,
                String category,
                String sellerName,
                String condition,
                String description,
                double price,
                double minimumPrice,
                int stock) {
            // OOP [Inheritance - super]: Chain to superclass MarketplaceItem constructor
            super(id, name, category, sellerName, condition, description, price, minimumPrice, stock);
        }

        // OOP [Inheritance - Method Overriding + super + Dynamic Binding]: 8% off 2+ units
        @Override
        public double calculateItemDiscount(int quantity) {
            if (quantity >= 2) {
                return roundCurrency(calculateSubtotal(quantity) * 0.08);
            }
            return super.calculateItemDiscount(quantity);
        }

        // OOP [Inheritance - Method Overriding]: Subclass-specific policy label
        @Override
        public String getDiscountPolicyLabel() {
            return "Tech Bundle: 8% off (2+ units)";
        }

        // OOP [Inheritance - Method Overriding + super]: Extends superclass formatDetails()
        @Override
        public String formatDetails(boolean includePrivateMinPrice) {
            return super.formatDetails(includePrivateMinPrice)
                    + "Item Class   : Electronics (includes campus meetup testing)\n";
        }
    }

    /**
     * OOP [Inheritance - Subclass 3]: Campus lifestyle & sports gear extending
     * MarketplaceItem with tiered multi-unit bundle discounts (5% for 2, 12% for 3+).
     */
    public static class LifestyleItem extends MarketplaceItem {
        public LifestyleItem(
                String id,
                String name,
                String category,
                String sellerName,
                String condition,
                String description,
                double price,
                double minimumPrice,
                int stock) {
            // OOP [Inheritance - super]: Chain to superclass MarketplaceItem constructor
            super(id, name, category, sellerName, condition, description, price, minimumPrice, stock);
        }

        // OOP [Inheritance - Method Overriding + super + Dynamic Binding]: Tiered gear discount
        @Override
        public double calculateItemDiscount(int quantity) {
            if (quantity >= 3) {
                return roundCurrency(calculateSubtotal(quantity) * 0.12);
            }
            if (quantity == 2) {
                return roundCurrency(calculateSubtotal(quantity) * 0.05);
            }
            return super.calculateItemDiscount(quantity);
        }

        // OOP [Inheritance - Method Overriding]: Subclass-specific policy label
        @Override
        public String getDiscountPolicyLabel() {
            return "Gear Bundle: 5% off (2 units), 12% off (3+ units)";
        }

        // OOP [Inheritance - Method Overriding + super]: Extends superclass formatDetails()
        @Override
        public String formatDetails(boolean includePrivateMinPrice) {
            return super.formatDetails(includePrivateMinPrice)
                    + "Item Class   : Campus Lifestyle & Sports Gear\n";
        }
    }

    /**
     * OOP [Classes & Objects / Inheritance / Encapsulation]: Represents a single
     * shopping cart line with overloaded constructors and polymorphic discount lookup.
     */
    public static class CartItem extends MarketplaceEntity {
        // OOP [Encapsulation]: Private cart line fields
        private final MarketplaceItem item;
        private int quantity;
        private final double unitPrice;
        private final boolean negotiated;

        /**
         * OOP [Classes & Objects - Overloaded Constructor #1]: Standard-price cart line.
         */
        public CartItem(String id, MarketplaceItem item, int quantity) {
            this(id, item, quantity, item.getPrice(), false);
        }

        /**
         * OOP [Classes & Objects - Overloaded Constructor #2]: Negotiated-offer deal line.
         */
        public CartItem(String id, MarketplaceItem item, int quantity, double negotiatedUnitPrice) {
            this(id, item, quantity, negotiatedUnitPrice, true);
        }

        private CartItem(String id, MarketplaceItem item, int quantity, double unitPrice, boolean negotiated) {
            super(id); // OOP [Inheritance - super]
            if (item == null) {
                throw new IllegalArgumentException("Cart item cannot be null.");
            }
            this.item = item;
            this.unitPrice = Math.round(unitPrice * 100.0) / 100.0;
            this.negotiated = negotiated;
            setQuantity(quantity);
        }

        public MarketplaceItem getItem() {
            return item;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            if (quantity <= 0) {
                throw new IllegalArgumentException("Quantity must be at least 1.");
            }
            this.quantity = quantity;
        }

        public double getUnitPrice() {
            return unitPrice;
        }

        public boolean isNegotiated() {
            return negotiated;
        }

        public String getDisplayName() {
            return negotiated ? item.getName() + " [Offer Deal]" : item.getName();
        }

        public double getLineGross() {
            // OOP [Classes & Objects - Overloaded Method]: Dispatches to custom or standard subtotal
            return negotiated
                    ? item.calculateSubtotal(quantity, unitPrice)
                    : item.calculateSubtotal(quantity);
        }

        public double getItemBundleDiscount() {
            // OOP [Polymorphism - Dynamic Binding]: Resolves subclass calculateItemDiscount() at runtime
            return negotiated ? 0.0 : item.calculateItemDiscount(quantity);
        }

        public double getOfferSavings() {
            if (!negotiated) {
                return 0.0;
            }
            double diff = (item.getPrice() - unitPrice) * quantity;
            return Math.max(0.0, Math.round(diff * 100.0) / 100.0);
        }

        public double getLineNetBeforeCartBundle() {
            return Math.round((getLineGross() - getItemBundleDiscount()) * 100.0) / 100.0;
        }

        @Override
        public String getEntitySummary() {
            return String.format("%s x %d @ RM %.2f = RM %.2f",
                    getDisplayName(), quantity, unitPrice, getLineNetBeforeCartBundle());
        }
    }

    /**
     * OOP [Classes & Objects / Inheritance / Encapsulation]: Represents a buyer's
     * negotiation offer on a MarketplaceItem, extending MarketplaceEntity.
     */
    public static class Offer extends MarketplaceEntity {
        public static final String STATUS_ACCEPTED = "Accepted";
        public static final String STATUS_COUNTERED = "Countered";
        public static final String STATUS_REJECTED = "Rejected";
        public static final String STATUS_ADDED_TO_CART = "Added to Cart";

        private final MarketplaceItem item;
        private final int quantity;
        private final double offerPrice;
        private String status;
        private final double dealPrice;
        private final String sellerNote;

        public Offer(
                String id,
                MarketplaceItem item,
                int quantity,
                double offerPrice,
                String status,
                double dealPrice,
                String sellerNote) {
            super(id);
            this.item = item;
            this.quantity = quantity;
            this.offerPrice = Math.round(offerPrice * 100.0) / 100.0;
            this.status = status;
            this.dealPrice = Math.round(dealPrice * 100.0) / 100.0;
            this.sellerNote = sellerNote;
        }

        public MarketplaceItem getItem() {
            return item;
        }

        public int getQuantity() {
            return quantity;
        }

        public double getOfferPrice() {
            return offerPrice;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public double getDealPrice() {
            return dealPrice;
        }

        public String getSellerNote() {
            return sellerNote;
        }

        public boolean isActionableDeal() {
            return STATUS_ACCEPTED.equals(status) || STATUS_COUNTERED.equals(status);
        }

        @Override
        public String getEntitySummary() {
            return String.format("%s | %s x%d | Offer RM %.2f -> %s",
                    getId(), item.getName(), quantity, offerPrice, status);
        }
    }

    /**
     * OOP [Classes & Objects & Encapsulation]: Value object encapsulating calculated
     * shopping cart totals and bundle discounts with private fields and public getters.
     */
    public static class BillingBreakdown {
        private final int lineCount;
        private final int totalUnits;
        private final int distinctItemCount;
        private final double grossTotal;
        private final double itemBundleDiscount;
        private final double cartBundleDiscount;
        private final double offerSavings;
        private final double netTotal;

        public BillingBreakdown(
                int lineCount,
                int totalUnits,
                int distinctItemCount,
                double grossTotal,
                double itemBundleDiscount,
                double cartBundleDiscount,
                double offerSavings,
                double netTotal) {
            this.lineCount = lineCount;
            this.totalUnits = totalUnits;
            this.distinctItemCount = distinctItemCount;
            this.grossTotal = grossTotal;
            this.itemBundleDiscount = itemBundleDiscount;
            this.cartBundleDiscount = cartBundleDiscount;
            this.offerSavings = offerSavings;
            this.netTotal = netTotal;
        }

        public int getLineCount() {
            return lineCount;
        }

        public int getTotalUnits() {
            return totalUnits;
        }

        public int getDistinctItemCount() {
            return distinctItemCount;
        }

        public double getGrossTotal() {
            return grossTotal;
        }

        public double getItemBundleDiscount() {
            return itemBundleDiscount;
        }

        public double getCartBundleDiscount() {
            return cartBundleDiscount;
        }

        public double getOfferSavings() {
            return offerSavings;
        }

        public double getNetTotal() {
            return netTotal;
        }

        public boolean isCartBundleApplied() {
            return cartBundleDiscount > 0.0;
        }
    }

    /**
     * OOP [Classes & Objects / Inheritance / Encapsulation]: Represents a confirmed
     * checkout order receipt extending MarketplaceEntity and overriding getEntitySummary().
     */
    public static class OrderReceipt extends MarketplaceEntity {
        private final String buyerName;
        private final String pickupLocation;
        private final String pickupDay;
        private final String pickupTime;
        private final String paymentMethod;
        private final List<String> purchasedLines;
        private final BillingBreakdown billing;

        public OrderReceipt(
                String id,
                String buyerName,
                String pickupLocation,
                String pickupDay,
                String pickupTime,
                String paymentMethod,
                List<String> purchasedLines,
                BillingBreakdown billing) {
            super(id);
            this.buyerName = buyerName;
            this.pickupLocation = pickupLocation;
            this.pickupDay = pickupDay;
            this.pickupTime = pickupTime;
            this.paymentMethod = paymentMethod;
            this.purchasedLines = new ArrayList<>(purchasedLines);
            this.billing = billing;
        }

        public String formatReceiptText() {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            StringBuilder sb = new StringBuilder();
            sb.append("=========================================\n");
            sb.append("      STUDENT MARKETPLACE RECEIPT        \n");
            sb.append("=========================================\n");
            sb.append("Receipt No   : ").append(getId()).append("\n");
            sb.append("Date/Time    : ").append(getCreatedAt().format(fmt)).append("\n");
            sb.append("Buyer        : ").append(buyerName).append("\n");
            sb.append("Location     : ").append(pickupLocation).append("\n");
            sb.append("Pickup Day   : ").append(pickupDay).append("\n");
            sb.append("Pickup Time  : ").append(pickupTime).append("\n");
            sb.append("Payment      : ").append(paymentMethod).append("\n");
            sb.append("-----------------------------------------\n");
            sb.append("ITEMS PURCHASED:\n");
            for (String line : purchasedLines) {
                sb.append("  ").append(line).append("\n");
            }
            sb.append("-----------------------------------------\n");
            sb.append(String.format("Cart Subtotal     : RM %8.2f\n", billing.getGrossTotal()));
            sb.append(String.format("Item Bundle Disc. : -RM%8.2f\n", billing.getItemBundleDiscount()));
            sb.append(String.format("Campus Bundle (5%%): -RM%8.2f\n", billing.getCartBundleDiscount()));
            if (billing.getOfferSavings() > 0) {
                sb.append(String.format("Offer Savings     : RM %8.2f\n", billing.getOfferSavings()));
            }
            sb.append("-----------------------------------------\n");
            sb.append(String.format("TOTAL PAID        : RM %8.2f\n", billing.getNetTotal()));
            sb.append("=========================================\n");
            sb.append("Status: CONFIRMED (Stock Updated)\n");
            sb.append("Please show this Receipt No at pickup.");
            return sb.toString();
        }

        @Override
        public String getEntitySummary() {
            return String.format("%s - %s - RM %.2f", getId(), buyerName, billing.getNetTotal());
        }
    }

    /**
     * OOP [Classes & Objects / Encapsulation / Polymorphism]: Central in-memory manager
     * encapsulating ArrayList collections and coordinating domain objects across screens.
     */
    public static class MarketplaceManager {
        private static final MarketplaceManager INSTANCE = new MarketplaceManager();

        public static final String[] CATEGORIES = {
            "Books", "Electronics", "Clothing", "Sports", "Stationary"
        };

        public static final String[] PICKUP_LOCATIONS = {
            "Main Library Lobby (Block A)",
            "Student Union Lounge (Block B)",
            "Campus Cafeteria Entrance",
            "Engineering & IT Foyer (Block C)",
            "Hostel Gate Security Post"
        };

        // OOP [Encapsulation]: Private in-memory collections shared across all GUI frames
        private final ArrayList<MarketplaceItem> catalog = new ArrayList<>();
        private final ArrayList<MarketplaceItem> sessionListings = new ArrayList<>();
        private final ArrayList<Offer> offers = new ArrayList<>();
        private final ArrayList<CartItem> cart = new ArrayList<>();
        private OrderReceipt lastReceipt;

        private int nextItemSeq = 1;
        private int nextOfferSeq = 1;
        private int nextCartSeq = 1;
        private int nextReceiptSeq = 1;

        private String pendingOfferItemId = null;
        private int pendingOfferQty = 1;

        private MarketplaceManager() {
            seedSampleItems();
        }

        public static MarketplaceManager getInstance() {
            return INSTANCE;
        }

        private void seedSampleItems() {
            addSeed("Java Programming Textbook (12th Ed)", "Books", "Aiman Hakim", "Like New",
                    "Clean pages with no highlights, ideal for BIBPG2114 coursework.", 45.00, 35.00, 4);
            addSeed("Engineering Calculus & Linear Algebra", "Books", "Wei Ting", "Good",
                    "Used for 1 semester; slight cover crease, complete inside.", 32.00, 25.00, 3);
            addSeed("Logitech Wireless Mouse M331", "Electronics", "Siti Nurhaliza", "Like New",
                    "Silent click wireless optical mouse with Nano USB receiver.", 55.00, 45.00, 5);
            addSeed("Casio fx-570EX Scientific Calculator", "Electronics", "Jason Lim", "Good",
                    "Exam-approved scientific calculator with protective slide case.", 68.00, 55.00, 3);
            addSeed("Mechanical Keyboard (RGB Blue Switch)", "Electronics", "Kevin Tan", "Like New",
                    "87-key tenkeyless mechanical keyboard with USB-C cable.", 185.00, 155.00, 2);
            addSeed("Campus Hoodie (Navy Blue, Size L)", "Clothing", "Mei Ling", "Brand New",
                    "Unworn fleece campus pullover hoodie, warm and comfortable.", 48.00, 38.00, 6);
            addSeed("Yonex Badminton Racket + Cover", "Sports", "Harish Kumar", "Good",
                    "Strung at 24 lbs with fresh grip tape and zip carry bag.", 120.00, 95.00, 2);
            addSeed("A4 Lecture Pad & Gel Pen Bundle", "Stationary", "Nurul Aina", "Brand New",
                    "3x A4 ruled lecture pads plus 5x 0.5mm black gel pens.", 18.00, 14.00, 10);
            addSeed("24-inch IPS Study Monitor (HDMI)", "Electronics", "Daniel Wong", "Good",
                    "Full HD 1080p 75Hz study monitor with HDMI cable & adapter.", 260.00, 220.00, 1);
            addSeed("Running Shoes (UK 9 / EU 43)", "Sports", "Farid Aziz", "Like New",
                    "Worn twice indoors for campus gym sessions, clean soles.", 135.00, 110.00, 2);
        }

        private void addSeed(
                String name,
                String category,
                String seller,
                String condition,
                String description,
                double price,
                double minPrice,
                int stock) {
            String id = String.format("ITM-%03d", nextItemSeq++);
            catalog.add(createItemByCategory(id, name, category, seller, condition, description, price, minPrice, stock));
        }

        /**
         * OOP [Polymorphism - Dynamic Binding]: Factory method instantiating AcademicItem,
         * ElectronicsItem, or LifestyleItem and returning them via superclass MarketplaceItem.
         */
        public MarketplaceItem createItemByCategory(
                String id,
                String name,
                String category,
                String seller,
                String condition,
                String description,
                double price,
                double minPrice,
                int stock) {
            if ("Books".equalsIgnoreCase(category) || "Stationary".equalsIgnoreCase(category)) {
                return new AcademicItem(id, name, category, seller, condition, description, price, minPrice, stock);
            }
            if ("Electronics".equalsIgnoreCase(category)) {
                return new ElectronicsItem(id, name, category, seller, condition, description, price, minPrice, stock);
            }
            return new LifestyleItem(id, name, category, seller, condition, description, price, minPrice, stock);
        }

        public List<MarketplaceItem> getCatalog() {
            return new ArrayList<>(catalog);
        }

        public List<MarketplaceItem> getSessionListings() {
            return new ArrayList<>(sessionListings);
        }

        public List<Offer> getOffers() {
            return new ArrayList<>(offers);
        }

        public List<CartItem> getCart() {
            return new ArrayList<>(cart);
        }

        public OrderReceipt getLastReceipt() {
            return lastReceipt;
        }

        public MarketplaceItem findItemById(String id) {
            for (MarketplaceItem item : catalog) {
                if (item.getId().equals(id)) {
                    return item;
                }
            }
            return null;
        }

        public void setPendingOfferSelection(String itemId, int quantity) {
            this.pendingOfferItemId = itemId;
            this.pendingOfferQty = Math.max(1, quantity);
        }

        public String consumePendingOfferItemId() {
            String id = this.pendingOfferItemId;
            this.pendingOfferItemId = null;
            return id;
        }

        public int consumePendingOfferQty() {
            int qty = this.pendingOfferQty;
            this.pendingOfferQty = 1;
            return qty;
        }

        /**
         * Filters marketplace items by keyword, category, and price tier.
         *
         * @param keyword search text
         * @param category selected category or "All categories"
         * @param priceMode 0=Any, 1=<50, 2=50..150, 3=>150
         * @return matching items
         */
        public ArrayList<MarketplaceItem> searchAndFilterItems(String keyword, String category, int priceMode) {
            ArrayList<MarketplaceItem> results = new ArrayList<>();
            String q = keyword == null ? "" : keyword.trim().toLowerCase();
            String cat = category == null ? "" : category.trim();

            for (MarketplaceItem item : catalog) {
                if (!cat.isEmpty() && !"All categories".equalsIgnoreCase(cat)
                        && !item.getCategory().equalsIgnoreCase(cat)) {
                    continue;
                }
                double p = item.getPrice();
                if (priceMode == 1 && p >= 50.0) {
                    continue;
                } else if (priceMode == 2 && (p < 50.0 || p > 150.0)) {
                    continue;
                } else if (priceMode == 3 && p <= 150.0) {
                    continue;
                }
                if (!q.isEmpty()) {
                    String haystack = (item.getId() + " " + item.getName() + " " + item.getCategory()
                            + " " + item.getSellerName() + " " + item.getCondition()
                            + " " + item.getDescription()).toLowerCase();
                    if (!haystack.contains(q)) {
                        continue;
                    }
                }
                results.add(item);
            }
            return results;
        }

        /**
         * Lists a new student item into the marketplace catalog and session list.
         */
        public MarketplaceItem listNewItem(
                String sellerName,
                String itemName,
                String category,
                double price,
                double minPrice,
                int stock,
                String description) {
            String id = String.format("ITM-%03d", nextItemSeq++);
            String inferredCondition = inferCondition(description);
            MarketplaceItem created = createItemByCategory(
                    id, itemName, category, sellerName, inferredCondition, description, price, minPrice, stock);
            catalog.add(created);
            sessionListings.add(created);
            return created;
        }

        private String inferCondition(String description) {
            String lower = description == null ? "" : description.toLowerCase();
            if (lower.contains("brand new")) {
                return "Brand New";
            }
            if (lower.contains("like new")) {
                return "Like New";
            }
            if (lower.contains("fair")) {
                return "Fair";
            }
            if (lower.contains("new")) {
                return "New";
            }
            return "Good";
        }

        public int getCartQuantityForItem(String itemId) {
            int total = 0;
            for (CartItem line : cart) {
                if (line.getItem().getId().equals(itemId)) {
                    total += line.getQuantity();
                }
            }
            return total;
        }

        public int getTotalCartUnits() {
            int total = 0;
            for (CartItem line : cart) {
                total += line.getQuantity();
            }
            return total;
        }

        /**
         * OOP [Classes & Objects - Overloaded Method #1]: Adds a regular-priced item
         * to the cart while enforcing stock limits.
         */
        public void addToCart(MarketplaceItem item, int quantity) {
            addToCartInternal(item, quantity, item.getPrice(), false);
        }

        /**
         * OOP [Classes & Objects - Overloaded Method #2]: Adds an item at a negotiated
         * offer deal price to the cart.
         */
        public void addToCart(MarketplaceItem item, int quantity, double negotiatedUnitPrice) {
            addToCartInternal(item, quantity, negotiatedUnitPrice, true);
        }

        private void addToCartInternal(MarketplaceItem item, int quantity, double unitPrice, boolean negotiated) {
            if (item == null) {
                throw new IllegalArgumentException("Please select an item first.");
            }
            if (quantity <= 0) {
                throw new IllegalArgumentException("Quantity must be at least 1.");
            }
            if (item.getStock() <= 0) {
                throw new IllegalStateException("Sorry, \"" + item.getName() + "\" is currently out of stock.");
            }
            int currentInCart = getCartQuantityForItem(item.getId());
            if (currentInCart + quantity > item.getStock()) {
                int remaining = Math.max(0, item.getStock() - currentInCart);
                throw new IllegalStateException(
                        "Cannot add " + quantity + " unit(s) of \"" + item.getName() + "\".\n"
                        + "Available stock: " + item.getStock()
                        + " | Already in cart: " + currentInCart
                        + " | You can add up to: " + remaining + ".");
            }

            double roundedPrice = roundTwo(unitPrice);
            for (CartItem existing : cart) {
                if (existing.getItem().getId().equals(item.getId())
                        && existing.isNegotiated() == negotiated
                        && Math.abs(existing.getUnitPrice() - roundedPrice) < 0.005) {
                    existing.setQuantity(existing.getQuantity() + quantity);
                    return;
                }
            }

            String cartId = String.format("CRT-%03d", nextCartSeq++);
            if (negotiated) {
                cart.add(new CartItem(cartId, item, quantity, roundedPrice));
            } else {
                cart.add(new CartItem(cartId, item, quantity));
            }
        }

        public void updateCartLineQuantity(int rowIndex, int newQuantity) {
            if (rowIndex < 0 || rowIndex >= cart.size()) {
                throw new IllegalArgumentException("Please select a cart line first.");
            }
            if (newQuantity <= 0) {
                throw new IllegalArgumentException("Quantity must be at least 1.");
            }
            CartItem target = cart.get(rowIndex);
            int otherLinesQty = getCartQuantityForItem(target.getItem().getId()) - target.getQuantity();
            int available = target.getItem().getStock();
            if (otherLinesQty + newQuantity > available) {
                throw new IllegalStateException(
                        "Cannot set quantity to " + newQuantity + ".\n"
                        + "Available stock for \"" + target.getItem().getName() + "\" is " + available
                        + (otherLinesQty > 0 ? " (" + otherLinesQty + " unit(s) in another cart line)." : "."));
            }
            target.setQuantity(newQuantity);
        }

        public void removeCartLine(int rowIndex) {
            if (rowIndex >= 0 && rowIndex < cart.size()) {
                cart.remove(rowIndex);
            }
        }

        public void clearCart() {
            cart.clear();
        }

        /**
         * Evaluates a buyer's offer against the seller's private minimum price.
         */
        public Offer submitOffer(MarketplaceItem item, double offerPrice, int quantity) {
            if (item == null) {
                throw new IllegalArgumentException("Please select an item.");
            }
            if (item.getStock() <= 0) {
                throw new IllegalStateException("This item is currently out of stock.");
            }
            if (quantity <= 0 || quantity > item.getStock()) {
                throw new IllegalArgumentException(
                        "Quantity must be between 1 and available stock (" + item.getStock() + ").");
            }
            if (offerPrice <= 0 || offerPrice > item.getPrice()) {
                throw new IllegalArgumentException(
                        String.format("Offer must be > RM 0.00 and <= listed price (RM %.2f).", item.getPrice()));
            }

            double min = item.getMinimumPrice();
            double roundedOffer = roundTwo(offerPrice);
            String status;
            double dealPrice;
            String note;

            if (roundedOffer >= min) {
                status = Offer.STATUS_ACCEPTED;
                dealPrice = roundedOffer;
                note = String.format("Accepted at your offer of RM %.2f/unit.", dealPrice);
            } else if (roundedOffer >= roundTwo(min * 0.80)) {
                status = Offer.STATUS_COUNTERED;
                double suggested = min + (item.getPrice() - min) * 0.30;
                dealPrice = roundTwo(Math.min(item.getPrice(), Math.max(min, suggested)));
                note = String.format("Below seller threshold. Seller countered at RM %.2f/unit.", dealPrice);
            } else {
                status = Offer.STATUS_REJECTED;
                dealPrice = 0.0;
                note = String.format("Offer of RM %.2f is too low compared to seller's minimum.", roundedOffer);
            }

            String offerId = String.format("OFR-%03d", nextOfferSeq++);
            Offer offer = new Offer(offerId, item, quantity, roundedOffer, status, dealPrice, note);
            offers.add(offer);
            return offer;
        }

        public Offer acceptOfferToCart(int offerIndex) {
            if (offerIndex < 0 || offerIndex >= offers.size()) {
                throw new IllegalArgumentException("Please select an offer from the table.");
            }
            Offer offer = offers.get(offerIndex);
            if (Offer.STATUS_ADDED_TO_CART.equals(offer.getStatus())) {
                throw new IllegalStateException("This offer has already been added to your cart.");
            }
            if (!offer.isActionableDeal()) {
                throw new IllegalStateException("Rejected offers cannot be added to cart. Submit a higher offer.");
            }
            addToCart(offer.getItem(), offer.getQuantity(), offer.getDealPrice());
            offer.setStatus(Offer.STATUS_ADDED_TO_CART);
            return offer;
        }

        public void withdrawOffer(int offerIndex) {
            if (offerIndex >= 0 && offerIndex < offers.size()) {
                offers.remove(offerIndex);
            }
        }

        /**
         * Computes itemized and bundle discounts across the entire shopping cart.
         */
        public BillingBreakdown calculateBilling() {
            int totalUnits = 0;
            double grossTotal = 0.0;
            double itemBundleDiscount = 0.0;
            double offerSavings = 0.0;
            Set<String> distinctItemIds = new HashSet<>();

            for (CartItem line : cart) {
                totalUnits += line.getQuantity();
                distinctItemIds.add(line.getItem().getId());
                grossTotal += line.getLineGross();
                // OOP [Polymorphism - Dynamic Binding]: Invokes overridden subclass discount rule
                itemBundleDiscount += line.getItemBundleDiscount();
                offerSavings += line.getOfferSavings();
            }

            grossTotal = roundTwo(grossTotal);
            itemBundleDiscount = roundTwo(itemBundleDiscount);
            offerSavings = roundTwo(offerSavings);

            double afterItemDiscounts = Math.max(0.0, roundTwo(grossTotal - itemBundleDiscount));
            // Campus Bundle Discount: 5% off when buying 2+ distinct items or 3+ total units
            double cartBundleDiscount = (distinctItemIds.size() >= 2 || totalUnits >= 3)
                    ? roundTwo(afterItemDiscounts * 0.05)
                    : 0.0;
            double netTotal = Math.max(0.0, roundTwo(afterItemDiscounts - cartBundleDiscount));

            return new BillingBreakdown(
                    cart.size(),
                    totalUnits,
                    distinctItemIds.size(),
                    grossTotal,
                    itemBundleDiscount,
                    cartBundleDiscount,
                    offerSavings,
                    netTotal);
        }

        /**
         * Validates stock, deducts purchased quantities, creates a receipt, and clears the cart.
         */
        public OrderReceipt confirmCheckout(
                String buyerName,
                String pickupLocation,
                String pickupDay,
                String pickupTime,
                String paymentMethod) {
            if (cart.isEmpty()) {
                throw new IllegalStateException("Your shopping cart is empty.");
            }

            Map<String, Integer> qtyByItem = new HashMap<>();
            for (CartItem line : cart) {
                String id = line.getItem().getId();
                qtyByItem.put(id, qtyByItem.getOrDefault(id, 0) + line.getQuantity());
            }
            for (Map.Entry<String, Integer> entry : qtyByItem.entrySet()) {
                MarketplaceItem item = findItemById(entry.getKey());
                if (item == null || entry.getValue() > item.getStock()) {
                    String name = item != null ? item.getName() : entry.getKey();
                    int avail = item != null ? item.getStock() : 0;
                    throw new IllegalStateException(
                            "Insufficient stock for \"" + name + "\". Requested: "
                            + entry.getValue() + ", Available: " + avail + ".");
                }
            }

            BillingBreakdown billing = calculateBilling();
            List<String> lineSummaries = new ArrayList<>();
            for (CartItem line : cart) {
                line.getItem().reduceStock(line.getQuantity());
                lineSummaries.add(line.getEntitySummary());
            }

            String receiptId = String.format("RCP-%s-%04d", LocalDate.now().getYear(), nextReceiptSeq++);
            OrderReceipt receipt = new OrderReceipt(
                    receiptId, buyerName.trim(), pickupLocation, pickupDay, pickupTime, paymentMethod,
                    lineSummaries, billing);
            this.lastReceipt = receipt;
            cart.clear();
            return receipt;
        }

        private double roundTwo(double val) {
            return Math.round(val * 100.0) / 100.0;
        }
    }
}
