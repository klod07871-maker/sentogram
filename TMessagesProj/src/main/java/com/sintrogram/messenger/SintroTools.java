package com.sintrogram.messenger;

import java.util.Locale;

/** Text commands applied right before a message is sent. */
public final class SintroTools {
    private static final String EN = "`qwertyuiop[]asdfghjkl;'zxcvbnm,.~QWERTYUIOP{}ASDFGHJKL:\"ZXCVBNM<>";
    private static final String RU = "ёйцукенгшщзхъфывапролджэячсмитьбюЁЙЦУКЕНГШЩЗХЪФЫВАПРОЛДЖЭЯЧСМИТЬБЮ";

    private SintroTools() {
    }

    public static CharSequence apply(CharSequence input) {
        if (input == null || input.length() == 0 || input.charAt(0) != '.') {
            return input;
        }
        String s = input.toString();
        int space = s.indexOf(' ');
        String cmd = (space < 0 ? s : s.substring(0, space)).toLowerCase(Locale.ROOT);
        String arg = space < 0 ? "" : s.substring(space + 1);

        if (cmd.equals(".shrug")) {
            return (arg + " ¯\\_(ツ)_/¯").trim();
        }
        if (cmd.equals(".table")) {
            return (arg + " (╯°□°)╯︵ ┻━┻").trim();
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
                return reverse(arg);
            case ".clap":
                return arg.trim().replaceAll("\\s+", " 👏 ");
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

    private static String reverse(String text) {
        return new StringBuilder(text).reverse().toString();
    }
}
