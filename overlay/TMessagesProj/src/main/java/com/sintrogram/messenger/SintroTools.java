package com.sintrogram.messenger;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random;

/** Text commands applied right before a message is sent. */
public final class SintroTools {
    private static final String EN = "`qwertyuiop[]asdfghjkl;'zxcvbnm,.~QWERTYUIOP{}ASDFGHJKL:\"ZXCVBNM<>";
    private static final String RU = "ёйцукенгшщзхъфывапролджэячсмитьбюЁЙЦУКЕНГШЩЗХЪФЫВАПРОЛДЖЭЯЧСМИТЬБЮ";
    private static final Random random = new Random();

    public static final String HELP =
            ".ru ghbdtn → привет\n.en руддщ → hello\n.mock .rev .upper .lower — стили текста\n"
            + ".clap .space .wave .heart — украшения\n.spoiler — прячет буквы точками\n"
            + ".time .date — время и дата\n.coin .roll 100 .8ball вопрос — случайности\n"
            + ".len текст — сколько символов\n.t имя — вставить сохранённый шаблон\n.shrug .table .untable .lenny .fight";

    private SintroTools() {
    }

    public static CharSequence apply(CharSequence input) {
        if (input == null || input.length() == 0 || input.charAt(0) != '.' || !SintroConfig.get(SintroConfig.COMMANDS)) {
            return input;
        }
        String s = input.toString();
        int space = s.indexOf(' ');
        String cmd = (space < 0 ? s : s.substring(0, space)).toLowerCase(Locale.ROOT);
        String arg = space < 0 ? "" : s.substring(space + 1).trim();

        switch (cmd) {
            case ".shrug":
                return (arg + " ¯\\_(ツ)_/¯").trim();
            case ".table":
                return (arg + " (╯°□°)╯︵ ┻━┻").trim();
            case ".untable":
                return (arg + " ┬─┬ ノ( ゜-゜ノ)").trim();
            case ".lenny":
                return (arg + " ( ͡° ͜ʖ ͡°)").trim();
            case ".fight":
                return (arg + " (ง'̀-'́)ง").trim();
            case ".t": {
                String saved = SintroTemplates.get(arg);
                return saved != null ? saved : input;
            }
            case ".time":
                return new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
            case ".date":
                return new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(new Date());
            case ".coin":
                return random.nextBoolean() ? "🪙 Орёл" : "🪙 Решка";
            case ".roll": {
                int max = 6;
                try {
                    max = Math.max(2, Integer.parseInt(arg));
                } catch (NumberFormatException ignored) {
                }
                return "🎲 " + (random.nextInt(max) + 1) + " из " + max;
            }
            default:
                break;
        }
        if (arg.isEmpty()) {
            return input;
        }
        switch (cmd) {
            case ".ru":
                return swap(arg, EN, RU);
            case ".en":
                return swap(arg, RU, EN);
            case ".mock":
                return mock(arg);
            case ".rev":
                return new StringBuilder(arg).reverse().toString();
            case ".upper":
                return arg.toUpperCase(Locale.getDefault());
            case ".lower":
                return arg.toLowerCase(Locale.getDefault());
            case ".clap":
                return arg.replaceAll("\\s+", " 👏 ");
            case ".space":
                return arg.replaceAll("(?<=.)(?=.)", " ");
            case ".wave":
                return "〜 " + arg + " 〜";
            case ".heart":
                return "💜 " + arg + " 💜";
            case ".spoiler":
                return arg.replaceAll("[\\p{L}\\p{N}]", "•");
            case ".len":
                return "Символов: " + arg.length();
            case ".8ball": {
                String[] answers = {"Да", "Нет", "Скорее всего", "Даже не думай", "Спроси позже", "Без вариантов да"};
                return "🎱 " + arg + " — " + answers[random.nextInt(answers.length)];
            }
            default:
                return input;
        }
    }

    private static String swap(String text, String from, String to) {
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            int at = from.indexOf(c);
            out.append(at < 0 ? c : to.charAt(at));
        }
        return out.toString();
    }

    private static String mock(String text) {
        StringBuilder out = new StringBuilder(text.length());
        boolean upper = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (Character.isLetter(c)) {
                out.append(upper ? Character.toUpperCase(c) : Character.toLowerCase(c));
                upper = !upper;
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }
}
