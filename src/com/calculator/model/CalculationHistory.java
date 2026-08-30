package com.calculator.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CalculationHistory {

    public interface HistoryChangeListener {
        void onHistoryChanged();
    }

    private final List<HistoryItem> items = new ArrayList<>();
    private final List<HistoryChangeListener> listeners = new ArrayList<>();

    public void addItem(String expression, String result) {
        items.add(0, new HistoryItem(expression, result)); // newest first
        notifyListeners();
    }

    public List<HistoryItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public void clear() {
        items.clear();
        notifyListeners();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public void addListener(HistoryChangeListener listener) {
        listeners.add(listener);
    }

    public void removeListener(HistoryChangeListener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners() {
        for (HistoryChangeListener listener : listeners) {
            listener.onHistoryChanged();
        }
    }
}
