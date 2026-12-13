package com.example.model;

import java.util.ArrayList;
import java.util.List;

/** Итог добавления записей: сколько реально добавлено и сколько отклонено (с причинами). */
public class ImportReport {
    private static final int MAX_REASONS_SHOWN = 10;

    private final int added;
    private final List<String> rejectedReasons;

    public ImportReport(int added, List<String> rejectedReasons) {
        this.added = added;
        this.rejectedReasons = new ArrayList<>(rejectedReasons);
    }

    public int getAdded() { return added; }
    public int getRejected() { return rejectedReasons.size(); }
    public List<String> getRejectedReasons() { return rejectedReasons; }

    public String toText() {
        StringBuilder sb = new StringBuilder();
        sb.append("Добавлено: ").append(added).append("\n");
        sb.append("Отклонено: ").append(getRejected());
        int shown = Math.min(MAX_REASONS_SHOWN, rejectedReasons.size());
        for (int i = 0; i < shown; i++) {
            sb.append("\n  - ").append(rejectedReasons.get(i));
        }
        if (rejectedReasons.size() > shown) {
            sb.append("\n  ... и ещё ").append(rejectedReasons.size() - shown);
        }
        return sb.toString();
    }
}
