package com.my.televip.features.extra;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.ContextThemeWrapper;

import com.my.televip.Configs.ConfigManager;
import com.my.televip.language.Keys;
import com.my.televip.language.Translator;
import com.my.televip.logging.Logger;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;

/**
 * Asks before an external link opens when it looks risky: IP-logger domains, link shorteners, punycode lookalike
 * hosts, "user@host" tricks, raw IP hosts, and group invite links opened from outside Telegram.
 */
public class LinkGuard {

    private static boolean isEnable = false;
    private static final String OK = "opgram_link_ok";

    private static final Set<String> IPLOGGERS = new HashSet<>(Arrays.asList(
            "grabify.link", "iplogger.org", "iplogger.com", "iplogger.ru", "2no.co", "yip.su", "ipgrabber.ru",
            "ipgraber.ru", "iplis.ru", "02ip.ru", "ezstat.ru", "stopify.co", "leancoding.co", "blasze.com",
            "blasze.tk", "gyazo.nl", "joinmy.site", "curiouscat.club", "freegiftcards.co", "xn--iplogger-4ob.com"));
    private static final Set<String> SHORTENERS = new HashSet<>(Arrays.asList(
            "bit.ly", "tinyurl.com", "t.co", "goo.gl", "is.gd", "cutt.ly", "rb.gy", "shorturl.at", "ow.ly",
            "buff.ly", "tiny.cc", "s.id", "v.gd", "lnkd.in", "rebrand.ly", "t.ly"));

    public static void init() {
        try {
            if (isEnable) return;
            isEnable = true;
            XposedBridge.hookAllMethods(Activity.class, "startActivity", new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    try {
                        if (ConfigManager.linkGuard == null || !ConfigManager.linkGuard.isEnable()) return;
                        if (param.args.length == 0 || !(param.args[0] instanceof Intent) || !(param.thisObject instanceof Activity)) return;
                        final Intent intent = (Intent) param.args[0];
                        if (!Intent.ACTION_VIEW.equals(intent.getAction()) || intent.getBooleanExtra(OK, false)) return;
                        Uri data = intent.getData();
                        if (data == null) return;
                        final String reason = risk(data);
                        if (reason == null) return;
                        param.setResult(null);
                        final Activity act = (Activity) param.thisObject;
                        final String host = data.getHost() != null ? data.getHost() : data.toString();
                        act.runOnUiThread(() -> ask(act, intent, host, reason));
                    } catch (Throwable t) {
                        Logger.e(t);
                    }
                }
            });
        } catch (Throwable t) {
            Logger.e(t);
        }
    }

    /** @return a translated reason, or null when the link looks fine. */
    static String risk(Uri uri) {
        String scheme = uri.getScheme();
        if (scheme == null) return null;
        scheme = scheme.toLowerCase();
        String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase();
        if (scheme.equals("tg") && host.equals("join")) return Translator.get(Keys.LKJoin);
        if (!scheme.equals("http") && !scheme.equals("https")) return null;
        if (host.isEmpty()) return null;
        if (uri.getUserInfo() != null) return Translator.get(Keys.LKUserInfo);
        for (String h : IPLOGGERS) if (host.equals(h) || host.endsWith("." + h)) return Translator.get(Keys.LKLogger);
        if (host.contains("xn--")) return Translator.get(Keys.LKPuny);
        if (host.matches("\\d{1,3}(\\.\\d{1,3}){3}")) return Translator.get(Keys.LKRawIp);
        for (String h : SHORTENERS) if (host.equals(h)) return Translator.get(Keys.LKShort);
        if ((host.equals("t.me") || host.equals("telegram.me")) && uri.getPath() != null
                && (uri.getPath().startsWith("/+") || uri.getPath().startsWith("/joinchat"))) return Translator.get(Keys.LKJoin);
        return null;
    }

    private static void ask(final Activity act, final Intent intent, String host, String reason) {
        try {
            boolean light = com.my.televip.virtuals.ActionBar.Theme.isLight();
            Context themed = new ContextThemeWrapper(act,
                    light ? android.R.style.Theme_DeviceDefault_Light_Dialog_Alert : android.R.style.Theme_DeviceDefault_Dialog_Alert);
            new android.app.AlertDialog.Builder(themed)
                    .setTitle(Translator.get(Keys.LKTitle))
                    .setMessage(Translator.get(Keys.LKMessage, host, reason))
                    .setNegativeButton(Translator.get(Keys.Cancel), null)
                    .setPositiveButton(Translator.get(Keys.LKOpen), (d, w) -> {
                        intent.putExtra(OK, true);
                        act.startActivity(intent);
                    })
                    .show();
        } catch (Throwable t) {
            Logger.e(t);
        }
    }
}
