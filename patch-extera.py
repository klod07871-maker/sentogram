#!/usr/bin/env python3
"""Turns a checkout of exteraGram into SintroGram. Usage: patch.py <upstream dir>"""
import glob, json, os, re, shutil, sys

here = os.path.dirname(os.path.abspath(__file__))
os.chdir(sys.argv[1])
P = 'TMessagesProj/'
J = P + 'src/main/java/'
EX = J + 'com/exteragram/messenger/'
TG = J + 'org/telegram/'


def sub(path, old, new, count=1):
    s = open(path, encoding='utf-8').read()
    if old not in s:
        sys.exit(f'patch failed: {path}: {old!r} not found')
    open(path, 'w', encoding='utf-8').write(s.replace(old, new, count))  # count=-1: all


def after(path, pattern, addition):
    """Insert addition right after the first regex match."""
    s = open(path, encoding='utf-8').read()
    m = re.search(pattern, s)
    if not m:
        sys.exit(f'patch failed: {path}: /{pattern}/ not found')
    open(path, 'w', encoding='utf-8').write(s[:m.end()] + addition + s[m.end():])


shutil.copytree(os.path.join(here, 'overlay'), '.', dirs_exist_ok=True)

# identity
sub('gradle.properties', 'APP_PACKAGE=com.exteragram.messenger', 'APP_PACKAGE=com.sintrogram.messenger')
sub(P + 'build.gradle', '"exteraGram-${', '"SintroGram-${')
strings = P + 'src/main/res/values/extera.xml'
sub(strings, '>exteraGram</string>', '>SintroGram</string>')
sub(strings, '>exteraGram Preferences<', '>SintroGram Preferences<')
for name in ('PluginsNotSupported', 'WeatherLocationPermissionNo', 'PauseOnMinimizeInfo', 'ResetPreferences', 'ResetPreferencesInfo'):
    s = open(strings, encoding='utf-8').read()
    s = re.sub(rf'(<string name="{name}">)(.*?)(</string>)', lambda m: m[1] + m[2].replace('exteraGram', 'SintroGram') + m[3], s)
    open(strings, 'w', encoding='utf-8').write(s)

# firebase: stub project, nothing to upload
json.dump({"project_info": {"project_number": "100000000000", "project_id": "sintrogram-stub", "storage_bucket": "sintrogram-stub.appspot.com"},
           "client": [{"client_info": {"mobilesdk_app_id": "1:100000000000:android:0000000000000000",
                                       "android_client_info": {"package_name": "com.sintrogram.messenger"}},
                       "oauth_client": [], "api_key": [{"current_key": "AIzaSy" + "0" * 33}], "services": {}}],
           "configuration_version": "1"}, open(P + 'google-services.json', 'w'))
with open(P + 'build.gradle', 'a') as f:
    f.write("\n\ntasks.configureEach { task ->\n    if (task.name.startsWith('uploadCrashlytics')) {\n        task.enabled = false\n    }\n}\n")

# launcher icon
res = P + 'src/main/res-appicons/'
os.makedirs(res + 'drawable', exist_ok=True)
S = 'M67,41 C63,32 42,31 41,43 C40,53 67,54 66,65 C65,77 44,77 39,67'
VEC = '<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108">{}</vector>\n'
open(res + 'drawable/sintro_icon_fg.xml', 'w').write(VEC.format(
    f'<path android:pathData="{S}" android:strokeColor="#FFFFFF" android:strokeWidth="10" android:strokeLineCap="round" android:fillColor="#00000000"/>'
    '<path android:pathData="M72,29 a4.5,4.5 0 1,0 0.1,0 z" android:fillColor="#FFD45E"/>'))
open(res + 'drawable/sintro_icon_bg.xml', 'w').write(VEC.format('<path android:pathData="M0,0h108v108h-108z" android:fillColor="#4A35D9"/>'))
for f in glob.glob(res + 'mipmap*/ic_launcher.*') + glob.glob(res + 'mipmap*/ic_launcher_round.*'):
    os.remove(f)
for name in ('ic_launcher', 'ic_launcher_round'):
    open(res + f'mipmap-anydpi-v26/{name}.xml', 'w').write(
        '<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">'
        '<background android:drawable="@drawable/sintro_icon_bg"/><foreground android:drawable="@drawable/sintro_icon_fg"/>'
        '<monochrome android:drawable="@drawable/sintro_icon_fg"/></adaptive-icon>\n')
    os.makedirs(res + 'mipmap-anydpi', exist_ok=True)
    open(res + f'mipmap-anydpi/{name}.xml', 'w').write(
        '<layer-list xmlns:android="http://schemas.android.com/apk/res/android">'
        '<item android:drawable="@drawable/sintro_icon_bg"/><item android:drawable="@drawable/sintro_icon_fg"/></layer-list>\n')

# never offer upstream builds as our update; passkeys only work for official ids
build_vars = TG + 'messenger/BuildVars.java'
sub(build_vars, 'SUPPORTS_PASSKEYS = Build.VERSION.SDK_INT >= 34;', 'SUPPORTS_PASSKEYS = false;')
sub(build_vars, 'https://github.com/exteraSquad/exteraGram/releases/latest', 'https://github.com/klod07871-maker/sentogram/releases/latest')
launch = TG + 'ui/LaunchActivity.java'
for sig in (r'public void checkAppUpdate\(boolean force, Browser\.Progress progress\) \{', r'public void checkAppUpdateOld\(boolean force, Browser\.Progress progress\) \{'):
    after(launch, sig, '\n        if (true) return; // SintroGram updates come from its own releases')

# login must never fail silently
login = TG + 'ui/LoginActivity.java'
s = open(login, encoding='utf-8').read()
s, n = re.subn(r'AlertsCreator\.processError\(currentAccount, error, LoginActivity\.this, req, phoneInputData\.phoneNumber\);',
               'needShowAlert("SintroGram", error.code + " " + error.text);', s, count=1)
print('login error dialog:', n)
open(login, 'w', encoding='utf-8').write(s)

# ghost mode
after(TG + 'tgnet/ConnectionsManager.java', r'private void sendRequestInternal\([^)]*\) \{',
      '\n        if (com.sintrogram.messenger.SintroGhost.swallow(object)) {\n            return;\n        }')

# text commands
after(TG + 'ui/Components/ChatActivityEnterView.java', r'public boolean processSendingText\(CharSequence text, boolean notify, int scheduleDate, int scheduleRepeatPeriod, long payStars\) \{',
      '\n        text = com.sintrogram.messenger.SintroTools.apply(text);')

# accent colors
after(TG + 'ui/ActionBar/Theme.java', r'public static int getColor\(int key, boolean\[\] isDefault, boolean ignoreAnimation\) \{',
      '\n        Integer sintro = com.sintrogram.messenger.SintroColors.color(key);\n        if (sintro != null) {\n            return sintro;\n        }')

# verification badge
emoji = TG + 'ui/Components/AnimatedEmojiDrawable.java'
s = open(emoji, encoding='utf-8').read()
s, n = re.subn(r'(this\.documentId = documentId;\n)(\s*(?:this\.absolutePath = absolutePath;\n\s*)?)(getDocumentFetcher\(currentAccount\)\.fetchDocument)',
               r'\1\2if (documentId != com.sintrogram.messenger.SintroBadge.ID) \3', s)
if n != 2:
    sys.exit(f'patch failed: emoji constructors ({n})')
open(emoji, 'w', encoding='utf-8').write(s)
after(emoji, r'public void draw\(@NonNull Canvas canvas\) \{(?=\s*if \(imageReceiver == null\))',
      '\n        if (documentId == com.sintrogram.messenger.SintroBadge.ID) {\n            com.sintrogram.messenger.SintroBadge.draw(canvas, getBounds(), alpha);\n            return;\n        }')
after(emoji, r'public void draw\(Canvas canvas, Rect drawableBounds, float alpha\) \{',
      '\n        if (documentId == com.sintrogram.messenger.SintroBadge.ID) {\n            com.sintrogram.messenger.SintroBadge.draw(canvas, drawableBounds, alpha);\n            return;\n        }')

badges = EX + 'badges/BadgesController.kt'
sub(badges, '            if (!isUser && isTrusted(id)) {', '''            if (com.sintrogram.messenger.SintroCloud.isVerified(id, isUser)) {
                return BadgeDTO(com.sintrogram.messenger.SintroBadge.ID, null)
            }
            if (!isUser && isTrusted(id)) {''')
# tapping our badge opens our own card
after(badges, r'fun openProfileBadge\([^)]*\) \{\s*user \?: return', '''
        if (getBadge(user)?.documentId == com.sintrogram.messenger.SintroBadge.ID) {
            com.sintrogram.messenger.SintroBadge.showSheet(fragment, UserObject.getUserName(user), resourcesProvider)
            return
        }''')
after(badges, r'val badge = getBadge\(chat\) \?: return(?=\s*showBadgeBulletin\(fragment, badge, chat)', '''
        if (badge.documentId == com.sintrogram.messenger.SintroBadge.ID) {
            com.sintrogram.messenger.SintroBadge.showSheet(fragment, chat.title, resourcesProvider)
            return
        }''')

# settings entry
prefs = EX + 'preferences/MainPreferencesActivity.kt'
sub(prefs, '        SOURCE_CODE;', '        SOURCE_CODE,\n        SINTRO;')
sub(prefs, '        items.add(uButton(PreferenceItem.GENERAL_CATEGORY',
    '        items.add(uButton(PreferenceItem.SINTRO, "SintroGram", R.drawable.msg_fave, linkAlias = "sintrogram"))\n        items.add(uButton(PreferenceItem.GENERAL_CATEGORY')
s = open(prefs, encoding='utf-8').read()
a = s.index('        val community = findCommunity()')
b = s.index('        items.add(uButton(PreferenceItem.SOURCE_CODE')
s = s[:a] + s[b:]
s = s.replace('        requestCommunity()\n        return fragmentView', '        return fragmentView')
open(prefs, 'w', encoding='utf-8').write(s)
sub(prefs, 'https://github.com/exteraSquad/exteraGram', 'https://github.com/klod07871-maker/sentogram')
sub(prefs, '            PreferenceItem.GENERAL_CATEGORY -> presentFragment',
    '            PreferenceItem.SINTRO -> presentFragment(com.sintrogram.messenger.SintroPreferencesActivity())\n            PreferenceItem.GENERAL_CATEGORY -> presentFragment')
sub(prefs, 'PreferenceItem.HEADER_CELL -> if (!BuildVars.PM_BUILD) (parentActivity as? LaunchActivity)?.checkAppUpdate(true)',
    'PreferenceItem.HEADER_CELL -> presentFragment(com.sintrogram.messenger.SintroPreferencesActivity())')
# journal of messages deleted by others
after(TG + 'messenger/MessagesController.java', r'ArrayList<Integer> arrayList = deletedMessages\.valueAt\(a\);\s*getMessagesStorage\(\)\.getStorageQueue\(\)\.postRunnable\(\(\) -> \{',
      '\n                    com.sintrogram.messenger.SintroDeleted.capture(currentAccount, key, arrayList);')

# the app is SintroGram everywhere; the required exteraGram notice lives in "О приложении"
KEEP = ('Developer', 'DeveloperCompact', 'Supporter')  # about their own team, never shown: their badges are off
for f in glob.glob(P + 'src/main/res/values*/extera.xml'):
    s = open(f, encoding='utf-8').read()
    s = re.sub(r'(<string name="(\w+)"[^>]*>)(.*?)(</string>)',
               lambda m: m[0] if m[2] in KEEP else m[1] + m[3].replace('exteraGram', 'SintroGram') + m[4], s, flags=re.S)
    open(f, 'w', encoding='utf-8').write(s)
sub(TG + 'messenger/LocaleController.java', 'replaceAll("Telegram", "exteraGram")', 'replaceAll("Telegram", "SintroGram")')
sub(EX + 'utils/text/LocaleUtils.java', 'return "exteraGram";', 'return "SintroGram";')
# media folders
for name in ('messenger/ImageLoader', 'messenger/SharedConfig', 'messenger/AndroidUtilities', 'messenger/FilesMigrationService', 'ui/Components/ChatAttachAlertDocumentLayout'):
    f = TG + name + '.java'
    sub(f, '"exteraGram', '"SintroGram', -1)
sub(EX + 'ExteraConfig.kt', 'StringPref("exteraGram")', 'StringPref("SintroGram")')
sub(EX + 'preferences/appearance/components/AvatarCornersPreviewCell.java', 'EXTERAGRAM_USERNAME = "exteraGram"', 'EXTERAGRAM_USERNAME = "telegram"')
sub(EX + 'preferences/appearance/components/AvatarCornersPreviewCell.java', 'EXTERAGRAM_ID = 1571726392;', 'EXTERAGRAM_ID = 0;')
# their badges and donations are not ours to show
sub(badges, 'val apiBadge = apiBadgeSource.getBadge(id, isUser)', 'val apiBadge: BadgeDTO? = null')
other = EX + 'preferences/OtherPreferencesActivity.kt'
sub(other, 'donates = getDonates()', 'donates = emptyList()')
sub(other, 'if (donates.isNotEmpty() || BadgesController.isSupporter(userConfig.clientUserId)) {', 'if (donates.isNotEmpty()) {')
# only our own launcher icon
sub(EX + 'appicons/AppIconController.java', 'Arrays.asList(GeneratedAppIcons.create())', 'Arrays.asList(GeneratedAppIcons.create()).subList(0, 1)')
for f in glob.glob(res + 'mipmap*/ic_launcher_foreground.*'):
    os.remove(f)
shutil.copy(res + 'drawable/sintro_icon_fg.xml', res + 'mipmap-anydpi/ic_launcher_foreground.xml')
shutil.copy(res + 'drawable/sintro_icon_fg.xml', P + 'src/main/res/drawable/ic_monochrome.xml')
# iOS interface
after(TG + 'ui/ActionBar/Theme.java', r'public static int getColor\(int key, boolean\[\] isDefault, boolean ignoreAnimation\) \{',
      '\n        Integer ios = com.sintrogram.messenger.SintroIos.color(key);\n        if (ios != null) {\n            return ios;\n        }')
after(TG + 'ui/Components/Switch.java', r'protected void onDraw\(Canvas canvas\) \{\s*if \(getVisibility\(\) != VISIBLE\) \{\s*return;\s*\}',
      '\n        if (com.sintrogram.messenger.SintroIos.drawSwitch(canvas, this, progress)) {\n            return;\n        }')
after(TG + 'ui/ActionBar/ActionBar.java', r'public void setBackButtonImage\(int resource\) \{',
      '\n        if (resource == org.telegram.messenger.R.drawable.ic_ab_back && com.sintrogram.messenger.SintroIos.active()) {\n            resource = org.telegram.messenger.R.drawable.sintro_ios_back;\n        }')
# history of edited messages
sub(TG + 'messenger/MessagesController.java', """        if (editingMessages != null) {
            for (int b = 0, size = editingMessages.size(); b < size; b++) {
                TLRPC.TL_messages_messages messagesRes""", """        if (editingMessages != null) {
            com.sintrogram.messenger.SintroEdits.capture(currentAccount, editingMessages);
            for (int b = 0, size = editingMessages.size(); b < size; b++) {
                TLRPC.TL_messages_messages messagesRes""")
after(launch, r'protected void onCreate\(Bundle savedInstanceState\) \{', '\n        com.sintrogram.messenger.SintroColors.shape();')
# bolder selected-tab pill in the bottom bar
sub(TG + 'ui/Components/glass/GlassTabView.java', 'Theme.multAlpha(colorSelected, 0.09f * alpha)', 'Theme.multAlpha(colorSelected, com.sintrogram.messenger.SintroColors.tabAlpha(0.09f) * alpha)')
sub(TG + 'ui/MainTabsLayout.java', 'Theme.multAlpha(Theme.getColor(Theme.key_glass_tabSelected, resourcesProvider), 0.09f)', 'Theme.multAlpha(Theme.getColor(Theme.key_glass_tabSelected, resourcesProvider), com.sintrogram.messenger.SintroColors.tabAlpha(0.09f))')
print('patched')
