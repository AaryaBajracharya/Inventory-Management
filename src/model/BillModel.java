package model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * A purchase bill (stock in from a supplier) or a sales bill (stock out to a customer).
 * The bill number is the record's primary key within its kind.
 */
public final class BillModel implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Kind {
        PURCHASE("Purchase", "purchase bill", "Unit cost", "Supplier"),
        SALE("Sale", "sales bill", "Unit price", "Customer");

        private final String label;
        private final String billName;
        private final String priceLabel;
        private final String partyLabel;

        Kind(String label, String billName, String priceLabel, String partyLabel) {
            this.label = label;
            this.billName = billName;
            this.priceLabel = priceLabel;
            this.partyLabel = partyLabel;
        }

        /** "Purchase" or "Sale". */
        public String getLabel() { return label; }

        /** "purchase bill" or "sales bill". */
        public String getBillName() { return billName; }

        /** "Unit cost" or "Unit price". */
        public String getPriceLabel() { return priceLabel; }

        /** "Supplier" or "Customer". */
        public String getPartyLabel() { return partyLabel; }
    }

    private final Kind kind;
    private final String billNo;
    private final int productId;
    private final String modelNo;
    private final String productName;
    private final int quantity;
    private final double unitPrice;
    private final String party;
    private final String panNo;
    private final String hsCode;
    private final LocalDateTime date;

    public BillModel(
            Kind kind, String billNo, int productId, String modelNo, String productName,
            int quantity, double unitPrice, String party, String panNo, String hsCode,
            LocalDateTime date) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        this.kind = kind;
        this.billNo = Validation.requireText(billNo, "Bill No");
        this.productId = productId;
        this.modelNo = modelNo;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = Validation.requireNonNegative(unitPrice, kind.getPriceLabel());
        this.party = Validation.trimOrEmpty(party);
        this.panNo = Validation.trimOrEmpty(panNo);
        this.hsCode = Validation.trimOrEmpty(hsCode);
        this.date = date;
    }

    public Kind getKind() { return kind; }
    public String getBillNo() { return billNo; }
    public int getProductId() { return productId; }
    public String getModelNo() { return modelNo; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }

    /** Unit cost for a purchase, unit price for a sale. */
    public double getUnitPrice() { return unitPrice; }

    /** Supplier for a purchase, customer for a sale. */
    public String getParty() { return party; }

    public String getPanNo() { return panNo; }
    public String getHsCode() { return hsCode; }
    public LocalDateTime getDate() { return date; }
    public double getTotal() { return unitPrice * quantity; }

    /** How much this bill adds to stock: positive for a purchase, negative for a sale. */
    public int getStockChange() { return kind == Kind.PURCHASE ? quantity : -quantity; }
}
