package com.sintrogram.messenger

import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.Toast
import com.exteragram.messenger.preferences.BasePreferencesActivity
import org.json.JSONArray
import org.json.JSONObject
import org.telegram.messenger.AndroidUtilities
import org.telegram.ui.ActionBar.AlertDialog
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

/** Author's panel. Writing needs a GitHub token, so opening this screen alone gives no power. */
class SintroAdminActivity : BasePreferencesActivity() {

    private var shown: List<Pair<Long, Boolean>> = emptyList()

    override fun getTitle(): String = "Админ-панель"

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(UItem.asHeader("Верификация"))
        items.add(UItem.asButton(1, "Выдать галочку"))
        items.add(UItem.asButton(2, "Снять галочку"))
        items.add(UItem.asShadow("Впиши @username человека, канала или группы."))

        items.add(UItem.asHeader("Ещё"))
        items.add(UItem.asButton(3, "Объявление всем пользователям"))
        items.add(UItem.asButton(4, "Убрать объявление"))
        items.add(UItem.asButton(5, "Обновить список"))
        items.add(UItem.asButton(6, "GitHub токен", if (SintroConfig.getString(SintroCloud.TOKEN).isEmpty()) "нет" else "есть"))
        items.add(UItem.asShadow("Токен: fine-grained, только репозиторий sentogram, Contents: Read and write. Хранится только в этом телефоне."))

        shown = SintroCloud.list("users").map { it to true } + SintroCloud.list("chats").map { it to false }
        items.add(UItem.asHeader("Проверенные: ${shown.size}"))
        shown.forEachIndexed { index, (id, isUser) ->
            val name = if (isUser) {
                messagesController.getUser(id)?.first_name
            } else {
                messagesController.getChat(id)?.title
            }
            items.add(UItem.asButton(100 + index, name ?: "ID $id", "убрать"))
        }
        items.add(UItem.asShadow())
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        when (item.id) {
            1 -> input("Кому выдать?", "@username") { resolve(it, true) }
            2 -> input("У кого снять?", "@username") { resolve(it, false) }
            3 -> input("Текст объявления", "Привет всем!") { text -> save { it.put("announcement", text) } }
            4 -> save { it.put("announcement", "") }
            5 -> {
                SintroCloud.refresh(true)
                AndroidUtilities.runOnUIThread({ listView.adapter?.update(true) }, 3000)
            }
            6 -> input("GitHub токен", "github_pat_...", password = true) {
                SintroConfig.setString(SintroCloud.TOKEN, it)
                listView.adapter?.update(true)
            }
            else -> shown.getOrNull(item.id - 100)?.let { (id, isUser) -> change(id, isUser, false) }
        }
    }

    private fun resolve(query: String, add: Boolean) {
        val name = query.removePrefix("@").removePrefix("https://t.me/")
        messagesController.userNameResolver.resolve(name) { dialogId ->
            if (dialogId == null || dialogId == 0L || dialogId == Long.MAX_VALUE) {
                toast("Не нашёл @$name")
            } else {
                change(if (dialogId > 0) dialogId else -dialogId, dialogId > 0, add)
            }
        }
    }

    private fun change(id: Long, isUser: Boolean, add: Boolean) {
        save { json ->
            val key = if (isUser) "users" else "chats"
            val old = json.optJSONArray(key) ?: JSONArray()
            val result = JSONArray()
            for (i in 0 until old.length()) {
                if (old.optLong(i) != id) result.put(old.optLong(i))
            }
            if (add) result.put(id)
            json.put(key, result)
        }
    }

    private fun save(edit: (JSONObject) -> Unit) {
        SintroCloud.edit({ edit(it) }) { error ->
            toast(error ?: "Готово. У всех обновится в течение 10–15 минут")
            listView.adapter?.update(true)
        }
    }

    private fun toast(text: String) {
        val context = parentActivity ?: return
        Toast.makeText(context, text, Toast.LENGTH_LONG).show()
    }

    private fun input(title: String, hint: String, password: Boolean = false, done: (String) -> Unit) {
        val context = parentActivity ?: return
        val field = EditText(context)
        field.hint = hint
        field.setTextColor(getThemedColor(Theme.key_dialogTextBlack))
        field.setHintTextColor(getThemedColor(Theme.key_dialogTextHint))
        if (password) field.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        val frame = FrameLayout(context)
        frame.setPadding(AndroidUtilities.dp(22f), 0, AndroidUtilities.dp(22f), 0)
        frame.addView(field, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT))
        val builder = AlertDialog.Builder(context)
        builder.setTitle(title)
        builder.setView(frame)
        builder.setPositiveButton("OK") { _, _ ->
            val text = field.text.toString().trim()
            if (text.isNotEmpty()) done(text)
        }
        builder.setNegativeButton("Отмена", null)
        showDialog(builder.create())
    }
}
