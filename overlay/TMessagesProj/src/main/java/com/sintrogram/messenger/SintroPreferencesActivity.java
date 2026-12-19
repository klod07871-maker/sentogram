package com.sintrogram.messenger;

import android.view.View;

import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

import java.util.ArrayList;

import app.nimarkogram.messenger.preferences.BasePreferencesActivity;

/** kaonGram settings: ghost mode, deleted messages, edit history, text commands. */
public class SintroPreferencesActivity extends BasePreferencesActivity {
    private static final int ID_TYPING = 9101, ID_READ = 9102, ID_OFFLINE = 9103, ID_STORIES = 9104;
    private static final int ID_KEEP = 9111, ID_DELETED = 9112, ID_EDITS = 9113, ID_CLEAR = 9114;
    private static final int ID_COMMANDS = 9121, ID_HELP = 9122, ID_ADMIN = 9131, ID_DESIGN = 9105, ID_TPL_ADD = 9141, ID_TPL_LIST = 9142, ID_AUTO = 9151, ID_AUTO_TEXT = 9152, ID_STRETCH = 9106, ID_STATUS = 9107, ID_CENTER = 9108, ID_LOCKS = 9161;

    @Override
    public String getTitle() {
        return "kaonGram";
    }

    private static UItem check(int id, String text, String key) {
        return UItem.asCheck(id, text).setChecked(SintroConfig.get(key));
    }

    @Override
    public void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader("Оформление"));
        items.add(check(ID_DESIGN, "Тёмный фиолет kaonGram", SintroConfig.DESIGN));
        items.add(UItem.asButton(ID_STRETCH, "Растянуть экран", SintroStretch.NAMES[SintroStretch.current()]));
        items.add(UItem.asCheck(ID_STATUS, "Статус под ником в шапке чата")
                .setChecked(!app.nimarkogram.messenger.AppConfig.hideActionBarStatus));
        items.add(UItem.asCheck(ID_CENTER, "Шапка чата по центру")
                .setChecked(app.nimarkogram.messenger.AppConfig.centerChatTitle));
        items.add(UItem.asShadow("Фиолетовая палитра и яркие пузыри. После переключения перезапусти приложение."));

        items.add(UItem.asHeader("Режим призрака"));
        items.add(check(ID_TYPING, "Не показывать «печатает…»", SintroConfig.GHOST_TYPING));
        items.add(check(ID_READ, "Не помечать сообщения прочитанными", SintroConfig.GHOST_READ));
        items.add(check(ID_OFFLINE, "Всегда «был(а) недавно» (оффлайн)", SintroConfig.GHOST_OFFLINE));
        items.add(check(ID_STORIES, "Не отмечать просмотр историй", SintroConfig.GHOST_STORIES));
        items.add(UItem.asShadow("Собеседники не увидят прочтение и набор текста. Пока режим включён, сообщения остаются непрочитанными для них."));

        items.add(UItem.asHeader("Удалённые и изменённые"));
        items.add(check(ID_KEEP, "Сохранять удалённые и правки", SintroConfig.DELETED));
        items.add(UItem.asButton(ID_DELETED, "Журнал удалённых сообщений"));
        items.add(UItem.asButton(ID_EDITS, "История правок"));
        items.add(UItem.asButton(ID_CLEAR, "Очистить журналы"));
        items.add(UItem.asShadow("Хранится только на этом телефоне. Секретные чаты и самоуничтожающиеся сообщения не сохраняются."));

        items.add(UItem.asHeader("Замок на чаты"));
        items.add(UItem.asButton(ID_LOCKS, "Защищённые чаты (пароль, отпечаток)"));
        items.add(UItem.asShadow("Откроется «Конфиденциальность»: там пункт «Защищённые чаты». Выбери чаты и способ защиты: пароль или отпечаток."));

        items.add(UItem.asHeader("Автоответчик"));
        items.add(check(ID_AUTO, "Отвечать автоматически", SintroConfig.AUTO));
        items.add(UItem.asButton(ID_AUTO_TEXT, "Текст ответа"));
        items.add(UItem.asShadow("Одно сообщение на личный чат раз в 6 часов. Ботам и на старые сообщения не отвечает. Работает, пока приложение запущено."));

        items.add(UItem.asHeader("Текстовые команды"));
        items.add(check(ID_COMMANDS, "Команды вида .ru, .mock, .roll", SintroConfig.COMMANDS));
        items.add(UItem.asButton(ID_HELP, "Список команд"));
        items.add(UItem.asButton(ID_TPL_ADD, "Добавить шаблон"));
        items.add(UItem.asButton(ID_TPL_LIST, "Мои шаблоны"));
        items.add(UItem.asShadow(null));
        if (isAuthor()) {
            items.add(UItem.asButton(ID_ADMIN, "Админ-панель"));
            items.add(UItem.asShadow(null));
        }
    }

    private boolean isAuthor() {
        try {
            org.telegram.tgnet.TLRPC.User user = getUserConfig().getCurrentUser();
            return user != null && "dexuvu".equalsIgnoreCase(user.username);
        } catch (Throwable t) {
            return false;
        }
    }

    private void rebuildHeaders() {
        if (getParentLayout() != null) {
            getParentLayout().rebuildAllFragmentViews(false, false);
        }
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(true);
        }
    }

    private void toggle(String key) {
        SintroConfig.set(key, !SintroConfig.get(key));
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(true);
        }
    }

    private void show(String title, String text) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(title);
        builder.setMessage(text);
        builder.setPositiveButton("OK", null);
        showDialog(builder.create());
    }

    @Override
    public void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ID_TYPING: toggle(SintroConfig.GHOST_TYPING); break;
            case ID_READ: toggle(SintroConfig.GHOST_READ); break;
            case ID_OFFLINE: toggle(SintroConfig.GHOST_OFFLINE); break;
            case ID_STORIES: toggle(SintroConfig.GHOST_STORIES); break;
            case ID_KEEP: toggle(SintroConfig.DELETED); break;
            case ID_COMMANDS: toggle(SintroConfig.COMMANDS); break;
            case ID_DELETED: show("Удалённые сообщения", SintroDeleted.text()); break;
            case ID_EDITS: show("История правок", SintroEdits.text()); break;
            case ID_DESIGN:
                toggle(SintroConfig.DESIGN);
                SintroColors.reset();
                break;
            case ID_STRETCH: {
                AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
                builder.setTitle("Растянуть экран");
                builder.setItems(SintroStretch.NAMES, (d, which) -> {
                    SintroStretch.set(which);
                    SintroStretch.apply(getParentActivity());
                    if (listView != null && listView.adapter != null) {
                        listView.adapter.update(true);
                    }
                });
                builder.setNegativeButton("Отмена", null);
                showDialog(builder.create());
                break;
            }
            case ID_STATUS:
                app.nimarkogram.messenger.AppConfig.toggleHideActionBarStatus();
                rebuildHeaders();
                break;
            case ID_CENTER:
                app.nimarkogram.messenger.AppConfig.toggleCenterChatTitle();
                rebuildHeaders();
                break;
            case ID_LOCKS: presentFragment(new app.nimarkogram.messenger.preferences.PrivacyPreferencesActivity()); break;
            case ID_AUTO: toggle(SintroConfig.AUTO); break;
            case ID_AUTO_TEXT: autoText(); break;
            case ID_TPL_ADD: addTemplate(); break;
            case ID_TPL_LIST: listTemplates(); break;
            case ID_ADMIN: presentFragment(new SintroAdminActivity()); break;
            case ID_HELP: show("Команды", SintroTools.HELP); break;
            case ID_CLEAR: {
                AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
                builder.setTitle("Очистить журналы?");
                builder.setMessage("Удалённые сообщения и история правок будут стёрты с телефона.");
                builder.setPositiveButton("Очистить", (d, w) -> {
                    SintroDeleted.clear();
                    SintroEdits.clear();
                });
                builder.setNegativeButton("Отмена", null);
                showDialog(builder.create());
                break;
            }
            default: break;
        }
    }

    private void addTemplate() {
        if (getParentActivity() == null) return;
        android.widget.EditText name = new android.widget.EditText(getParentActivity());
        name.setHint("Имя, например hi");
        android.widget.EditText text = new android.widget.EditText(getParentActivity());
        text.setHint("Текст шаблона");
        for (android.widget.EditText f : new android.widget.EditText[]{name, text}) {
            f.setTextColor(getThemedColor(org.telegram.ui.ActionBar.Theme.key_dialogTextBlack));
            f.setHintTextColor(getThemedColor(org.telegram.ui.ActionBar.Theme.key_dialogTextHint));
        }
        android.widget.LinearLayout box = new android.widget.LinearLayout(getParentActivity());
        box.setOrientation(android.widget.LinearLayout.VERTICAL);
        int pad = org.telegram.messenger.AndroidUtilities.dp(22);
        box.setPadding(pad, 0, pad, 0);
        box.addView(name);
        box.addView(text);
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle("Новый шаблон");
        builder.setView(box);
        builder.setPositiveButton("Сохранить", (d, w) -> {
            String n = name.getText().toString().trim().replace(" ", "");
            String t = text.getText().toString();
            if (!n.isEmpty() && !t.trim().isEmpty()) {
                SintroTemplates.put(n, t);
                show("Шаблон сохранён", "Теперь в любом чате пиши  .t " + n);
            }
        });
        builder.setNegativeButton("Отмена", null);
        showDialog(builder.create());
    }

    private void listTemplates() {
        ArrayList<String> names = SintroTemplates.names();
        if (names.isEmpty()) {
            show("Шаблоны", "Пока пусто. Нажми «Добавить шаблон».");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (String n : names) {
            sb.append(".t ").append(n).append(" → ").append(SintroTemplates.get(n)).append("\n\n");
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle("Мои шаблоны");
        builder.setMessage(sb.toString().trim());
        builder.setPositiveButton("OK", null);
        builder.setNegativeButton("Удалить все", (d, w) -> {
            for (String n : SintroTemplates.names()) SintroTemplates.remove(n);
        });
        showDialog(builder.create());
    }

    private void autoText() {
        if (getParentActivity() == null) return;
        android.widget.EditText field = new android.widget.EditText(getParentActivity());
        field.setHint("Привет! Отвечу позже.");
        field.setText(SintroConfig.getString(SintroAuto.TEXT));
        field.setTextColor(getThemedColor(org.telegram.ui.ActionBar.Theme.key_dialogTextBlack));
        field.setHintTextColor(getThemedColor(org.telegram.ui.ActionBar.Theme.key_dialogTextHint));
        android.widget.FrameLayout frame = new android.widget.FrameLayout(getParentActivity());
        int pad = org.telegram.messenger.AndroidUtilities.dp(22);
        frame.setPadding(pad, 0, pad, 0);
        frame.addView(field, new android.widget.FrameLayout.LayoutParams(-1, -2));
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle("Текст автоответа");
        builder.setView(frame);
        builder.setPositiveButton("Сохранить", (d, w) -> SintroConfig.setString(SintroAuto.TEXT, field.getText().toString().trim()));
        builder.setNegativeButton("Отмена", null);
        showDialog(builder.create());
    }
}
