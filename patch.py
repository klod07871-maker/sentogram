#!/usr/bin/env python3
"""Turns a checkout of NimarkoGram into kaonGram. Usage: patch.py <upstream dir>"""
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
        t2 = re.sub(r'(>[^<]*?)(?<![/.\w@])NimarkoGram', lambda m: m[1] + 'kaonGram', t)
        if t2 == t:
            break
        t = t2
    if t != s:
        open(f, 'w', encoding='utf-8').write(t)

# launcher icon: faceted paper dart on a violet gradient, glowing trail
from PIL import Image, ImageDraw
C0, C1 = (0x1B, 0x10, 0x55), (0x8A, 0x3F, 0xE8)  # gradient corners
DART = [  # (points in a 108 grid, colour)
    ([(80, 30), (28, 50), (51, 58)], (255, 255, 255)),
    ([(80, 30), (51, 58), (52, 84)], (255, 176, 99)),
    ([(51, 58), (28, 50), (46, 70)], (255, 223, 190)),
]
SPARKS = [(23, 74, 3.2), (33, 87, 2.2), (15, 63, 2.0), (70, 14, 2.4), (92, 44, 1.8)]


def fit(p, k=0.88):
    return (54 + (p[0] - 54) * k, 54 + (p[1] - 54) * k)


def hexc(c):
    return '#%02X%02X%02X' % c


def dart_paths():
    out = ''
    for poly, col in DART:
        pts = [fit(p) for p in poly]
        d = 'M%.1f,%.1f L%.1f,%.1f L%.1f,%.1f z' % (pts[0] + pts[1] + pts[2])
        out += '<path android:pathData="%s" android:fillColor="%s"/>' % (d, hexc(col))
    for x, y, r in SPARKS:
        x, y = fit((x, y))
        out += '<path android:pathData="M%.1f,%.1f a%.1f,%.1f 0 1,0 0.1,0 z" android:fillColor="#FFD45E"/>' % (x, y - r, r, r)
    return out


GRAD = ('<path android:pathData="M0,0h108v108h-108z"><aapt:attr name="android:fillColor"><gradient android:type="linear" '
        'android:startX="0" android:startY="0" android:endX="108" android:endY="108" android:startColor="%s" android:endColor="%s"/>'
        '</aapt:attr></path>') % (hexc(C0), hexc(C1))
VEC = ('<vector xmlns:android="http://schemas.android.com/apk/res/android" xmlns:aapt="http://schemas.android.com/aapt" '
       'android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108">{}</vector>\n')
res = SA + 'src/main/res/'
os.makedirs(res + 'drawable', exist_ok=True)
open(res + 'drawable/sintro_fg.xml', 'w').write(VEC.format(dart_paths()))
open(res + 'drawable/sintro_bg.xml', 'w').write(VEC.format(GRAD))
adaptive = ('<?xml version="1.0" encoding="utf-8"?>\n<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">'
            '<background android:drawable="@drawable/sintro_bg"/><foreground android:drawable="@drawable/sintro_fg"/>'
            '<monochrome android:drawable="@drawable/sintro_fg"/></adaptive-icon>\n')
for f in glob.glob(res + 'mipmap-anydpi-v26/*_launcher_sa.xml'):
    open(f, 'w').write(adaptive)


def render(k):
    bg = Image.new('RGBA', (k, k))
    px = bg.load()
    for y in range(k):
        for x in range(k):
            t = (x + y) / (2 * k - 2)
            px[x, y] = tuple(int(C0[i] + (C1[i] - C0[i]) * t) for i in range(3)) + (255,)
    mask = Image.new('L', (k, k), 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, k - 1, k - 1), radius=k // 4, fill=255)
    img = Image.new('RGBA', (k, k), (0, 0, 0, 0))
    img.paste(bg, (0, 0), mask)
    d = ImageDraw.Draw(img)
    for poly, col in DART:
        d.polygon([(fit(p)[0] / 108 * k, fit(p)[1] / 108 * k) for p in poly], fill=col + (255,))
    for x, y, r in SPARKS:
        x, y = fit((x, y))
        x, y, r = x / 108 * k, y / 108 * k, r / 108 * k
        d.ellipse((x - r, y - r, x + r, y + r), fill=(0xFF, 0xD4, 0x5E, 255))
    return img


for dpi, size in (('mdpi', 48), ('hdpi', 72), ('xhdpi', 96), ('xxhdpi', 144), ('xxxhdpi', 192)):
    img = render(size * 4).resize((size, size), Image.LANCZOS)
    for f in glob.glob(res + f'mipmap-{dpi}/*_launcher_sa.png'):
        img.save(f)

# splash and welcome marks use the same dart
d3 = ''
for poly, col in DART:
    d3 += '<path android:pathData="M%d,%d L%d,%d L%d,%d z" android:fillColor="%s"/>' % (poly[0] + poly[1] + poly[2] + (hexc(col),))
for x, y, r in SPARKS:
    d3 += '<path android:pathData="M%.1f,%.1f a%.1f,%.1f 0 1,0 0.1,0 z" android:fillColor="#FFD45E"/>' % (x, y - r, r, r)
P_RES = P + 'src/main/res/drawable/'
open(P_RES + 'nm_intro_brand_mark.xml', 'w').write(
    '<?xml version="1.0" encoding="utf-8"?>\n<vector xmlns:android="http://schemas.android.com/apk/res/android" '
    'android:width="100dp" android:height="100dp" android:viewportWidth="704" android:viewportHeight="704" android:autoMirrored="false">'
    '<group android:scaleX="5.6" android:scaleY="5.6" android:translateX="49.6" android:translateY="32.8">' + d3 + '</group></vector>\n')
open(P_RES + 'splash_plane_avd.xml', 'w').write(
    '<animated-vector xmlns:android="http://schemas.android.com/apk/res/android" xmlns:aapt="http://schemas.android.com/aapt">'
    '<aapt:attr name="android:drawable"><vector android:name="splash" android:width="320dp" android:height="320dp" android:viewportWidth="320" android:viewportHeight="320" android:alpha="1">'
    '<group android:name="discG" android:pivotX="160" android:pivotY="160" android:scaleX="1" android:scaleY="1">'
    '<path android:pathData="M 160 60 C 215.23 60 260 104.77 260 160 C 260 215.23 215.23 260 160 260 C 104.77 260 60 215.23 60 160 C 60 104.77 104.77 60 160 60 Z" android:fillColor="#2A1A78"/>'
    '<group android:scaleX="1.5" android:scaleY="1.5" android:translateX="79" android:translateY="73">' + d3 + '</group></group></vector></aapt:attr>'
    '<target android:name="splash"><aapt:attr name="android:animation"><objectAnimator android:propertyName="alpha" android:startOffset="100" android:duration="150" android:valueFrom="0" android:valueTo="1" android:valueType="floatType" android:interpolator="@android:interpolator/fast_out_slow_in"/></aapt:attr></target>'
    '<target android:name="discG"><aapt:attr name="android:animation"><set>'
    '<objectAnimator android:propertyName="scaleX" android:startOffset="100" android:duration="300" android:valueFrom="0.5" android:valueTo="1" android:valueType="floatType" android:interpolator="@android:anim/overshoot_interpolator"/>'
    '<objectAnimator android:propertyName="scaleY" android:startOffset="100" android:duration="300" android:valueFrom="0.5" android:valueTo="1" android:valueType="floatType" android:interpolator="@android:anim/overshoot_interpolator"/>'
    '</set></aapt:attr></target></animated-vector>\n')

# our authorship in the app, no calls home to the original author's servers
SRC = glob.glob(P + 'src/main/java/**/*.java', recursive=True) + glob.glob(P + 'src/main/java/**/*.kt', recursive=True)
for f in SRC:
    s = open(f, encoding='utf-8').read()
    t = s.replace('ettacent.dev', 'sintrogram.invalid').replace('https://t.me/NimarkoVPN_Bot', 'https://t.me/dexuvu')
    t = re.sub(r'("[^"\n]*?)(?<![/.\w])NimarkoGram(?![A-Za-z0-9_])', lambda m: m[1] + 'kaonGram', t)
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
    '        if (!BuildConfig.NIMARKO_PLAY) {\n'
    '            items.add(category(this, ID_UPDATES, IconBackgroundColors.BLUE, R.drawable.msg_info_solar,\n'
    '                    R.string.UP_CheckForUpdates, R.string.NM_SettingsSummaryUpdates, "nimarko_updates"));\n'
    '        }\n'
    '        items.add(UItem.asButton(9001, "Автор клиента: @dexuvu"));\n'
    '        items.add(UItem.asButton(9002, "Исходный код kaonGram"));\n'
    '        items.add(UItem.asButton(9003, "Сделан на основе NimarkoGram"));\n'
    '        items.add(UItem.asShadow("kaonGram сделан на основе NimarkoGram (github.com/Ettacent/NimarkoGram), '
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
# kaonGram features: ghost mode, deleted messages, edit history, text commands, settings screen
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
    '        arrayList.add(category(this, 9200, IconBackgroundColors.ORANGE_DEEP,\n'
    '                R.drawable.msg_info_solar, R.string.SintroShowTitle, R.string.SintroShowSummary, "sintro_showcase"));\n'
    '        arrayList.add(category(this, ID_ABOUT, IconBackgroundColors.BLUE,')
sub(mp, '            case ID_ABOUT:\n', '            case 9200:\n                presentFragment(new com.sintrogram.messenger.SintroShowcaseActivity());\n                break;\n            case 9100:\n                presentFragment(new com.sintrogram.messenger.SintroPreferencesActivity());\n                break;\n            case ID_ABOUT:\n')

dlg = j + 'org/telegram/ui/DialogsActivity.java'
sub(dlg, '        searchItem = menu.addItem(0, R.drawable.outline_header_search).setIsSearchField(true, false);',
    '        if (initialDialogsType == DIALOGS_TYPE_DEFAULT) {\n'
    '            ActionBarMenuItem showcaseItem = menu.addItem(9200, R.drawable.sintro_showcase);\n'
    '            showcaseItem.setContentDescription("Витрина kaona");\n'
    '            showcaseItem.setOnClickListener(v -> presentFragment(new com.sintrogram.messenger.SintroShowcaseActivity()));\n'
    '        }\n'
    '        searchItem = menu.addItem(0, R.drawable.outline_header_search).setIsSearchField(true, false);')

# kaonGram verification mark (list: verified.json), drawn by our own code, tap opens our card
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
t = re.sub(r'(<string name="nm_brand_plane_body_path"[^>]*>)[^<]*', r'\1M52 0L0 20L23 28L24 54Z', t)
t = re.sub(r'(<string name="nm_brand_plane_wing_path"[^>]*>)[^<]*', r'\1M52 0L23 28L24 54Z', t)
open(art, 'w', encoding='utf-8').write(t)
sub(j + 'org/telegram/ui/IntroActivity.java', 'paint.setColor(ThemeColors.TELEGRAM_COLOR);', 'paint.setColor(0xFF2A1A78);')

# design: palette hook, rounder shapes, bolder tab pill
after(j + 'org/telegram/ui/ActionBar/Theme.java', r'public static int getColor\(int key, boolean\[\] isDefault, boolean ignoreAnimation\) \{',
      '\n        Integer sintro = com.sintrogram.messenger.SintroColors.color(key);\n        if (sintro != null) {\n            return sintro;\n        }')
after(j + 'org/telegram/ui/LaunchActivity.java', r'protected void onCreate\(Bundle savedInstanceState\) \{', '\n        com.sintrogram.messenger.SintroColors.shape();')
sub(j + 'org/telegram/ui/Components/glass/GlassTabView.java', 'Theme.multAlpha(colorSelected, 0.09f * alpha)', 'Theme.multAlpha(colorSelected, com.sintrogram.messenger.SintroColors.tabAlpha(0.09f) * alpha)')
sub(j + 'org/telegram/ui/MainTabsLayout.java', 'Theme.multAlpha(Theme.getColor(Theme.key_glass_tabSelected, resourcesProvider), 0.09f)', 'Theme.multAlpha(Theme.getColor(Theme.key_glass_tabSelected, resourcesProvider), com.sintrogram.messenger.SintroColors.tabAlpha(0.09f))', count=2)

# auto-reply
after(j + 'org/telegram/messenger/MessagesController.java',
      r'public boolean updateInterfaceWithMessages\(long dialogId, ArrayList<MessageObject> messages, int mode\) \{\s*if \(messages == null \|\| messages\.isEmpty\(\)\) \{\s*return false;\s*\}',
      '\n        if (mode != ChatActivity.MODE_SCHEDULED && mode != ChatActivity.MODE_QUICK_REPLIES && mode != ChatActivity.MODE_WELCOME_MESSAGES) {\n'
      '            com.sintrogram.messenger.SintroAuto.onIncoming(currentAccount, dialogId, messages);\n        }')

# stretch the screen
after(j + 'org/telegram/ui/LaunchActivity.java', r'protected void onResume\(\) \{', '\n        com.sintrogram.messenger.SintroStretch.apply(this);')

# status under the nickname: show it once after the update (can be switched off in kaonGram settings)
after(j + 'org/telegram/ui/LaunchActivity.java', r'protected void onCreate\(Bundle savedInstanceState\) \{', '\n        com.sintrogram.messenger.SintroStatusFix.run();')

print('patched')
