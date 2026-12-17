#!/usr/bin/env python3
"""Turns a checkout of NimarkoGram into Lumigram. Usage: patch.py <upstream dir>"""
import glob, os, re, shutil, sys

here = os.path.dirname(os.path.abspath(__file__))
os.chdir(sys.argv[1])
P = 'TMessagesProj/'
SA = 'TMessagesProj_AppStandalone/'


def sub(path, old, new, count=1):
    s = open(path, encoding='utf-8').read()
    if old not in s:
        sys.exit(f'patch failed: {path}: {old!r} not found')
    open(path, 'w', encoding='utf-8').write(s.replace(old, new, count))


def after(path, pattern, addition):
    s = open(path, encoding='utf-8').read()
    m = re.search(pattern, s)
    if not m:
        sys.exit(f'patch failed: {path}: /{pattern}/ not found')
    open(path, 'w', encoding='utf-8').write(s[:m.end()] + addition + s[m.end():])


shutil.copytree(os.path.join(here, 'overlay'), '.', dirs_exist_ok=True)

# identity
sub(SA + 'build.gradle', "defaultConfig.applicationId = 'app.nimarkogram.messenger'", "defaultConfig.applicationId = 'com.sintrogram.messenger'")
for f in glob.glob(P + 'src/main/res/values*/*.xml') + glob.glob(SA + 'src/main/res/values*/*.xml'):
    s = open(f, encoding='utf-8').read()
    # element text only: attribute values such as string names must stay
    t = s
    for _ in range(12):
        t2 = re.sub(r'(>[^<]*?)(?<![/.\w@])NimarkoGram', lambda m: m[1] + 'Lumigram', t)
        if t2 == t:
            break
        t = t2
    if t != s:
        open(f, 'w', encoding='utf-8').write(t)

# launcher icon: violet square, white L, gold dot
from PIL import Image, ImageDraw
S = [(67, 41), (63, 32), (42, 31), (41, 43), (40, 53), (67, 54), (66, 65), (65, 77), (44, 77), (39, 67)]


def bezier(pts):
    out = []
    for i in range(0, len(pts) - 1, 3):
        p0, p1, p2, p3 = pts[i:i + 4]
        for k in range(21):
            t = k / 20
            u = 1 - t
            out.append((u**3 * p0[0] + 3 * u * u * t * p1[0] + 3 * u * t * t * p2[0] + t**3 * p3[0],
                        u**3 * p0[1] + 3 * u * u * t * p1[1] + 3 * u * t * t * p2[1] + t**3 * p3[1]))
    return out


curve = [(43, 33), (43, 73), (68, 73)]
VEC = '<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108">{}</vector>\n'
path = 'M43,33 L43,73 L68,73'
fg = (f'<path android:pathData="{path}" android:strokeColor="#FFFFFF" android:strokeWidth="10" android:strokeLineCap="round" android:fillColor="#00000000"/>'
      '<path android:pathData="M70,38 a4.5,4.5 0 1,0 0.1,0 z" android:fillColor="#FFD45E"/>')
res = SA + 'src/main/res/'
os.makedirs(res + 'drawable', exist_ok=True)
open(res + 'drawable/sintro_fg.xml', 'w').write(VEC.format(fg))
open(res + 'drawable/sintro_bg.xml', 'w').write(VEC.format('<path android:pathData="M0,0h108v108h-108z" android:fillColor="#4A35D9"/>'))
adaptive = ('<?xml version="1.0" encoding="utf-8"?>\n<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">'
            '<background android:drawable="@drawable/sintro_bg"/><foreground android:drawable="@drawable/sintro_fg"/>'
            '<monochrome android:drawable="@drawable/sintro_fg"/></adaptive-icon>\n')
for f in glob.glob(res + 'mipmap-anydpi-v26/*_launcher_sa.xml'):
    open(f, 'w').write(adaptive)
for dpi, size in (('mdpi', 48), ('hdpi', 72), ('xhdpi', 96), ('xxhdpi', 144), ('xxxhdpi', 192)):
    k = size * 4
    img = Image.new('RGBA', (k, k), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rounded_rectangle((0, 0, k - 1, k - 1), radius=k // 4, fill=(0x4A, 0x35, 0xD9, 255))
    pts = [(x / 108 * k, y / 108 * k) for x, y in curve]
    d.line(pts, fill=(255, 255, 255, 255), width=int(10 / 108 * k), joint='curve')
    for x, y in (pts[0], pts[-1]):
        r = 5 / 108 * k
        d.ellipse((x - r, y - r, x + r, y + r), fill=(255, 255, 255, 255))
    r = 4.5 / 108 * k
    d.ellipse((70 / 108 * k - r, 38 / 108 * k - r, 70 / 108 * k + r, 38 / 108 * k + r), fill=(0xFF, 0xD4, 0x5E, 255))
    folder = res + f'mipmap-{dpi}/'
    for f in glob.glob(folder + '*_launcher_sa.png'):
        img.save(f)

# our authorship in the app, no calls home to the original author's servers
SRC = glob.glob(P + 'src/main/java/**/*.java', recursive=True) + glob.glob(P + 'src/main/java/**/*.kt', recursive=True)
for f in SRC:
    s = open(f, encoding='utf-8').read()
    t = s.replace('ettacent.dev', 'sintrogram.invalid').replace('https://t.me/NimarkoVPN_Bot', 'https://t.me/dexuvu')
    t = re.sub(r'("[^"\n]*?)(?<![/.\w])NimarkoGram(?![A-Za-z0-9_])', lambda m: m[1] + 'Lumigram', t)
    if t != s:
        open(f, 'w', encoding='utf-8').write(t)
app = P + 'src/main/java/app/nimarkogram/messenger/'
sub(app + 'preferences/MainPreferencesActivity.java', 'SOURCE_REPOSITORY_URL = "https://github.com/Ettacent/NimarkoGram"', 'SOURCE_REPOSITORY_URL = "https://github.com/klod07871-maker/sentogram"')
sub(app + 'updater/UpdateConfig.java', 'getBoolean("autoOTA", true)', 'getBoolean("autoOTA", true)')
about = app + 'preferences/AboutPreferencesActivity.java'
s = open(about, encoding='utf-8').read()
i = s.index('        if (!BuildConfig.NIMARKO_PLAY) {')
j = s.index('        items.add(UItem.asShadow(null));', i)
s = s[:i] + (
    '        items.add(UItem.asButton(9001, "Автор клиента: @dexuvu"));\n'
    '        items.add(UItem.asButton(9002, "Исходный код Lumigram"));\n'
    '        items.add(UItem.asButton(9003, "Сделан на основе NimarkoGram"));\n'
    '        items.add(UItem.asShadow("Lumigram сделан на основе NimarkoGram (github.com/Ettacent/NimarkoGram), '
    'который основан на официальном Telegram для Android. Лицензия GPL v2."));\n') + s[j + len('        items.add(UItem.asShadow(null));\n'):]
old = '        if (item.id == ID_DEBUG) {'
assert old in s
s = s.replace(old, (
    '        if (item.id == 9001) {\n'
    '            org.telegram.messenger.browser.Browser.openUrl(getParentActivity(), "https://t.me/dexuvu");\n'
    '        } else if (item.id == 9002) {\n'
    '            org.telegram.messenger.browser.Browser.openUrl(getParentActivity(), "https://github.com/klod07871-maker/sentogram");\n'
    '        } else if (item.id == 9003) {\n'
    '            org.telegram.messenger.browser.Browser.openUrl(getParentActivity(), "https://github.com/Ettacent/NimarkoGram");\n'
    '        } else if (item.id == ID_DEBUG) {'))
open(about, 'w', encoding='utf-8').write(s)

# updates come from our own GitHub, newer build number = update offered
sub(app + 'updater/AppUpdater.java', 'https://update.sintrogram.invalid/api/app-version?id=nimarkogram', 'https://raw.githubusercontent.com/klod07871-maker/sentogram/nimarko/update.json')
sub('gradle.properties', 'APP_VERSION_CODE=7421', 'APP_VERSION_CODE=' + os.environ.get('SINTRO_VERSION_CODE', '100000'))
# Lumigram features: ghost mode, deleted messages, edit history, text commands, settings screen
j = P + 'src/main/java/'
after(j + 'org/telegram/tgnet/ConnectionsManager.java', r'TLObject hookedObject = objectIn;',
      '\n        if (com.sintrogram.messenger.SintroGhost.swallow(objectIn)) {\n            return;\n        }')
mc = j + 'org/telegram/messenger/MessagesController.java'
after(mc, r'ArrayList<Integer> arrayList = deletedMessages\.valueAt\(a\);\s*getMessagesStorage\(\)\.getStorageQueue\(\)\.postRunnable\(\(\) -> \{',
      '\n                    com.sintrogram.messenger.SintroDeleted.capture(currentAccount, key, arrayList);')
after(mc, r'if \(editingMessages != null\) \{',
      '\n                com.sintrogram.messenger.SintroEdits.capture(currentAccount, editingMessages);')
after(j + 'org/telegram/ui/Components/ChatActivityEnterView.java',
      r'public boolean processSendingText\(CharSequence text, boolean notify, int scheduleDate, int scheduleRepeatPeriod, long payStars\) \{',
      '\n        text = com.sintrogram.messenger.SintroTools.apply(text);')
mp = app + 'preferences/MainPreferencesActivity.java'
sub(mp, '        arrayList.add(category(this, ID_ABOUT, IconBackgroundColors.BLUE,',
    '        arrayList.add(category(this, 9100, IconBackgroundColors.PURPLE,\n'
    '                R.drawable.ghost_solar, R.string.SintroCatTitle, R.string.SintroCatSummary, "sintro"));\n'
    '        arrayList.add(category(this, ID_ABOUT, IconBackgroundColors.BLUE,')
sub(mp, '            case ID_ABOUT:\n', '            case 9100:\n                presentFragment(new com.sintrogram.messenger.SintroPreferencesActivity());\n                break;\n            case ID_ABOUT:\n')

# Lumigram verification mark (list: verified.json), drawn by our own code, tap opens our card
sub(app + 'badges/BadgesController.java', '            BadgeEntry e = isUser ? getUserEntry(id) : getChatEntry(id);',
    '            if (com.sintrogram.messenger.SintroVerified.has(id, isUser)) {\n'
    '                return com.sintrogram.messenger.SintroVerified.BADGE;\n            }\n'
    '            BadgeEntry e = isUser ? getUserEntry(id) : getChatEntry(id);')
emoji = j + 'org/telegram/ui/Components/AnimatedEmojiDrawable.java'
sub(emoji, 'if (document != null || documentRequestPending || documentId == 0) return;',
    'if (document != null || documentRequestPending || documentId == 0 || documentId == com.sintrogram.messenger.SintroBadge.ID) return;')
after(emoji, r'private void draw\(Canvas canvas, boolean ownsLoadFade\) \{',
      '\n        if (documentId == com.sintrogram.messenger.SintroBadge.ID) {\n            com.sintrogram.messenger.SintroBadge.draw(canvas, getBounds(), alpha);\n            return;\n        }')
after(emoji, r'public void draw\(Canvas canvas, Rect drawableBounds, float alpha\) \{',
      '\n        if (documentId == com.sintrogram.messenger.SintroBadge.ID) {\n            com.sintrogram.messenger.SintroBadge.draw(canvas, drawableBounds, alpha);\n            return;\n        }')
after(emoji, r'if \(!\(drawable instanceof AnimatedEmojiDrawable\)\) \{\s*return true;\s*\}',
      '\n            if (((AnimatedEmojiDrawable) drawable).getDocumentId() == com.sintrogram.messenger.SintroBadge.ID) {\n                return true;\n            }')
after(j + 'org/telegram/ui/ProfileActivity.java', r'private void showNimarkoBadgeBulletin\(app\.nimarkogram\.messenger\.api\.dto\.BadgeDTO badge\) \{\s*try \{',
      '\n            if (badge != null && badge.getDocumentId() == com.sintrogram.messenger.SintroBadge.ID) {\n'
      '                com.sintrogram.messenger.SintroBadge.showFor(this, currentAccount, userId != 0 ? userId : -chatId);\n                return;\n            }')
after(j + 'org/telegram/ui/Components/ChatAvatarContainer.java', r'private void showNimarkoBadgeBulletin\(app\.nimarkogram\.messenger\.api\.dto\.BadgeDTO badge\) \{\s*try \{',
      '\n            if (badge != null && parentFragment != null && badge.getDocumentId() == com.sintrogram.messenger.SintroBadge.ID) {\n'
      '                com.sintrogram.messenger.SintroBadge.showFor(parentFragment, currentAccount, parentFragment.getDialogId());\n                return;\n            }')

# our own mark instead of the original plane: splash, welcome screen, settings header
art = P + 'src/main/res/values/nm_brand_art.xml'
t = open(art, encoding='utf-8').read()
t = re.sub(r'(<string name="nm_brand_plane_body_path"[^>]*>)[^<]*', r'\1M0 0H70V190H180V260H0Z', t)
t = re.sub(r'(<string name="nm_brand_plane_wing_path"[^>]*>)[^<]*', r'\1M120 0H170V50H120Z', t)
open(art, 'w', encoding='utf-8').write(t)
sub(j + 'org/telegram/ui/IntroActivity.java', 'paint.setColor(ThemeColors.TELEGRAM_COLOR);', 'paint.setColor(0xFF4A35D9);')

print('patched')
