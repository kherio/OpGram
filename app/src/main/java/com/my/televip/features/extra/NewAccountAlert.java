package com.my.televip.features.extra;

import android.app.Activity;
import android.widget.Toast;

import com.my.televip.Configs.ConfigManager;
import com.my.televip.Configs.ConfigPreferences;
import com.my.televip.language.Keys;
import com.my.televip.language.Translator;
import com.my.televip.logging.Logger;
import com.my.televip.utils.Utils;

/**
 * Telegram does not expose the creation date of an account, but user ids grow with time: a very high id suggests a
 * recently created account. Shown once per private chat. It is only a hint and says so.
 */
public class NewAccountAlert {

    private static final long RECENT_ID = 8_000_000_000L;
    private static final String SEEN = "NA_SEEN";

    public static void init() {
        // nothing to hook: ChatHook calls check() when a chat opens
    }

    public static void check(long dialogId) {
        try {
            if (ConfigManager.newAccountAlert == null || !ConfigManager.newAccountAlert.isEnable()) return;
            if (dialogId < RECENT_ID) return;
            String seen = ConfigPreferences.getString(SEEN);
            String id = "," + dialogId + ",";
            if (seen != null && seen.contains(id)) return;
            ConfigPreferences.putString(SEEN, (seen == null ? "" : seen) + id);
            final Activity a = Utils.getCurrentActivity();
            if (a != null) a.runOnUiThread(() -> Toast.makeText(a, Translator.get(Keys.NAMessage), Toast.LENGTH_LONG).show());
        } catch (Throwable t) {
            Logger.e(t);
        }
    }
}
