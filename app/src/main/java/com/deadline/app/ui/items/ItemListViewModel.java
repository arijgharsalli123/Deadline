package com.deadline.app.ui.items;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.deadline.app.data.local.ExpirationItem;
import com.deadline.app.data.repository.ItemRepository;
import com.deadline.app.domain.ExpirationCalculator;
import com.deadline.app.domain.ItemListFilter;
import com.deadline.app.domain.ItemListQuery;
import com.deadline.app.domain.ItemStatus;
import com.deadline.app.ui.common.ItemUiModel;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * US-20 : liste filtrée et triée. Filtres et tri vivent dans ce ViewModel, donc survivent à la rotation (F-23).
 *
 * Pour brancher la recherche d'Arij (US-22) : appeler setNameContains(texte) depuis son champ, sur le même
 * ViewModel. Le filtre par nom se combine déjà avec la catégorie, le statut et le tri.
 */
public class ItemListViewModel extends ViewModel {

    /** rows : éléments à afficher ; total : nombre d'éléments de l'utilisateur avant filtre. */
    public static final class ListState {
        public final List<ItemUiModel> rows;
        public final int total;
        public final ItemListQuery query;
        ListState(List<ItemUiModel> rows, int total, ItemListQuery query) {
            this.rows = rows; this.total = total; this.query = query;
        }
        /** Aucun élément du tout (état vide). */
        public boolean isEmptyList() { return total == 0; }
        /** Des éléments existent mais aucun ne correspond (état distinct, F-23). */
        public boolean isNoMatch() { return total > 0 && rows.isEmpty(); }
    }

    private final ExpirationCalculator calc;
    private final MutableLiveData<ItemListQuery> query = new MutableLiveData<>(ItemListQuery.defaults());
    private final MutableLiveData<LocalDate> today = new MutableLiveData<>(LocalDate.now());
    private final MediatorLiveData<ListState> state = new MediatorLiveData<>();
    private List<ExpirationItem> lastItems;

    public ItemListViewModel(ItemRepository repository, ExpirationCalculator calc) {
        this.calc = calc;
        state.addSource(repository.observeAll(), items -> { lastItems = items; recompute(); });
        state.addSource(query, q -> recompute());
        state.addSource(today, d -> recompute());
    }

    public LiveData<ListState> getState() { return state; }

    public void setCategory(String category) { update(current().withCategory(category)); }
    public void setStatus(ItemStatus status) { update(current().withStatus(status)); }
    public void setAscending(boolean ascending) { update(current().withAscending(ascending)); }
    public void setNameContains(String text) { update(current().withNameContains(text)); }
    /** Retire les filtres, garde le sens du tri. */
    public void clearFilters() { update(new ItemListQuery(null, null, current().ascending, "")); }
    /** A appeler dans onStart : prend en compte un changement de date. */
    public void refresh() { today.setValue(LocalDate.now()); }

    private ItemListQuery current() { return query.getValue(); }

    private void update(ItemListQuery q) { if (!q.equals(current())) query.setValue(q); }

    private void recompute() {
        ItemListQuery q = query.getValue();
        LocalDate d = today.getValue();
        if (lastItems == null || q == null || d == null) return;
        List<ItemUiModel> rows = new ArrayList<>();
        for (ExpirationItem i : ItemListFilter.apply(lastItems, q, d, calc)) rows.add(ItemUiModel.from(i, calc, d));
        state.setValue(new ListState(rows, lastItems.size(), q));
    }
}
