package com.my.televip.features.extra;

import android.app.Activity;
import android.content.Context;
import android.view.ContextThemeWrapper;
import android.widget.Toast;

import com.my.televip.Configs.ConfigManager;
import com.my.televip.Configs.ConfigPreferences;
import com.my.televip.language.Keys;
import com.my.televip.language.Translator;
import com.my.televip.logging.Logger;
import com.my.televip.utils.Utils;

import java.util.ArrayList;
import java.util.List;

import de.robv.android.xposed.XposedHelpers;

/**
 * Hardens the account's Telegram privacy rules (phone, "find me by number", last seen, groups, forwards...)
 * and, optionally, watches them and restores them when something loosens them.
 * Levels: 0 = everybody, 1 = contacts, 2 = nobody. Only ever tightens.
 */
public class PrivacyGuard {

    // {TL key suffix, label key, target level}
    private static final Object[][] TARGETS = {
            {"PhoneNumber", Keys.PXPhone, 2},
            {"AddedByPhone", Keys.PXFindByPhone, 1},
            {"StatusTimestamp", Keys.PXSeen, 1},
            {"ChatInvite", Keys.PXGroups, 1},
            {"Forwards", Keys.PXForwards, 1},
            {"About", Keys.PXAbout, 1},
            {"Birthday", Keys.PXBirthday, 1},
            {"ProfilePhoto", Keys.PXPhoto, 1},
            {"PhoneCall", Keys.PXCalls, 1},
    };

    private static final String BASE = "PG_BASE";
    private static boolean watching = false;

    private static String levelName(int l) {
        return Translator.get(l == 0 ? Keys.PXAll : l == 1 ? Keys.PXContacts : Keys.PXNobody);
    }

    /** @return 0/1/2, or -1 when it could not be read. */
    static int read(String key) {
        try {
            Class<?> reqC = TgRequest.cls("org.telegram.tgnet.tl.TL_account$getPrivacy", "org.telegram.tgnet.TLRPC$TL_account_getPrivacy");
            Class<?> keyC = TgRequest.cls("org.telegram.tgnet.TLRPC$TL_inputPrivacyKey" + key);
            if (reqC == null || keyC == null) return -1;
            Object req = reqC.newInstance();
            XposedHelpers.setObjectField(req, "key", keyC.newInstance());
            Object[] r = TgRequest.call(req);
            if (r[0] == null) return -1;
            boolean all = false, contacts = false;
            for (Object rule : (List<?>) XposedHelpers.getObjectField(r[0], "rules")) {
                String n = rule.getClass().getSimpleName();
                if (n.contains("AllowAll")) all = true;
                else if (n.contains("AllowContacts")) contacts = true;
            }
            return all ? 0 : contacts ? 1 : 2;
        } catch (Throwable t) {
            Logger.e(t);
            return -1;
        }
    }

    /** Replaces the rule list of one key by a single rule of the given level (exceptions are dropped). */
    static boolean write(String key, int level) {
        try {
            Class<?> reqC = TgRequest.cls("org.telegram.tgnet.tl.TL_account$setPrivacy", "org.telegram.tgnet.TLRPC$TL_account_setPrivacy");
            Class<?> keyC = TgRequest.cls("org.telegram.tgnet.TLRPC$TL_inputPrivacyKey" + key);
            Class<?> ruleC = TgRequest.cls("org.telegram.tgnet.TLRPC$TL_inputPrivacyValue" + (level == 1 ? "AllowContacts" : level == 2 ? "DisallowAll" : "AllowAll"));
            if (reqC == null || keyC == null || ruleC == null) return false;
            Object req = reqC.newInstance();
            XposedHelpers.setObjectField(req, "key", keyC.newInstance());
            Object rules = XposedHelpers.getObjectField(req, "rules");
            if (rules == null) {
                rules = new ArrayList<Object>();
                XposedHelpers.setObjectField(req, "rules", rules);
            }
            ((List<Object>) rules).add(ruleC.newInstance());
            Object[] r = TgRequest.call(req);
            return r[0] != null && r[1] == null;
        } catch (Throwable t) {
            Logger.e(t);
            return false;
        }
    }

    // ---- one-tap hardening ----

    public static void show(final Activity activity) {
        new Thread(() -> {
            try {
                final StringBuilder plan = new StringBuilder();
                final List<Object[]> todo = new ArrayList<>();
                int unknown = 0;
                for (Object[] t : TARGETS) {
                    int cur = read((String) t[0]);
                    if (cur < 0) { unknown++; continue; }
                    if (cur > (Integer) t[2]) { /* already stricter */ continue; }
                    if (cur < (Integer) t[2]) {
                        todo.add(new Object[]{t[0], t[1], cur, t[2]});
                        plan.append("• ").append(Translator.get((String) t[1])).append(": ")
                                .append(levelName(cur)).append(" → ").append(levelName((Integer) t[2])).append('\n');
                    }
                }
                final String msg;
                if (unknown == TARGETS.length) msg = Translator.get(Keys.PXFailed);
                else if (todo.isEmpty()) msg = Translator.get(Keys.PHAlready);
                else msg = Translator.get(Keys.PHMessage, plan.toString());
                activity.runOnUiThread(() -> dialog(activity, msg, todo));
            } catch (Throwable t) {
                Logger.e(t);
            }
        }, "OpGram-harden").start();
    }

    private static void dialog(final Activity activity, String msg, final List<Object[]> todo) {
        try {
            boolean light = com.my.televip.virtuals.ActionBar.Theme.isLight();
            Context themed = new ContextThemeWrapper(activity,
                    light ? android.R.style.Theme_DeviceDefault_Light_Dialog_Alert : android.R.style.Theme_DeviceDefault_Dialog_Alert);
            android.app.AlertDialog.Builder b = new android.app.AlertDialog.Builder(themed)
                    .setTitle(Translator.get(Keys.PrivacyHarden))
                    .setMessage(msg);
            if (todo.isEmpty()) {
                b.setPositiveButton(Translator.get(Keys.Done), null);
            } else {
                b.setNegativeButton(Translator.get(Keys.Cancel), null);
                b.setPositiveButton(Translator.get(Keys.PHApply), (d, w) -> apply(activity, todo));
            }
            b.show();
        } catch (Throwable t) {
            Logger.e(t);
        }
    }

    private static void apply(final Activity activity, final List<Object[]> todo) {
        new Thread(() -> {
            int ok = 0;
            for (Object[] t : todo) {
                if (write((String) t[0], (Integer) t[3])) ok++;
            }
            saveBaseline();
            final String res = Translator.get(Keys.PHDone, ok, todo.size());
            activity.runOnUiThread(() -> Toast.makeText(activity, res, Toast.LENGTH_LONG).show());
        }, "OpGram-harden-apply").start();
    }

    // ---- watcher ----

    private static void saveBaseline() {
        StringBuilder sb = new StringBuilder();
        for (Object[] t : TARGETS) {
            int cur = read((String) t[0]);
            if (cur >= 0) sb.append(t[0]).append('=').append(cur).append(';');
        }
        ConfigPreferences.putString(BASE, sb.toString());
    }

    public static void watchInit() {
        if (watching) return;
        watching = true;
        Thread th = new Thread(() -> {
            try {
                Thread.sleep(60_000);
                while (true) {
                    if (ConfigManager.privacyWatch != null && ConfigManager.privacyWatch.isEnable()) check();
                    Thread.sleep(20 * 60_000L);
                }
            } catch (Throwable t) {
                Logger.e(t);
                watching = false;
            }
        }, "OpGram-privacy-watch");
        th.setDaemon(true);
        th.start();
    }

    private static void check() {
        try {
            String base = ConfigPreferences.getString(BASE);
            if (base == null || base.isEmpty()) { saveBaseline(); return; }
            List<String> fixed = new ArrayList<>();
            for (Object[] t : TARGETS) {
                String k = (String) t[0];
                int idx = base.indexOf(k + "=");
                if (idx < 0) continue;
                int want = base.charAt(idx + k.length() + 1) - '0';
                int cur = read(k);
                if (cur >= 0 && cur < want && write(k, want)) fixed.add(Translator.get((String) t[1]));
            }
            if (!fixed.isEmpty()) {
                final String msg = Translator.get(Keys.PWRestored, android.text.TextUtils.join(", ", fixed));
                final Activity a = Utils.getCurrentActivity();
                if (a != null) a.runOnUiThread(() -> Toast.makeText(a, msg, Toast.LENGTH_LONG).show());
            }
        } catch (Throwable t) {
            Logger.e(t);
        }
    }
}
