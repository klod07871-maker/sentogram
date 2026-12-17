package com.sintrogram.messenger

import android.view.View
import com.exteragram.messenger.preferences.BasePreferencesActivity
import org.telegram.messenger.UserConfig
import org.telegram.messenger.UserObject
import org.telegram.messenger.browser.Browser
import org.telegram.ui.ActionBar.AlertDialog
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

class SintroPreferencesActivity : BasePreferencesActivity() {

    override fun getTitle(): String = "SintroGram"

    private fun check(id: Int, text: String, key: String): UItem =
        UItem.asCheck(id, text).setChecked(SintroConfig.get(key))

    private fun isAuthor(): Boolean = (0 until UserConfig.MAX_ACCOUNT_COUNT).any {
        val user = UserConfig.getInstance(it).currentUser
        user != null && AUTHOR.equals(UserObject.getPublicUsername(user), ignoreCase = true)
    }

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(UItem.asHeader("Оформление"))
        items.add(check(15, "Интерфейс iOS", SintroConfig.IOS))
        items.add(UItem.asShadow("Всё как на айфоне: цвета, переключатели, кнопка «назад», пузыри сообщений. Работает в светлой и тёмной теме. После переключения перезапусти приложение."))
        items.add(check(1, "Фирменный стиль SintroGram", SintroConfig.DESIGN))
        items.add(UItem.asShadow("Фиолетовые акценты поверх любой темы. Полностью применится после перезапуска."))

        items.add(UItem.asHeader("Режим призрака"))
        items.add(check(2, "Не показывать «печатает»", SintroConfig.GHOST_TYPING))
        items.add(check(3, "Не отмечать прочитанным", SintroConfig.GHOST_READ))
        items.add(check(4, "Не показывать «в сети»", SintroConfig.GHOST_OFFLINE))
        items.add(check(5, "Смотреть истории незаметно", SintroConfig.GHOST_STORIES))
        items.add(UItem.asShadow())

        items.add(UItem.asHeader("Удалённые сообщения"))
        items.add(check(12, "Сохранять удалённые", SintroConfig.DELETED))
        items.add(UItem.asButton(13, "Журнал удалённых"))
        items.add(UItem.asButton(16, "История изменений"))
        items.add(UItem.asButton(14, "Очистить журналы"))
        items.add(UItem.asShadow("Хранится только на этом телефоне. Секретные чаты и самоуничтожающиеся сообщения не сохраняются."))

        items.add(UItem.asHeader("Инструменты"))
        items.add(check(6, "Команды в сообщениях", SintroConfig.COMMANDS))
        items.add(UItem.asButton(7, "Список команд"))
        items.add(UItem.asShadow())

        items.add(UItem.asHeader("Информация"))
        items.add(UItem.asButton(8, "Об авторе", "@$AUTHOR"))
        items.add(UItem.asButton(9, "Исходный код", "GitHub"))
        items.add(UItem.asButton(10, "О приложении"))
        if (isAuthor()) {
            items.add(UItem.asButton(11, "Админ-панель"))
        }
        items.add(UItem.asShadow())
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (item.id == 15) {
            SintroIos.set(!SintroConfig.get(SintroConfig.IOS))
            listView.adapter?.update(true)
            message("SintroGram", "Перезапусти приложение, чтобы интерфейс сменился везде.")
            return
        }
        val key = when (item.id) {
            1 -> SintroConfig.DESIGN
            2 -> SintroConfig.GHOST_TYPING
            3 -> SintroConfig.GHOST_READ
            4 -> SintroConfig.GHOST_OFFLINE
            5 -> SintroConfig.GHOST_STORIES
            6 -> SintroConfig.COMMANDS
            12 -> SintroConfig.DELETED
            else -> null
        }
        if (key != null) {
            SintroConfig.set(key, !SintroConfig.get(key))
            SintroColors.reset()
            listView.adapter?.update(true)
            return
        }
        when (item.id) {
            13 -> message("Удалённые", SintroDeleted.text())
            16 -> message("Изменённые", SintroEdits.text())
            14 -> {
                SintroDeleted.clear()
                SintroEdits.clear()
                message("SintroGram", "Журналы очищены")
            }
            7 -> message("Команды", SintroTools.HELP)
            8 -> messagesController.openByUserName(AUTHOR, this, 1)
            9 -> Browser.openUrl(parentActivity, SOURCE)
            10 -> showDialog(about().create())
            11 -> presentFragment(SintroAdminActivity())
        }
    }

    private fun message(title: String, text: String) {
        val builder = AlertDialog.Builder(parentActivity)
        builder.setTitle(title)
        builder.setMessage(text)
        builder.setPositiveButton("OK", null)
        showDialog(builder.create())
    }

    private fun about(): AlertDialog.Builder {
        val builder = AlertDialog.Builder(parentActivity)
        builder.setTitle("SintroGram")
        builder.setMessage(
            "Неофициальный клиент Telegram.\n\nАвтор клиента: @$AUTHOR\n\n" +
                "Сделан на основе exteraGram:\nhttps://github.com/exteraSquad/exteraGram\nи официального Telegram для Android.\n\n" +
                "Лицензия GPL-3.0. Код: github.com/klod07871-maker/sentogram"
        )
        builder.setPositiveButton("OK", null)
        return builder
    }

    private companion object {
        const val AUTHOR = "dexuvu"
        const val SOURCE = "https://github.com/klod07871-maker/sentogram"
    }
}
