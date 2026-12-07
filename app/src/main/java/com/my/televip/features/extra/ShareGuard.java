package com.my.televip.features.extra;

import android.app.Activity;
import android.content.Context;
import android.view.ContextThemeWrapper;

import com.my.televip.Configs.ConfigManager;
import com.my.televip.Configs.ConfigPreferences;
import com.my.televip.language.Keys;
import com.my.televip.language.Translator;
import com.my.televip.logging.Logger;
import com.my.televip.obfuscate.Obfuscate;
import com.my.televip.utils.Utils;
import com.my.televip.virtuals.messenger.UserConfig;

import java.lang.reflect.Member;
import java.lang.reflect.Method;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;

/**
 * Hooks the same send method as ConfirmSending. Asks before a contact card is shared, and warns once per group
 * that the account's public @username will be visible there.
 */
public class ShareGuard {

    private static boolean isEnable = false;
    private static volatile boolean bypass = false;
    private static final String SEEN = "SG_SEEN";

    public static void init() {
        try {
            if (isEnable) return;
            final Class<?> helper = XposedHelpers.findClassIfExists(Obfuscate.getClassName("org.telegram.messenger.SendMessagesHelper"), Utils.classLoader);
            final Class<?> paramsClass = XposedHelpers.findClassIfExists(Obfuscate.getClassName("org.telegram.messenger.SendMessagesHelper$SendMessageParams"), Utils.classLoader);
            if (helper == null || paramsClass == null) return;
            Method target = null;
            for (Method m : helper.getDeclaredMethods()) {
                if (m.getName().equals(Obfuscate.getMethodName("SendMessagesHelper", "sendMessage"))
                        && m.getParameterTypes().length == 1 && m.getParameterTypes()[0] == paramsClass) {
                    target = m;
                    break;
                }
            }
            if (target == null) return;
            isEnable = true;
            XposedBridge.hookMethod(target, new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (bypass) return;
                    try {
                        if (ConfigManager.shareGuard == null || !ConfigManager.shareGuard.isEnable()) return;
                        Object p = param.args[0];
                        if (p == null) return;
                        final Activity act = Utils.getCurrentActivity();
                        if (act == null || act.isFinishing()) return;

                        Object user = field(p, "user");
                        if (user != null) {
                            String name = str(user, "first_name") + " " + str(user, "last_name");
                            String phone = str(user, "phone");
                            ask(act, param, Translator.get(Keys.SGContactTitle),
                                    Translator.get(Keys.SGContactMsg, name.trim(), phone.isEmpty() ? "—" : "+" + phone.replace("+", "")));
                            return;
                        }
                        Object peer = field(p, "peer");
                        if (peer instanceof Long && (Long) peer < 0 && ownUsername().length() > 0) {
                            String seen = ConfigPreferences.getString(SEEN);
                            String id = "," + peer + ",";
                            if (seen != null && seen.contains(id)) return;
                            ConfigPreferences.putString(SEEN, (seen == null ? "" : seen) + id);
                            ask(act, param, Translator.get(Keys.SGUserTitle), Translator.get(Keys.SGUserMsg, ownUsername()));
                        }
                    } catch (Throwable t) {
                        Logger.e(t);
                    }
                }
            });
        } catch (Throwable t) {
            Logger.e(t);
        }
    }

    private static Object field(Object o, String f) {
        try { return XposedHelpers.getObjectField(o, f); } catch (Throwable t) { return null; }
    }

    private static String str(Object o, String f) {
        Object v = field(o, f);
        return v instanceof String ? (String) v : "";
    }

    private static String ownUsername() {
        try {
            Object raw = UserConfig.getUserConfig().getCurrentUser().getUser();
            return raw == null ? "" : str(raw, "username");
        } catch (Throwable t) {
            return "";
        }
    }

    private static void ask(final Activity act, final XC_MethodHook.MethodHookParam param, final String title, final String msg) {
        param.setResult(null);
        final Member method = param.method;
        final Object thiz = param.thisObject;
        final Object[] args = param.args.clone();
        act.runOnUiThread(() -> {
            try {
                boolean light = com.my.televip.virtuals.ActionBar.Theme.isLight();
                Context themed = new ContextThemeWrapper(act,
                        light ? android.R.style.Theme_DeviceDefault_Light_Dialog_Alert : android.R.style.Theme_DeviceDefault_Dialog_Alert);
                new android.app.AlertDialog.Builder(themed)
                        .setTitle(title)
                        .setMessage(msg)
                        .setNegativeButton(Translator.get(Keys.Cancel), null)
                        .setPositiveButton(Translator.get(Keys.Send), (d, w) -> {
                            bypass = true;
                            try {
                                XposedBridge.invokeOriginalMethod(method, thiz, args);
                            } catch (Throwable t) {
                                Logger.e(t);
                            } finally {
                                bypass = false;
                            }
                        })
                        .show();
            } catch (Throwable t) {
                Logger.e(t);
            }
        });
    }
}
