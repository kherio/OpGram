package com.my.televip.settings.ui;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;

import com.my.televip.Configs.ConfigItem;
import com.my.televip.Configs.ConfigManager;
import com.my.televip.Audio;
import com.my.televip.language.Keys;
import com.my.televip.language.Translator;
import com.my.televip.logging.Logger;
import com.my.televip.settings.controller.SettingsController;
import com.my.televip.ui.ThemeColors;
import com.my.televip.utils.DialogUtils;
import com.my.televip.utils.Utils;
import com.my.televip.virtuals.androidx.ViewHolder;
import com.my.televip.virtuals.messenger.browser.Browser;
import com.my.televip.ui.Cells.ExpandableTextCheckCell;
import com.my.televip.virtuals.ui.Cells.HeaderCell;
import com.my.televip.virtuals.ui.Cells.TextCheckCell;
import com.my.televip.ui.Cells.TextInfoCell;
import com.my.televip.virtuals.ui.Cells.TextSettingsCell;

import de.robv.android.xposed.XposedHelpers;

public class SettingsAdapter {

    private static boolean isLongText = false;
    private static final java.util.Set<String> OPEN = new java.util.HashSet<>();
    private static final java.util.WeakHashMap<View, View.OnLayoutChangeListener> SEP_LISTENERS = new java.util.WeakHashMap<>();
    private static final String[] LOCK_KEYS = {Keys.LockImmediate, Keys.Lock30s, Keys.Lock1m, Keys.Lock5m};

    private static final String[] ACCENT_KEYS = {Keys.AccentDefault, Keys.AccentBlue, Keys.AccentGreen,
            Keys.AccentOrange, Keys.AccentPink, Keys.AccentPurple, Keys.AccentCyan};

    /** Recolours the title text of a header cell with the chosen accent (no-op for "default"). */
    private static void tintAccent(View v) {
        int accent = ThemeColors.ACCENTS[ThemeColors.getAccentIndex()];
        if (accent == 0 || v == null) return;
        try {
            if (v instanceof TextView) { ((TextView) v).setTextColor(accent); return; }
            if (v instanceof android.view.ViewGroup) {
                android.view.ViewGroup g = (android.view.ViewGroup) v;
                for (int i = 0; i < g.getChildCount(); i++) {
                    View c = g.getChildAt(i);
                    if (c instanceof TextView) ((TextView) c).setTextColor(accent);
                    else XposedHelpers.callMethod(c, "setTextColor", accent);
                }
            }
        } catch (Throwable ignored) { }
    }

    public static int getRow(int position) { return ConfigManager.getItems().get(position).getType(); }

    public static int getRowCount() {
        return ConfigManager.getItems().size();
    }

    public static void onBindViewHolder(Object holder, SettingsController settingsController, int position, int viewType) {
        try {
            ConfigItem item = ConfigManager.getItems().get(position);

            switch (viewType) {
                case ConfigItem.HEADER:
                    HeaderCellHolder headerCell = new HeaderCellHolder(holder);
                    String hkey = item.getKey();
                    String arrow = "";
                    headerCell.cell.setText(Translator.get(hkey) + arrow);
                    tintAccent(headerCell.cell.getView());
                    if (ConfigManager.getSearchQuery().isEmpty()) {
                        headerCell.cell.getView().setOnClickListener(null);
                        if (ConfigManager.isResettable(hkey)) {
                            headerCell.cell.getView().setOnLongClickListener(v -> {
                                confirmReset(settingsController, hkey);
                                return true;
                            });
                        } else {
                            headerCell.cell.getView().setOnLongClickListener(null);
                        }
                    }
                    break;

                case ConfigItem.SWITCH:
                    TextCheckCellHolder textCheck = new TextCheckCellHolder(holder);
                    String subtitle = buildSubtitle(item);
                    String title = Translator.get(item.getKey());
                    if (ConfigManager.isFavorite(item.getKey())) title = "\u2605 " + title;
                    boolean open = OPEN.contains(item.getKey());
                    if (subtitle != null) {
                        title = title + (open ? "  \u25BE" : "  \u203A");
                        if (!open) subtitle = null;
                    }
                    if (subtitle != null) {
                        textCheck.cell.setTextAndValueAndCheck(title, subtitle, item.isEnable(), true, false);
                    } else {
                        textCheck.cell.setTextAndCheck(title, item.isEnable(), false);
                    }
                    textCheck.cell.getTextView().setLines(0);
                    textCheck.cell.getTextView().setMaxLines(0);
                    textCheck.cell.getTextView().setSingleLine(false);
                    textCheck.cell.getTextView().setEllipsize(null);
                    break;
                case ConfigItem.EXPANDABLE_SWITCH:
                    ExpandableTextCheckCellHolder expandableTextCheck = new ExpandableTextCheckCellHolder(holder);
                    expandableTextCheck.cell.addChildren(item);

                    break;
                case ConfigItem.TEXT:
                    TextSettingsCellHolder settingsCell = new TextSettingsCellHolder(holder);
                    try {
                        android.widget.TextView ctv = settingsCell.cell.getTextView();
                        ctv.setTextSize(16f);
                        ctv.setSingleLine(true);
                        ctv.setTypeface(null, android.graphics.Typeface.NORMAL);
                    } catch (Throwable ignored) {}
                    if (ConfigManager.isHomeTip(item)) {
                        settingsCell.cell.setTextAndValue(ConfigManager.homeTipText(item), "\u203A", false, false);
                        settingsCell.cell.getTextView().setTextColor(ThemeColors.getTextColor());
                    } else if (ConfigManager.isGroupLabel(item)) {
                        settingsCell.cell.setTextAndValue(Translator.get(item.getKey()).toUpperCase(), "", false, false);
                        settingsCell.cell.getTextView().setTextColor(ThemeColors.getTextGrayColor());
                        settingsCell.cell.getTextView().setTextSize(12f);
                    } else if (ConfigManager.isSectionRow(item)) {
                        String sum = ConfigManager.sectionSummary(item.getKey());
                        settingsCell.cell.setTextAndValue(sectionIcon(item.getKey()) + "  " + Translator.get(item.getKey()),
                                (sum.isEmpty() ? "" : sum + "   ") + "\u203A", false, false);
                        settingsCell.cell.getTextView().setTextColor(ThemeColors.getTextColor());
                    } else if (item.getKey().equals(Keys.Calendar)) {
                        String value = null;
                        switch (item.getCustomCalendar()) {
                            case 0:
                                value = Translator.get(Keys.Gregorian);
                                break;
                            case 1:
                                value = Translator.get(Keys.Hijri);
                                break;
                            case 2:
                                value = Translator.get(Keys.Persian);
                                break;
                        }
                        settingsCell.cell.setTextAndValue(Translator.get(item.getKey()), value, false, false);
                    } else if (item.getKey().equals(Keys.AppLockTimeout)) {
                        settingsCell.cell.setTextAndValue(Translator.get(item.getKey()),
                                Translator.get(LOCK_KEYS[Math.max(0, Math.min(item.getCustomCalendar(), LOCK_KEYS.length - 1))]), false, false);
                    } else if (item.getKey().equals(Keys.SettingsTheme)) {
                        settingsCell.cell.setTextAndValue(Translator.get(item.getKey()),
                                Translator.get(item.getCustomCalendar() == 1 ? Keys.ThemeAmoled : Keys.ThemeFollow), false, false);
                    } else if (item.getKey().equals(Keys.SettingsAccent)) {
                        settingsCell.cell.setTextAndValue(Translator.get(item.getKey()),
                                Translator.get(ACCENT_KEYS[Math.max(0, Math.min(item.getCustomCalendar(), ACCENT_KEYS.length - 1))]), false, false);
                    } else {
                        settingsCell.cell.setText(Translator.get(item.getKey()), false);
                        settingsCell.cell.getTextView().setTextColor(ThemeColors.getTextBlueColor());
                    }
                    break;
                case ConfigItem.DIVIDER:
                    ShadowSectionCellHolder shadowSectionCell = new ShadowSectionCellHolder(holder);
                    shadowSectionCell.cell.setBackgroundColor((ThemeColors.getBackgroundGrayColor()));
                    break;
                case ConfigItem.INFO:
                    TextInfoCellHolder textInfoCell = new TextInfoCellHolder(holder);
                    TextView textView = textInfoCell.text.getTextView();
                    textView.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
                    if (ConfigManager.isHomeTitle(item) || ConfigManager.isHomeHero(item)) {
                        boolean isTitle = ConfigManager.isHomeTitle(item);
                        textView.setGravity(android.view.Gravity.START);
                        textView.setText(isTitle ? ConfigManager.homeTitleText() : ConfigManager.homeHeroText());
                        textView.setOnClickListener(null);
                        if (isTitle) styleTwoLines(textView, 30f, 13f, ThemeColors.getTextColor(), ThemeColors.getTextGrayColor());
                        else styleTwoLines(textView, 17f, 12f, 0xFFFFFFFF, 0xDDFFFFFF);
                    } else if (!item.getKey().equals(Keys.OfflineVisibilityInfo)) {
                        textView.setMaxLines(Integer.MAX_VALUE);
                        textView.setEllipsize(null);
                        textView.setText(Translator.get(item.getKey()));
                        textView.setOnClickListener(null);
                    }
                    if (item.getKey().equals(Keys.OfflineVisibilityInfo)) {
                        textView.setMaxLines(2);
                        textView.setEllipsize(TextUtils.TruncateAt.END);
                        textView.setText(Translator.get(Keys.OfflineVisibilityInfo));
                        if (textView.getMaxLines() == 2) {
                            isLongText = false;
                        }
                        textView.setOnClickListener(v -> {
                            if (!isLongText) {
                                textView.setMaxLines(Integer.MAX_VALUE);
                                textView.setEllipsize(null);
                                isLongText = true;
                            } else {
                                textView.setMaxLines(2);
                                textView.setEllipsize(TextUtils.TruncateAt.END);
                                textView.setText(Translator.get(Keys.OfflineVisibilityInfo));
                                isLongText = false;
                            }
                        });
                    }
                    break;
            }
            // The header cell IS the row view: the generic listeners below would overwrite the
            // collapse / reset listeners set above (headers then ignored taps and long-press
            // played the original TeleVip audio easter egg).
            if (viewType == ConfigItem.HEADER) {
                spacing(new ViewHolder(holder).getItemView(), 12, 2);
                return;
            }

            ViewHolder viewHolder = new ViewHolder(holder);
            if (viewType == ConfigItem.INFO && !ConfigManager.isHomeTitle(item) && !ConfigManager.isHomeHero(item)) {
                viewHolder.getItemView().setBackground(null);
            }
            if (viewType == ConfigItem.INFO && ConfigManager.isHomeTitle(item)) {
                viewHolder.getItemView().setBackground(null);
                spacing(viewHolder.getItemView(), 6, 4);
                return;
            }
            if (viewType == ConfigItem.INFO && ConfigManager.isHomeHero(item)) {
                heroBackground(viewHolder.getItemView(), ConfigManager.homeLevel());
                spacing(viewHolder.getItemView(), 4, 6);
                return;
            }
            if (viewType == ConfigItem.TEXT && ConfigManager.isGroupLabel(item)) {
                viewHolder.getItemView().setBackground(null);
                spacing(viewHolder.getItemView(), 14, 2);
                return;
            }
            if (viewType != ConfigItem.DIVIDER && viewType != ConfigItem.INFO) {
                pillBackground(viewHolder.getItemView(), 0);
                spacing(viewHolder.getItemView(), 0, 6);
            } else if (viewType == ConfigItem.DIVIDER) {
                spacing(viewHolder.getItemView(), 0, 0);
            }

            final float[] lastTouchX = new float[]{0f};
            if (viewType == ConfigItem.SWITCH) {
                final View iv = viewHolder.getItemView();
                iv.setOnTouchListener((tv, ev) -> { lastTouchX[0] = ev.getX(); return false; });
                if (buildSubtitle(item) != null && iv instanceof android.view.ViewGroup) {
                    final android.view.ViewGroup vg = (android.view.ViewGroup) iv;
                    final android.graphics.drawable.ColorDrawable sep = new android.graphics.drawable.ColorDrawable(
                            ThemeColors.isAmoled() ? 0x33FFFFFF : 0x26808890);
                    vg.getOverlay().clear();
                    vg.getOverlay().add(sep);
                    final float dn = iv.getResources().getDisplayMetrics().density;
                    View.OnLayoutChangeListener prev = SEP_LISTENERS.remove(iv);
                    if (prev != null) iv.removeOnLayoutChangeListener(prev);
                    View.OnLayoutChangeListener lcl = (vw, l, t, r, b, ol, ot, or2, ob) -> {
                        int x = (r - l) - Math.round(76 * dn);
                        int pad = Math.round(14 * dn);
                        sep.setBounds(x, pad, x + Math.max(1, Math.round(dn)), (b - t) - pad);
                    };
                    SEP_LISTENERS.put(iv, lcl);
                    iv.addOnLayoutChangeListener(lcl);
                    int w = iv.getWidth(), h = iv.getHeight();
                    if (w > 0 && h > 0) {
                        int x = w - Math.round(76 * dn); int pad = Math.round(14 * dn);
                        sep.setBounds(x, pad, x + Math.max(1, Math.round(dn)), h - pad);
                    }
                }
            }
            viewHolder.getItemView().setOnLongClickListener(v -> {
                if (viewType == ConfigItem.SWITCH) {
                    boolean now = ConfigManager.toggleFavorite(item.getKey());
                    android.widget.Toast.makeText(settingsController.getContext(),
                            Translator.get(now ? Keys.FavoriteAdded : Keys.FavoriteRemoved),
                            android.widget.Toast.LENGTH_SHORT).show();
                    settingsController.refreshList();
                    return true;
                }
                return true;
            });

            viewHolder.getItemView().setOnClickListener(v -> {

                if (viewType == ConfigItem.SWITCH) {
                    if (buildSubtitle(item) != null && lastTouchX[0] < v.getWidth() - Math.round(76 * v.getResources().getDisplayMetrics().density)) {
                        if (!OPEN.remove(item.getKey())) OPEN.add(item.getKey());
                        settingsController.refreshList();
                        return;
                    }
                    TextCheckCellHolder textCheck = new TextCheckCellHolder(holder);
                    boolean checked = !textCheck.cell.isChecked();
                    textCheck.cell.setChecked(checked);
                    item.setEnable(checked);
                    item.run();
                    if (Keys.CompactMode.equals(item.getKey())) {
                        ConfigManager.rebuildView();
                        settingsController.refreshList();
                        return;
                    }
                    if (item.isRestartRequired() && !ConfigManager.isRestartPending()) {
                        ConfigManager.setRestartPending(true);
                        settingsController.refreshList();
                    }
                } else if (viewType == ConfigItem.TEXT && ConfigManager.isHomeTip(item)) {
                    ConfigManager.selectSection(Keys.SecuritySettings);
                    settingsController.refreshList();
                    scrollTop(settingsController);
                } else if (viewType == ConfigItem.TEXT && (ConfigManager.isHomeTitle(item) || ConfigManager.isHomeHero(item) || ConfigManager.isGroupLabel(item))) {
                    // not clickable
                } else if (viewType == ConfigItem.TEXT && ConfigManager.isSectionRow(item)) {
                    ConfigManager.selectSection(item.getKey());
                    settingsController.refreshList();
                    scrollTop(settingsController);
                } else if (viewType == ConfigItem.TEXT) {
                    switch (item.getKey()) {
                        case Keys.RestartPendingBanner:
                            restartTelegram(settingsController);
                            break;
                        case Keys.DeveloperChannel:
                            settingsController.hide();
                            Browser.openUrl(settingsController.getContext(), com.my.televip.Branding.RELEASES_URL);
                            break;
                        case Keys.RestartApp:
                            restartTelegram(settingsController);
                            break;
                        case Keys.ExportSettings:
                            BackupActions.exportSettings((Activity) settingsController.getContext());
                            break;
                        case Keys.ImportSettings:
                            BackupActions.importSettings((Activity) settingsController.getContext());
                            break;
                        case Keys.PrivacyExposure:
                            com.my.televip.features.extra.PrivacyExposure.show((Activity) settingsController.getContext());
                            break;
                        case Keys.PrivacyHarden:
                            com.my.televip.features.extra.PrivacyGuard.show((Activity) settingsController.getContext());
                            break;
                        case Keys.SessionsReview:
                            com.my.televip.features.extra.SessionsReview.show((Activity) settingsController.getContext());
                            break;
                        case Keys.Compatibility:
                            com.my.televip.features.extra.Compat.show((Activity) settingsController.getContext());
                            break;
                        case Keys.CheckForUpdates:
                            com.my.televip.features.extra.Updater.checkAsync(true);
                            break;
                        case Keys.ViewEditsHistory:
                            EditsViewer.show((Activity) settingsController.getContext());
                            break;
                        case Keys.QuickReplies:
                            com.my.televip.features.extra.QuickReplies.show((Activity) settingsController.getContext());
                            break;
                        case Keys.ClearEditsHistory:
                            BackupActions.clearEditsHistory((Activity) settingsController.getContext());
                            break;
                        case Keys.AppLockTimeout: {
                            String[] names = new String[LOCK_KEYS.length];
                            for (int i = 0; i < names.length; i++) names[i] = Translator.get(LOCK_KEYS[i]);
                            Dialog d = DialogUtils.createSingleChoiceDialog((Activity) settingsController.getContext(),
                                    names, Translator.get(Keys.AppLockTimeout), item.getCustomCalendar(), (dialog, which) -> {
                                        item.setCustomCalendar(which);
                                        settingsController.refreshList();
                                    });
                            d.show();
                            break;
                        }
                        case Keys.SettingsTheme: {
                            Dialog d = DialogUtils.createSingleChoiceDialog((Activity) settingsController.getContext(),
                                    new String[]{Translator.get(Keys.ThemeFollow), Translator.get(Keys.ThemeAmoled)},
                                    Translator.get(Keys.SettingsTheme), item.getCustomCalendar(), (dialog, which) -> {
                                        item.setCustomCalendar(which);
                                        settingsController.settingsActivity.applyTheme();
                                        settingsController.refreshList();
                                    });
                            d.show();
                            break;
                        }
                        case Keys.SettingsAccent: {
                            String[] names = new String[ACCENT_KEYS.length];
                            for (int i = 0; i < names.length; i++) names[i] = Translator.get(ACCENT_KEYS[i]);
                            Dialog d = DialogUtils.createSingleChoiceDialog((Activity) settingsController.getContext(),
                                    names, Translator.get(Keys.SettingsAccent), item.getCustomCalendar(), (dialog, which) -> {
                                        item.setCustomCalendar(which);
                                        settingsController.settingsActivity.applyTheme();
                                        settingsController.refreshList();
                                    });
                            d.show();
                            break;
                        }
                        case Keys.Calendar:
                            Dialog dlg = DialogUtils.createSingleChoiceDialog((Activity) settingsController.getContext(), new String[]{
                                            Translator.get(Keys.Gregorian), Translator.get(Keys.Hijri), Translator.get(Keys.Persian)},
                                    Translator.get(Keys.Calendar), item.getCustomCalendar(), (dialog, which) -> {
                                        item.setCustomCalendar(which);
                                        item.run();
                                        if (settingsController.settingsActivity.listView.getAdapter() != null) {
                                            settingsController.settingsActivity.listView.getAdapter().notifyItemChanged(position);
                                        }
                                    });
                            dlg.show();
                            break;
                    }
                }
            });

        } catch (Throwable t){
            Logger.e(t);
        }

    }

    /** Gap between pills as plain margins (the list's RecyclerView class may be renamed, so no ItemDecoration). */
    /** First line big, the rest small and muted (the cell's TextView becomes multi-line). */
    private static void styleTwoLines(android.widget.TextView tv, float bigSp, float smallSp, int bigColor, int smallColor) {
        try {
            CharSequence t = tv.getText();
            String str = t == null ? "" : t.toString();
            int nl = str.indexOf('\n');
            tv.setSingleLine(false);
            tv.setMaxLines(4);
            tv.setEllipsize(null);
            android.text.SpannableString sp = new android.text.SpannableString(str);
            float dn = tv.getResources().getDisplayMetrics().scaledDensity;
            int end = nl < 0 ? str.length() : nl;
            sp.setSpan(new android.text.style.AbsoluteSizeSpan((int) (bigSp * dn)), 0, end, 0);
            sp.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD), 0, end, 0);
            sp.setSpan(new android.text.style.ForegroundColorSpan(bigColor), 0, end, 0);
            if (nl >= 0 && nl + 1 < str.length()) {
                sp.setSpan(new android.text.style.AbsoluteSizeSpan((int) (smallSp * dn)), nl + 1, str.length(), 0);
                sp.setSpan(new android.text.style.ForegroundColorSpan(smallColor), nl + 1, str.length(), 0);
            }
            tv.setText(sp);
        } catch (Throwable ignored) {
        }
    }

    private static void heroBackground(View v, int level) {
        try {
            int a = level == 0 ? 0xFF2B8A3E : level == 1 ? 0xFFE8890C : 0xFFE03131;
            int b = level == 0 ? 0xFF12B886 : level == 1 ? 0xFFF59F00 : 0xFFF76707;
            android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable(
                    android.graphics.drawable.GradientDrawable.Orientation.TL_BR, new int[]{a, b});
            g.setCornerRadius(22 * v.getResources().getDisplayMetrics().density);
            v.setBackground(g);
            v.setClipToOutline(false);
        } catch (Throwable ignored) {
        }
    }

    private static void spacing(View v, int topDp, int bottomDp) {
        try {
            android.view.ViewGroup.LayoutParams lp = v.getLayoutParams();
            if (lp instanceof android.view.ViewGroup.MarginLayoutParams) {
                float dn = v.getResources().getDisplayMetrics().density;
                android.view.ViewGroup.MarginLayoutParams m = (android.view.ViewGroup.MarginLayoutParams) lp;
                m.topMargin = Math.round(topDp * dn);
                m.bottomMargin = Math.round(bottomDp * dn);
                v.setLayoutParams(m);
            }
        } catch (Throwable ignored) {
        }
    }

    /** Each option is its own rounded pill; pos 1/2/3 = first/middle/last row of a grouped block (thin separator). */
    private static void pillBackground(final View v, int pos) {
        try {
            final float dn = v.getResources().getDisplayMetrics().density;
            final float r = 18 * dn;
            final float top = (pos == 0 || pos == 1) ? r : 0;
            final float bottom = (pos == 0 || pos == 3) ? r : 0;
            final float[] radii = {top, top, top, top, bottom, bottom, bottom, bottom};
            android.graphics.drawable.GradientDrawable fill = new android.graphics.drawable.GradientDrawable();
            fill.setColor(ThemeColors.getBackgroundWhiteOrBlueColor());
            fill.setCornerRadii(radii);
            android.graphics.drawable.Drawable content = fill;
            if (pos == 1 || pos == 2) {
                android.graphics.drawable.GradientDrawable line = new android.graphics.drawable.GradientDrawable();
                line.setColor(ThemeColors.isAmoled() ? 0x33FFFFFF : 0x26808890);
                android.graphics.drawable.LayerDrawable ld = new android.graphics.drawable.LayerDrawable(
                        new android.graphics.drawable.Drawable[]{fill, line});
                ld.setLayerGravity(1, android.view.Gravity.BOTTOM);
                ld.setLayerHeight(1, Math.max(1, Math.round(dn)));
                ld.setLayerInset(1, Math.round(16 * dn), 0, Math.round(16 * dn), 0);
                content = ld;
            }
            android.graphics.drawable.GradientDrawable mask = new android.graphics.drawable.GradientDrawable();
            mask.setColor(0xFFFFFFFF);
            mask.setCornerRadii(radii);
            v.setBackground(new android.graphics.drawable.RippleDrawable(
                    android.content.res.ColorStateList.valueOf(0x22808890), content, mask));
            v.setOutlineProvider(new android.view.ViewOutlineProvider() {
                @Override
                public void getOutline(View view, android.graphics.Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), r);
                }
            });
            v.setClipToOutline(pos == 0);
        } catch (Throwable ignored) {
        }
    }

    private static String sectionIcon(String key) {
        switch (key) {
            case Keys.Favorites: return "\u2B50";
            case Keys.GhostModeSettings: return "\uD83D\uDC41";
            case Keys.StoriesSettings: return "\u25D4";
            case Keys.MessagesSettings: return "\uD83D\uDCAC";
            case Keys.SecuritySettings: return "\uD83D\uDD12";
            case Keys.ConnectionsSettings: return "\uD83C\uDF10";
            case Keys.MediaSettings: return "\uD83D\uDDBC";
            case Keys.UiSettings: return "\uD83C\uDFA8";
            case Keys.BackupSettings: return "\uD83E\uDDF0";
            default: return "\u2726";
        }
    }

    private static void scrollTop(SettingsController c) {
        try {
            View rv = c.settingsActivity.listView.getRecyclerListView();
            if (rv instanceof androidx.recyclerview.widget.RecyclerView) {
                ((androidx.recyclerview.widget.RecyclerView) rv).scrollToPosition(0);
            }
        } catch (Throwable ignored) {}
    }

    /** Subtitle under a switch: description, example value and/or "restart required". */
    private static String buildSubtitle(ConfigItem item) {
        StringBuilder sb = new StringBuilder();
        boolean compact = ConfigManager.isCompact();
        String desc = compact ? null : Translator.getOrNull(item.getKey() + "Desc");
        if (desc != null) sb.append(desc);
        if (item.getValue() != null && !compact) {
            if (sb.length() > 0) sb.append("\n");
            sb.append(item.getValue());
        }
        if (item.isRestartRequired() && !compact) {
            if (sb.length() > 0) sb.append("\n");
            sb.append("\u21BB ").append(Translator.get(Keys.RestartRequired));
        }
        return sb.length() == 0 ? null : sb.toString();
    }

    private static void restartTelegram(SettingsController settingsController) {
        Intent intent = settingsController.getContext()
                .getPackageManager()
                .getLaunchIntentForPackage(Utils.pkgName);

        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            settingsController.getContext().startActivity(intent);
        }

        ((Activity) settingsController.getContext()).finishAffinity();
        android.os.Process.killProcess(android.os.Process.myPid());
    }

    private static void confirmReset(SettingsController settingsController, String headerKey) {
        try {
            final Activity activity = (Activity) settingsController.getContext();
            new android.app.AlertDialog.Builder(activity)
                    .setTitle(Translator.get(Keys.ResetSection))
                    .setMessage(Translator.get(Keys.ResetSectionConfirm, Translator.get(headerKey)))
                    .setPositiveButton(Translator.get(Keys.Reset), (d, w) -> {
                        ConfigManager.resetSection(headerKey);
                        android.widget.Toast.makeText(activity, Translator.get(Keys.ResetDone),
                                android.widget.Toast.LENGTH_SHORT).show();
                        settingsController.refreshList();
                    })
                    .setNegativeButton(Translator.get(Keys.Cancel), null)
                    .show();
        } catch (Throwable t) {
            Logger.e(t);
        }
    }

    public static class HeaderCellHolder {
        HeaderCell cell;

        public HeaderCellHolder(Object obj) {
            cell = new HeaderCell(XposedHelpers.getObjectField(obj, "headerCell"));
        }
    }

    public static class TextCheckCellHolder {
        TextCheckCell cell;

        public TextCheckCellHolder(Object obj) {
            cell = new TextCheckCell(XposedHelpers.getObjectField(obj, "textCheckCell"));
        }
    }
    public static class ExpandableTextCheckCellHolder {
        ExpandableTextCheckCell cell;

        public ExpandableTextCheckCellHolder(Object obj) {
            cell = (ExpandableTextCheckCell) XposedHelpers.getObjectField(obj, "expandableTextCheckCell");
        }
    }

    public static class TextSettingsCellHolder {
        TextSettingsCell cell;

        public TextSettingsCellHolder(Object obj) {
            cell = new TextSettingsCell(XposedHelpers.getObjectField(obj, "textSettingsCell"));
        }
    }

    public static class ShadowSectionCellHolder {
        View cell;

        public ShadowSectionCellHolder(Object obj) {
            cell = (View) XposedHelpers.getObjectField(obj, "view");
        }
    }

    public static class TextInfoCellHolder {
        TextInfoCell text;

        public TextInfoCellHolder(Object obj) {
            text = (TextInfoCell) XposedHelpers.getObjectField(obj, "view");
        }
    }

    public static void playAudio(Context context) {
        if (Audio.playing) {
            Audio.stop();
        } else {
            Audio.start();
            DialogUtils.showQuranAlert(context);
        }
    }

}
