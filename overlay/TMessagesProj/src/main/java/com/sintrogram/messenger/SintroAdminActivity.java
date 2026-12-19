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

import java.util.ArrayList;
import java.util.List;

import app.nimarkogram.messenger.preferences.BasePreferencesActivity;

/** Author's panel. Writing needs a GitHub token, so opening this screen alone gives no power. */
public class SintroAdminActivity extends BasePreferencesActivity {
    private final ArrayList<long[]> shown = new ArrayList<>();

    @Override
    public String getTitle() {
        return "Админ-панель";
    }

    @Override
    public void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader("Верификация"));
        items.add(UItem.asButton(1, "Выдать галочку"));
        items.add(UItem.asButton(2, "Снять галочку"));
        items.add(UItem.asShadow("Впиши @username человека, канала или группы."));

        items.add(UItem.asHeader("Коллекция"));
        items.add(UItem.asButton(7, "Подарки (визуал)"));
        items.add(UItem.asShadow("Декоративные предметы kaonGram, видны только тебе, помечены ВИЗУАЛ."));

        items.add(UItem.asHeader("Ещё"));
        items.add(UItem.asButton(3, "Объявление всем пользователям"));
        items.add(UItem.asButton(4, "Убрать объявление"));
        items.add(UItem.asButton(5, "Обновить список"));
        items.add(UItem.asButton(6, "GitHub токен", SintroConfig.getString(SintroCloud.TOKEN).isEmpty() ? "нет" : "есть"));
        items.add(UItem.asShadow("Токен: fine-grained, только репозиторий sentogram, Contents: Read and write. Хранится только в этом телефоне."));

        shown.clear();
        for (Long id : SintroCloud.list("users")) {
            shown.add(new long[]{id, 1});
        }
        for (Long id : SintroCloud.list("chats")) {
            shown.add(new long[]{id, 0});
        }
        items.add(UItem.asHeader("Проверенные: " + shown.size()));
        for (int i = 0; i < shown.size(); i++) {
            long id = shown.get(i)[0];
            String name = null;
            if (shown.get(i)[1] == 1) {
                TLRPC.User user = getMessagesController().getUser(id);
                if (user != null) name = user.first_name;
            } else {
                TLRPC.Chat chat = getMessagesController().getChat(id);
                if (chat != null) name = chat.title;
            }
            items.add(UItem.asButton(100 + i, name != null ? name : "ID " + id, "убрать"));
        }
        items.add(UItem.asShadow(null));
    }

    private void refreshList() {
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(true);
        }
    }

    @Override
    public void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case 1: input("Кому выдать?", "@username", false, text -> resolve(text, true)); break;
            case 2: input("У кого снять?", "@username", false, text -> resolve(text, false)); break;
            case 3: input("Текст объявления", "Привет всем!", false, text -> save(json -> json.put("announcement", text))); break;
            case 4: save(json -> json.put("announcement", "")); break;
            case 7: presentFragment(new SintroGiftsActivity()); break;
            case 5:
                SintroCloud.refresh(true);
                AndroidUtilities.runOnUIThread(this::refreshList, 3000);
                break;
            case 6:
                input("GitHub токен", "github_pat_...", true, text -> {
                    SintroConfig.setString(SintroCloud.TOKEN, text);
                    refreshList();
                });
                break;
            default: {
                int index = item.id - 100;
                if (index >= 0 && index < shown.size()) {
                    change(shown.get(index)[0], shown.get(index)[1] == 1, false);
                }
            }
        }
    }

    private void resolve(String query, boolean add) {
        String name = query.replaceFirst("^https://t\\.me/", "").replaceFirst("^@", "");
        getMessagesController().getUserNameResolver().resolve(name, dialogId -> {
            if (dialogId == null || dialogId == 0L || dialogId == Long.MAX_VALUE) {
                toast("Не нашёл @" + name);
            } else {
                change(dialogId > 0 ? dialogId : -dialogId, dialogId > 0, add);
            }
        });
    }

    private void change(long id, boolean isUser, boolean add) {
        save(json -> {
            String key = isUser ? "users" : "chats";
            JSONArray old = json.optJSONArray(key);
            if (old == null) old = new JSONArray();
            JSONArray result = new JSONArray();
            for (int i = 0; i < old.length(); i++) {
                if (old.optLong(i) != id) result.put(old.optLong(i));
            }
            if (add) result.put(id);
            json.put(key, result);
        });
    }

    private void save(SintroCloud.Edit edit) {
        SintroCloud.edit(edit, error -> {
            toast(error != null ? error : "Готово. У всех обновится в течение 10–15 минут");
            refreshList();
        });
    }

    private void toast(String text) {
        if (getParentActivity() != null) {
            Toast.makeText(getParentActivity(), text, Toast.LENGTH_LONG).show();
        }
    }

    private interface Done {
        void run(String text);
    }

    private void input(String title, String hint, boolean password, Done done) {
        if (getParentActivity() == null) return;
        EditText field = new EditText(getParentActivity());
        field.setHint(hint);
        field.setTextColor(getThemedColor(Theme.key_dialogTextBlack));
        field.setHintTextColor(getThemedColor(Theme.key_dialogTextHint));
        if (password) {
            field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        }
        FrameLayout frame = new FrameLayout(getParentActivity());
        frame.setPadding(AndroidUtilities.dp(22), 0, AndroidUtilities.dp(22), 0);
        frame.addView(field, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT));
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(title);
        builder.setView(frame);
        builder.setPositiveButton("OK", (d, w) -> {
            String text = field.getText().toString().trim();
            if (!text.isEmpty()) done.run(text);
        });
        builder.setNegativeButton("Отмена", null);
        showDialog(builder.create());
    }
}
