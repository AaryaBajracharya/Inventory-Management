package controller;

import model.BrandModel;
import model.InventoryRepository;
import view.HomeView;

/** Handles adding and deleting brands on the Brands page. */
final class BrandController extends PageController {
    BrandController(HomeView view, InventoryRepository repository, DashboardController dashboard) {
        super(view, repository, dashboard);
        view.getBrandsView().setAddHandler(this::addBrand);
        view.getBrandsView().setDeleteHandler(this::deleteBrand);
    }

    @Override
    protected void refreshPage() {
        displayProducts();
    }

    private void addBrand(String input) {
        attempt(() -> {
            repository.addBrand(input);
            String name = input.trim();
            refresh();
            view.brandAdded(name);
        });
    }

    private void deleteBrand(int id) {
        BrandModel brand = repository.getBrand(id).orElse(null);
        if (brand == null || !view.confirm("Confirm brand deletion",
                "Delete brand \"" + brand.getName() + "\"?")) {
            return;
        }
        attempt(() -> {
            repository.deleteBrand(id);
            refresh();
        });
    }
}
