package com.deadline.app.ui.dashboard;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.deadline.app.data.local.ExpirationItem;
import com.deadline.app.data.repository.ItemRepository;
import com.deadline.app.domain.DashboardCalculator;
import com.deadline.app.domain.DashboardSummary;
import com.deadline.app.domain.ExpirationCalculator;
import com.deadline.app.ui.common.ItemUiModel;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * US-12. Se met à jour tout seul quand la base change (LiveData Room) et quand on appelle refresh()
 * (retour au premier plan, changement de date du téléphone).
 */
public class DashboardViewModel extends ViewModel {

    private final ExpirationCalculator calc;
    private final MutableLiveData<LocalDate> today = new MutableLiveData<>(LocalDate.now());
    private final MediatorLiveData<DashboardState> state = new MediatorLiveData<>();
    private List<ExpirationItem> lastItems;

    public DashboardViewModel(ItemRepository repository, ExpirationCalculator calc) {
        this.calc = calc;
        state.addSource(repository.observeAll(), items -> { lastItems = items; recompute(); });
        state.addSource(today, d -> recompute());
    }

    public LiveData<DashboardState> getState() { return state; }

    /** A appeler dans onStart du fragment : prend en compte un changement de date. */
    public void refresh() { today.setValue(LocalDate.now()); }

    private void recompute() {
        LocalDate d = today.getValue();
        if (lastItems == null || d == null) return;   // base pas encore lue
        DashboardSummary s = DashboardCalculator.compute(lastItems, d, calc);
        state.setValue(new DashboardState(s.total, s.soonCount, s.expiredCount,
                ui(s.upcoming, d), ui(s.expired, d), ui(s.startNow, d)));
    }

    private List<ItemUiModel> ui(List<ExpirationItem> l, LocalDate d) {
        List<ItemUiModel> r = new ArrayList<>();
        for (ExpirationItem i : l) r.add(ItemUiModel.from(i, calc, d));
        return r;
    }
}
