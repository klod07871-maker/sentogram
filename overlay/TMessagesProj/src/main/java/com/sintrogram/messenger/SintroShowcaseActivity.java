package com.sintrogram.messenger;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.AvatarDrawable;
import org.telegram.ui.Components.BackupImageView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * "Витрина kaona": a news feed in the look of a channel. Everyone reads, only the author posts.
 * Posts live in verified.json (branch main) under "showcase".
 */
public class SintroShowcaseActivity extends BaseFragment {
    private LinearLayout feed;
    private ScrollView scroll;
    private EditText input;

    private boolean isAuthor() {
        try {
            TLRPC.User user = getUserConfig().getCurrentUser();
            return user != null && "dexuvu".equalsIgnoreCase(user.username);
        } catch (Throwable t) {
            return false;
        }
    }

    private int dp(float v) {
        return AndroidUtilities.dp(v);
    }

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(org.telegram.messenger.R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(false);
        actionBar.setTitle("Витрина kaona");
        actionBar.setSubtitle("новости kaonGram");
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) finishFragment();
            }
        });
        actionBar.createMenu().addItem(1, org.telegram.messenger.R.drawable.msg_retry).setOnClickListener(v -> {
            SintroCloud.refresh(true);
            AndroidUtilities.runOnUIThread(this::render, 2500);
        });

        FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        root.setPadding(0, ActionBar.getCurrentActionBarHeight() + AndroidUtilities.statusBarHeight, 0, 0);

        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        root.addView(column, new FrameLayout.LayoutParams(-1, -1));

        scroll = new ScrollView(context);
        feed = new LinearLayout(context);
        feed.setOrientation(LinearLayout.VERTICAL);
        feed.setPadding(dp(8), dp(8), dp(8), dp(8));
        scroll.addView(feed, new FrameLayout.LayoutParams(-1, -2));
        column.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        if (isAuthor()) {
            LinearLayout bar = new LinearLayout(context);
            bar.setOrientation(LinearLayout.HORIZONTAL);
            bar.setGravity(Gravity.CENTER_VERTICAL);
            bar.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
            bar.setPadding(dp(10), dp(6), dp(10), dp(6));
            input = new EditText(context);
            input.setHint("Написать новость…");
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
            input.setMaxLines(5);
            input.setBackground(null);
            input.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
            input.setHintTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
            bar.addView(input, new LinearLayout.LayoutParams(0, -2, 1f));
            TextView send = new TextView(context);
            send.setText("Отправить");
            send.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
            send.setTypeface(Typeface.DEFAULT_BOLD);
            send.setPadding(dp(12), dp(10), dp(6), dp(10));
            send.setOnClickListener(v -> post());
            bar.addView(send, new LinearLayout.LayoutParams(-2, -2));
            column.addView(bar, new LinearLayout.LayoutParams(-1, -2));
        }

        fragmentView = root;
        render();
        SintroCloud.refresh(false);
        AndroidUtilities.runOnUIThread(this::render, 2000);
        return root;
    }

    private void render() {
        if (feed == null || getParentActivity() == null) return;
        Context context = feed.getContext();
        feed.removeAllViews();
        JSONArray entries = SintroCloud.showcase();
        if (entries.length() == 0) {
            TextView empty = new TextView(context);
            empty.setText("Пока новостей нет.");
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, dp(60), 0, 0);
            empty.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
            feed.addView(empty, new LinearLayout.LayoutParams(-1, -2));
            return;
        }
        // stored newest first, show oldest first like a channel
        for (int i = entries.length() - 1; i >= 0; i--) {
            JSONObject e = entries.optJSONObject(i);
            if (e != null) feed.addView(bubble(context, e, i));
        }
        scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
    }

    private View bubble(Context context, JSONObject e, int index) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(4), 0, dp(4));

        BackupImageView avatar = new BackupImageView(context);
        avatar.setRoundRadius(dp(20));
        long authorId = e.optLong("a", 0);
        String name = e.optString("n", "kaonGram");
        TLRPC.User user = authorId != 0 ? getMessagesController().getUser(authorId) : null;
        if (user == null) {
            org.telegram.tgnet.TLObject cached = getMessagesController().getUserOrChat("dexuvu");
            if (cached instanceof TLRPC.User) user = (TLRPC.User) cached;
        }
        AvatarDrawable drawable = new AvatarDrawable();
        if (user != null) {
            drawable.setInfo(user);
            avatar.setForUserOrChat(user, drawable);
            name = user.first_name != null && !user.first_name.isEmpty() ? user.first_name : name;
        } else {
            drawable.setInfo(0, name, null);
            avatar.setImageDrawable(drawable);
        }
        row.addView(avatar, new LinearLayout.LayoutParams(dp(40), dp(40)));

        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(12), dp(8), dp(12), dp(8));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Theme.getColor(Theme.key_chat_inBubble));
        bg.setCornerRadius(dp(16));
        card.setBackground(bg);

        TextView who = new TextView(context);
        who.setText(name);
        who.setTypeface(Typeface.DEFAULT_BOLD);
        who.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        who.setTextColor(Color.parseColor("#B58CFF"));
        card.addView(who);

        TextView text = new TextView(context);
        text.setText(e.optString("t", ""));
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        text.setTextColor(Theme.getColor(Theme.key_chat_messageTextIn));
        text.setTextIsSelectable(true);
        card.addView(text, new LinearLayout.LayoutParams(-2, -2));

        TextView time = new TextView(context);
        time.setText(e.optString("d", ""));
        time.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        time.setTextColor(Theme.getColor(Theme.key_chat_inTimeText));
        time.setGravity(Gravity.END);
        card.addView(time, new LinearLayout.LayoutParams(-1, -2));

        if (isAuthor()) {
            card.setOnLongClickListener(v -> {
                SintroCloud.edit(json -> {
                    JSONArray old = json.optJSONArray("showcase");
                    JSONArray result = new JSONArray();
                    if (old != null) {
                        for (int i = 0; i < old.length(); i++) if (i != index) result.put(old.get(i));
                    }
                    json.put("showcase", result);
                }, error -> {
                    toast(error != null ? error : "Удалено");
                    render();
                });
                return true;
            });
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
        lp.leftMargin = dp(8);
        lp.rightMargin = dp(40);
        row.addView(card, lp);
        return row;
    }

    private void toast(String text) {
        if (getParentActivity() != null) Toast.makeText(getParentActivity(), text, Toast.LENGTH_LONG).show();
    }

    private void post() {
        if (input == null) return;
        String text = input.getText().toString().trim();
        if (text.isEmpty()) return;
        TLRPC.User me = getUserConfig().getCurrentUser();
        long id = me != null ? me.id : 0;
        String name = me != null && me.first_name != null ? me.first_name : "kaonGram";
        String date = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(new Date());
        input.setText("");
        SintroCloud.edit(json -> {
            JSONArray old = json.optJSONArray("showcase");
            JSONArray result = new JSONArray();
            result.put(new JSONObject().put("d", date).put("t", text).put("a", id).put("n", name));
            if (old != null) {
                for (int i = 0; i < old.length(); i++) result.put(old.get(i));
            }
            json.put("showcase", result);
        }, error -> {
            toast(error != null ? error : "Опубликовано");
            render();
        });
    }
}
