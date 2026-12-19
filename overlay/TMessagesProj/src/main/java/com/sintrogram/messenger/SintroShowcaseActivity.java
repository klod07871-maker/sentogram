package com.sintrogram.messenger;

import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

import app.nimarkogram.messenger.preferences.BasePreferencesActivity;

/** "Витрина kaona": what changed in the app. Everyone reads it, only the author can edit it. */
public class SintroShowcaseActivity extends BasePreferencesActivity {
    private static final int ID_ADD = 1, ID_REFRESH = 2, ID_DELETE = 1000;

    @Override
    public String getTitle() {
        return "Витрина kaona";
    }

    private boolean isAuthor() {
        try {
            TLRPC.User user = getUserConfig().getCurrentUser();
            return user != null && "dexuvu".equalsIgnoreCase(user.username);
        } catch (Throwable t) {
            return false;
        }
    }

    @Override
    public void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        JSONArray entries = SintroCloud.showcase();
        items.add(UItem.asHeader("Что нового в kaonGram"));
        if (entries.length() == 0) {
            items.add(UItem.asShadow("Пока здесь пусто. Загляни позже."));
        }
        for (int i = 0; i < entries.length(); i++) {
            JSONObject e = entries.optJSONObject(i);
            if (e == null) continue;
            items.add(UItem.asHeader(e.optString("d", "")));
            items.add(UItem.asShadow(e.optString("t", "")));
        }
        items.add(UItem.asButton(ID_REFRESH, "Обновить витрину"));
        if (isAuthor()) {
            items.add(UItem.asHeader("Автор"));
            items.add(UItem.asButton(ID_ADD, "Добавить запись"));
            for (int i = 0; i < entries.length(); i++) {
                JSONObject e = entries.optJSONObject(i);
                if (e == null) continue;
                String t = e.optString("t", "");
                items.add(UItem.asButton(ID_DELETE + i, "Удалить: " + (t.length() > 32 ? t.substring(0, 32) + "…" : t)));
            }
            items.add(UItem.asShadow("Менять витрину может только автор, для записи нужен токен GitHub из админ-панели."));
        }
        items.add(UItem.asShadow(null));
    }

    private void refreshList() {
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(true);
        }
    }

    private void toast(String text) {
        if (getParentActivity() != null) {
            Toast.makeText(getParentActivity(), text, Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_REFRESH) {
            SintroCloud.refresh(true);
            AndroidUtilities.runOnUIThread(this::refreshList, 2500);
        } else if (item.id == ID_ADD && isAuthor()) {
            input();
        } else if (item.id >= ID_DELETE && isAuthor()) {
            int index = item.id - ID_DELETE;
            save(json -> {
                JSONArray old = json.optJSONArray("showcase");
                JSONArray result = new JSONArray();
                if (old != null) {
                    for (int i = 0; i < old.length(); i++) {
                        if (i != index) result.put(old.get(i));
                    }
                }
                json.put("showcase", result);
            });
        }
    }

    private void save(SintroCloud.Edit edit) {
        SintroCloud.edit(edit, error -> {
            toast(error != null ? error : "Готово");
            refreshList();
        });
    }

    private void input() {
        if (getParentActivity() == null) return;
        EditText field = new EditText(getParentActivity());
        field.setHint("Что изменилось");
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        field.setTextColor(getThemedColor(Theme.key_dialogTextBlack));
        field.setHintTextColor(getThemedColor(Theme.key_dialogTextHint));
        FrameLayout frame = new FrameLayout(getParentActivity());
        frame.setPadding(AndroidUtilities.dp(22), 0, AndroidUtilities.dp(22), 0);
        frame.addView(field, new FrameLayout.LayoutParams(-1, -2));
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle("Новая запись");
        builder.setView(frame);
        builder.setPositiveButton("Добавить", (d, w) -> {
            String text = field.getText().toString().trim();
            if (text.isEmpty()) return;
            String date = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(new Date());
            save(json -> {
                JSONArray old = json.optJSONArray("showcase");
                JSONArray result = new JSONArray();
                result.put(new JSONObject().put("d", date).put("t", text));
                if (old != null) {
                    for (int i = 0; i < old.length(); i++) result.put(old.get(i));
                }
                json.put("showcase", result);
            });
        });
        builder.setNegativeButton("Отмена", null);
        showDialog(builder.create());
    }
}
