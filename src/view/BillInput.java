package view;

/** What the user typed in a purchase or sales bill form. */
public final class BillInput {
    public final String billNo;
    public final int productId;
    public final int quantity;
    public final double unitPrice;
    public final String party;
    public final String panNo;
    public final String hsCode;

    BillInput(String billNo, int productId, int quantity, double unitPrice,
            String party, String panNo, String hsCode) {
        this.billNo = billNo;
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.party = party;
        this.panNo = panNo;
        this.hsCode = hsCode;
    }
}
