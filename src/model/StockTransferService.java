package model;

public final class StockTransferService {
    private final InventoryRepository repository;

    public StockTransferService(InventoryRepository repository) {
        this.repository = repository;
    }

    public StockTransferModel create(
            int productId, int quantity, String source, String destination) {
        return repository.createTransfer(productId, quantity, source, destination);
    }

    public void complete(int transferId) {
        repository.completeTransfer(transferId);
    }

    public void cancel(int transferId) {
        repository.cancelTransfer(transferId);
    }

    public void removeCancelled(int transferId) {
        if (!repository.removeCancelledTransfer(transferId)) {
            throw new IllegalArgumentException("Only a cancelled transfer can be removed.");
        }
    }
}
