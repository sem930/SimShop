package presenter;

import model.SimSale;
import model.SimShopModel;
import view.SimShopView;

import java.util.List;

public class SimShopPresenter implements SimShopListener {
    private final SimShopView view;
    private final SimShopModel model;

    public SimShopPresenter(SimShopView view, SimShopModel model) {
        this.view = view;
        this.model = model;
    }

    public void start() {
        refresh();
    }

    @Override
    public void onAdd() {
        String[] values = view.formValues();
        String error = model.tryAdd(
                values[0], values[1], values[2], values[3], values[4], values[5], values[6]
        );
        if (error != null) {
            view.showError(error);
            return;
        }
        view.clearError();
        refresh();
    }

    @Override
    public void onFilterChanged() {
        refresh();
    }

    @Override
    public void onPeriodChanged() {
        List<SimSale> current = model.filtered(view.filterTariff(), view.filterName());
        view.showPeriodCount(model.countPeriod(current, view.statPeriod()));
    }

    @Override
    public void onStatTariffChanged() {
        List<SimSale> current = model.filtered(view.filterTariff(), view.filterName());
        view.showTariffRevenue(model.revenueByTariff(current, view.statTariff()));
    }

    private void refresh() {
        List<SimSale> all = model.filtered("Все", "");
        List<SimSale> current = model.filtered(view.filterTariff(), view.filterName());

        view.showTable(current);
        view.showStatus(current.size(), all.size(), model.revenue(current), model.average(current));
        view.showPeriodCount(model.countPeriod(current, view.statPeriod()));
        view.showTariffRevenue(model.revenueByTariff(current, view.statTariff()));
        view.showTop3(model.top3(current));
        view.showUnique(model.uniqueClients(current));
    }
}