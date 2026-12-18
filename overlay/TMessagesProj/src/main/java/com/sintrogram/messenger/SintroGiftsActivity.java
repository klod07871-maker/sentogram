package com.sintrogram.messenger;

import android.view.View;

import org.json.JSONArray;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

import java.util.ArrayList;

import app.nimarkogram.messenger.preferences.BasePreferencesActivity;

/**
 * Lumigram's own decorative collection. Nothing here is a Telegram gift or an NFT: the items are
 * our own, they exist only on this phone and every line carries the VISUAL mark that cannot be switched off.
 */
public class SintroGiftsActivity extends BasePreferencesActivity {
    private static final String[][] COMMON = {
            {"c1", "🧸 Мишка"}, {"c2", "🌹 Роза"}, {"c3", "🎁 Коробка"}, {"c4", "🍰 Торт"}, {"c5", "🚀 Ракета"}, {"c6", "🍀 Клевер"}};
    private static final String[][] RARE = {
            {"r1", "💎 Кристалл"}, {"r2", "👑 Корона"}, {"r3", "🔮 Шар"}, {"r4", "🪐 Планета"}, {"r5", "🦄 Единорог"}};
    private static final String[][] NFT = {
            {"n1", "🪙 Дротик Lumi #001"}, {"n2", "✨ Искра Lumi #007"}, {"n3", "🌌 Орбита Lumi #013"}, {"n4", "🔥 Феникс Lumi #042"}};
    private static final String MARK = " · ВИЗУАЛ";

    private int category = 0;

    @Override
    public String getTitle() {
        return "Подарки (визуал)";
    }

    private static String[][] list(int category) {
        return category == 0 ? COMMON : category == 1 ? RARE : NFT;
    }

    private static ArrayList<String> owned() {
        ArrayList<String> out = new ArrayList<>();
        try {
            String raw = SintroConfig.getString("giftsOwned");
            JSONArray array = new JSONArray(raw.isEmpty() ? "[]" : raw);
            for (int i = 0; i < array.length(); i++) {
                out.add(array.optString(i));
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    private static void save(ArrayList<String> ids) {
        SintroConfig.setString("giftsOwned", new JSONArray(ids).toString());
    }

    @Override
    public void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        ArrayList<String> have = owned();
        items.add(UItem.asHeader("Тип"));
        items.add(UItem.asButton(1, (category == 0 ? "▶ " : "") + "Обычные"));
        items.add(UItem.asButton(2, (category == 1 ? "▶ " : "") + "Редкие"));
        items.add(UItem.asButton(3, (category == 2 ? "▶ " : "") + "Коллекционные (в стиле NFT)"));
        items.add(UItem.asHeader(category == 0 ? "Обычные" : category == 1 ? "Редкие" : "Коллекционные"));
        String[][] all = list(category);
        for (int i = 0; i < all.length; i++) {
            items.add(UItem.asCheck(100 + category * 20 + i, all[i][1] + MARK).setChecked(have.contains(all[i][0])));
        }
        items.add(UItem.asShadow("Отметь, что добавить в коллекцию. Это декоративная коллекция Lumigram: не подарки и не NFT Telegram, ничего не стоят, видны только тебе. Пометка «ВИЗУАЛ» стоит всегда."));
        items.add(UItem.asHeader("Моя коллекция: " + have.size()));
        for (int c = 0; c < 3; c++) {
            for (String[] g : list(c)) {
                if (have.contains(g[0])) {
                    items.add(UItem.asButton(500, g[1] + MARK));
                }
            }
        }
        items.add(UItem.asShadow(null));
    }

    @Override
    public void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id >= 1 && item.id <= 3) {
            category = item.id - 1;
        } else if (item.id >= 100 && item.id < 200) {
            int c = (item.id - 100) / 20;
            int i = (item.id - 100) % 20;
            String id = list(c)[i][0];
            ArrayList<String> have = owned();
            if (have.contains(id)) {
                have.remove(id);
            } else {
                have.add(id);
            }
            save(have);
        } else {
            return;
        }
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(true);
        }
    }
}
