package com.example.comgroupcapmoney.ui.budget;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.comgroupcapmoney.R;
import com.example.comgroupcapmoney.data.repository.BudgetRepository;
import com.example.comgroupcapmoney.data.repository.StatsRepository;
import com.example.comgroupcapmoney.model.Budget;
import com.example.comgroupcapmoney.model.CategoryStat;
import com.example.comgroupcapmoney.model.StatsSummary;
import com.example.comgroupcapmoney.utils.SingleEvent;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class BudgetViewModel extends AndroidViewModel {

    private final BudgetRepository repository;
    private final StatsRepository statsRepository;
    // Danh muc chi nhieu nhat thang dang xem (cho mau "Bat dau nhanh"); null = chua co khoan chi
    private final MutableLiveData<CategoryStat> topCategory = new MutableLiveData<>(null);

    private int month;
    private int year;

    /** Moi lan goi load() tang len; ket qua ve ma requestId cu thi bo. */
    private int requestId = 0;
    private boolean started = false;

    /** {month, year} */
    private final MutableLiveData<int[]> period = new MutableLiveData<>();
    /** null = chua co du lieu cua thang dang chon. */
    private final MutableLiveData<List<Budget>> budgets = new MutableLiveData<>(null);
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>(null);
    /** Thong bao 1 lan (Toast) sau khi xoa. */
    private final MutableLiveData<SingleEvent<String>> event = new MutableLiveData<>();

    public BudgetViewModel(@NonNull Application application) {
        super(application);
        repository = new BudgetRepository(application);
        statsRepository = new StatsRepository(application);

        Calendar now = Calendar.getInstance();
        month = now.get(Calendar.MONTH) + 1;
        year = now.get(Calendar.YEAR);
        period.setValue(new int[]{month, year});
    }

    public LiveData<int[]> getPeriod() { return period; }
    public LiveData<List<Budget>> getBudgets() { return budgets; }
    public LiveData<CategoryStat> getTopCategory() { return topCategory; }
    public LiveData<Boolean> getLoading() { return loading; }
    public LiveData<String> getError() { return error; }
    public LiveData<SingleEvent<String>> getEvent() { return event; }

    public int getMonthValue() { return month; }
    public int getYearValue() { return year; }

    /** category_id cac danh muc da co ngan sach trong thang dang xem (de form bao "da co"). */
    public ArrayList<Integer> getBudgetedCategoryIds() {
        ArrayList<Integer> ids = new ArrayList<>();
        List<Budget> list = budgets.getValue();
        if (list != null) {
            for (Budget b : list) {
                ids.add(b.getCategoryId());
            }
        }
        return ids;
    }

    /** Da tung goi load() chua (de Fragment biet co can tai lai sau khi xoay man hinh). */
    public boolean hasStarted() {
        return started;
    }

    public boolean isCurrentMonth() {
        Calendar now = Calendar.getInstance();
        return year == now.get(Calendar.YEAR) && month == now.get(Calendar.MONTH) + 1;
    }

    public void prevMonth() {
        month--;
        if (month < 1) {
            month = 12;
            year--;
        }
        onMonthChanged();
    }

    public void nextMonth() {
        if (isCurrentMonth()) return;
        month++;
        if (month > 12) {
            month = 1;
            year++;
        }
        onMonthChanged();
    }

    private void onMonthChanged() {
        period.setValue(new int[]{month, year});
        // Bo danh sach cua thang cu de khong hien nham trong luc tai
        budgets.setValue(null);
        load();
    }

    public void load() {
        started = true;
        final int id = ++requestId;

        loading.setValue(true);
        error.setValue(null);
        loadTopCategory(id);

        repository.getBudgets(month, year, new BudgetRepository.Callback<List<Budget>>() {
            @Override
            public void onSuccess(List<Budget> data) {
                if (id != requestId) return;
                budgets.setValue(data != null ? data : new ArrayList<>());
                loading.setValue(false);
            }

            @Override
            public void onError(String message, boolean isNetworkError) {
                if (id != requestId) return;
                budgets.setValue(null);
                error.setValue(message);
                loading.setValue(false);
            }
        });
    }

    private void loadTopCategory(int id) {
        statsRepository.getSummary(month, year, "expense", new StatsRepository.Callback<StatsSummary>() {
            @Override
            public void onSuccess(StatsSummary data) {
                if (id != requestId) return;
                List<CategoryStat> cats = data != null ? data.getCategories() : null;
                // Server da sap xep theo so tien giam dan
                topCategory.setValue(cats != null && !cats.isEmpty() ? cats.get(0) : null);
            }

            @Override
            public void onError(String message, boolean isNetworkError) {
                if (id != requestId) return;
                topCategory.setValue(null);
            }
        });
    }

    public void deleteBudget(int id) {
        repository.deleteBudget(id, new BudgetRepository.Callback<Object>() {
            @Override
            public void onSuccess(Object data) {
                event.setValue(new SingleEvent<>(getApplication().getString(R.string.budget_deleted)));
                load();
            }

            @Override
            public void onError(String message, boolean isNetworkError) {
                event.setValue(new SingleEvent<>(message));
            }
        });
    }
}
