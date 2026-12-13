package com.sintrogram.messenger;

import org.telegram.messenger.BuildVars;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;

public final class SintroAbout {
    private SintroAbout() {
    }

    public static void show(BaseFragment fragment) {
        AlertDialog.Builder builder = new AlertDialog.Builder(fragment.getParentActivity());
        builder.setTitle("SintroGram " + BuildVars.BUILD_VERSION_STRING);
        builder.setMessage("Неофициальный клиент Telegram на базе AyuGram и exteraGram: режим призрака, "
                + "история удалённых и изменённых сообщений, гибкая настройка.\n\n"
                + "Команды перед отправкой:\n"
                + ".ru ghbdtn → привет\n"
                + ".en руддщ → hello\n"
                + ".mock текст → тЕкСт\n"
                + ".rev текст → тскет\n"
                + ".clap раз два → раз 👏 два\n"
                + ".shrug → ¯\\_(ツ)_/¯\n"
                + ".table → (╯°□°)╯︵ ┻━┻\n\n"
                + "Лицензия GPL-2.0, исходный код: github.com/klod07871-maker/sentogram");
        builder.setPositiveButton("OK", null);
        fragment.showDialog(builder.create());
    }
}
