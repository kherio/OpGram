package com.my.televip.Configs;

import com.my.televip.Branding;
import com.my.televip.Clients.ClientManager;
import com.my.televip.Clients.Telegraph;
import com.my.televip.features.ui.DisableChannelSwipeBack;
import com.my.televip.features.ui.DisableNumberRounding;
import com.my.televip.features.ui.ExactLastSeen;
import com.my.televip.features.extra.ConfirmSending;
import com.my.televip.features.extra.UndoSend;
import com.my.televip.features.extra.VoicePlaybackSpeed;
import com.my.televip.features.extra.BatterySaver;
import com.my.televip.features.extra.AppLock;
import com.my.televip.features.extra.AntiTrack;
import com.my.televip.features.extra.LinkGuard;
import com.my.televip.features.extra.NewAccountAlert;
import com.my.televip.features.extra.PrivacyGuard;
import com.my.televip.features.extra.ShareGuard;
import com.my.televip.features.extra.LocationGuard;
import com.my.televip.features.extra.MediaCleaner;
import com.my.televip.features.extra.ChatLock;
import com.my.televip.features.extra.SecureScreen;
import com.my.televip.features.extra.TotalDelete;
import com.my.televip.features.extra.HideSponsoredMessages;
import com.my.televip.features.ui.DisableProfileSwipeBack;
import com.my.televip.features.stories.DisableStories;
import com.my.televip.features.connections.DownloadSpeed;
import com.my.televip.features.media.EnableSavingStories;
import com.my.televip.features.other.FixTLError;
import com.my.televip.features.ghostMode.GhostMode;
import com.my.televip.features.ghostMode.HidePhone;
import com.my.televip.features.ui.HidePinnedMessages;
import com.my.televip.features.ui.HideProxySponsor;
import com.my.televip.features.other.HideUpdateApp;
import com.my.televip.features.ui.HijriDate;
import com.my.televip.features.media.PreventMedia;
import com.my.televip.features.other.RemovesContentSaving;
import com.my.televip.features.messages.SaveEditsHistory;
import com.my.televip.features.media.SecretMediaSave;
import com.my.televip.features.other.TelePremium;
import com.my.televip.features.media.VoiceToMusicHook;
import com.my.televip.features.messages.MessageTimeModifier;
import com.my.televip.features.messages.ShowDeletedMessages;
import com.my.televip.features.otherFeatures.AlwaysSaveMedia;
import com.my.televip.features.otherFeatures.CopyNameHook;
import com.my.televip.features.otherFeatures.EditOnlineTextView;
import com.my.televip.features.otherFeatures.FeatureInitializer;
import com.my.televip.language.Keys;
import com.my.televip.language.Translator;
import com.my.televip.logging.Logger;

import java.util.ArrayList;
import java.util.List;


public class ConfigManager {
    

    private static final List<ConfigItem> items = new ArrayList<>();


    // GhostMode
    public static ConfigItem ghostModeSettings;
    public static ConfigItem hideSeenPrivateChat;
    public static ConfigItem hideSeenChannel;
    public static ConfigItem hideSeen;
    public static ConfigItem markReadAfterSend;
    public static ConfigItem hideTyping;
    public static ConfigItem hideStoryView;
    public static ConfigItem hidePhone;
    public static ConfigItem hideOnline;
    public static ConfigItem onlineInfo;

    public static ConfigItem shadows;

    // Stories
    public static ConfigItem stories;
    public static ConfigItem disableStories;

    // Messages
    public static ConfigItem messages;
    public static ConfigItem showDeletedMessages;
    public static ConfigItem showMessageId;
    public static ConfigItem saveEditsHistory;

    // Connections
    public static ConfigItem connections;
    public static ConfigItem downloadSpeed;

    // Media
    public static ConfigItem media;
    public static ConfigItem secretMediaSave;
    public static ConfigItem preventMedia;
    public static ConfigItem enableSavingStories;
    public static ConfigItem enableVoiceMessageSaving;
    public static ConfigItem batchDownload;

    //UI
    public static ConfigItem ui;
    public static ConfigItem hidePinnedMessages;
    public static ConfigItem disableChannelSwipeBack;
    public static ConfigItem disableProfileSwipeBack;
    public static ConfigItem hideProxySponsor;
    public static ConfigItem showUserID;
    public static ConfigItem customCalendar;
    public static ConfigItem compactMode, settingsTheme, settingsAccent;
    public static ConfigItem securityHeader, appLock, appLockTimeout, secureScreen, secureChats, totalDelete, antiTrack, privacyExposure, cleanMetadata, locationGuard, sessionsReview, privacyHarden, privacyWatch, linkGuard, shareGuard, newAccountAlert;

    public static boolean isCompact() { return compactMode != null && compactMode.isEnable(); }

    // Other Features
    public static ConfigItem otherFeatures;
    public static ConfigItem removesContentSaving;
    public static ConfigItem telegramPremium;
    public static ConfigItem disableNumberRounding;
    public static ConfigItem exactLastSeen;
    public static ConfigItem hideListened;
    public static ConfigItem hideRecording;
    public static ConfigItem showSecondsInTime;
    public static ConfigItem hideSponsoredMessages;
    public static ConfigItem confirmSending;
    public static ConfigItem undoSend;
    public static ConfigItem reminders;
    public static ConfigItem showDeletedTime;
    public static ConfigItem alertDeleted;
    public static ConfigItem alertEdited;
    public static ConfigItem voicePlaybackSpeed;
    public static ConfigItem noStoriesPreload;
    public static ConfigItem hideStoriesBar;
    public static ConfigItem chatLock;
    public static ConfigItem backupHeader;
    public static ConfigItem btnExportSettings;
    public static ConfigItem btnImportSettings;
    public static ConfigItem btnCheckUpdate;
    public static ConfigItem btnViewEditsHistory;
    public static ConfigItem btnQuickReplies;
    public static ConfigItem btnClearEditsHistory;
    public static ConfigItem hideUpdateApp;
    public static ConfigItem fixTLError;

    // Button
    public static ConfigItem btnChannel;
    public static ConfigItem btnRestartApp;

    public static void loadAndRead(){
        ConfigPreferences.init();
        load();
    }

    public static void load() {
        items.clear();

        // GhostMode
        ghostModeSettings = new ConfigItem(ConfigItem.HEADER, Keys.GhostModeSettings);
        items.add(ghostModeSettings);

        List<ConfigItem> childrenHideSeen = new ArrayList<>();

        hideSeenPrivateChat = new ConfigItem(ConfigItem.SWITCH, Keys.HideSeenPrivateChat, ConfigPreferences.getBoolean(Keys.HideSeenPrivateChat), GhostMode::init);
        childrenHideSeen.add(hideSeenPrivateChat);

        hideSeenChannel = new ConfigItem(ConfigItem.SWITCH, Keys.HideSeenChannel, ConfigPreferences.getBoolean(Keys.HideSeenChannel), GhostMode::init);
        childrenHideSeen.add(hideSeenChannel);

        hideSeen = new ConfigItem(ConfigItem.EXPANDABLE_SWITCH, Keys.HideSeen, childrenHideSeen);
        items.add(hideSeen);

        markReadAfterSend = new ConfigItem(ConfigItem.SWITCH, Keys.MarkReadAfterSend, ConfigPreferences.getBoolean(Keys.MarkReadAfterSend), GhostMode::init);
        items.add(markReadAfterSend);

        hideTyping = new ConfigItem(ConfigItem.SWITCH, Keys.HideTyping, ConfigPreferences.getBoolean(Keys.HideTyping), GhostMode::init);
        items.add(hideTyping);

        hideRecording = new ConfigItem(ConfigItem.SWITCH, Keys.HideRecording, ConfigPreferences.getBoolean(Keys.HideRecording), GhostMode::init);
        items.add(hideRecording);

        hideListened = new ConfigItem(ConfigItem.SWITCH, Keys.HideListened, ConfigPreferences.getBoolean(Keys.HideListened), GhostMode::init);
        items.add(hideListened);

        hideStoryView = new ConfigItem(ConfigItem.SWITCH, Keys.HideStoryView, ConfigPreferences.getBoolean(Keys.HideStoryView), GhostMode::init);
        items.add(hideStoryView);

        hidePhone = new ConfigItem(ConfigItem.SWITCH, Keys.HidePhone, true, ConfigPreferences.getBoolean(Keys.HidePhone), HidePhone::init);
        items.add(hidePhone);

        hideOnline = new ConfigItem(ConfigItem.SWITCH, Keys.HideOnline, true, ConfigPreferences.getBoolean(Keys.HideOnline), GhostMode::init);
        items.add(hideOnline);

        onlineInfo = new ConfigItem(ConfigItem.INFO, Keys.OfflineVisibilityInfo);
        items.add(onlineInfo);

        shadows = new ConfigItem(ConfigItem.DIVIDER);
        if (!ClientManager.is(ClientManager.Client.Nekogram) && !ClientManager.is(ClientManager.Client.Cherrygram)) {
            exactLastSeen = new ConfigItem(ConfigItem.SWITCH, Keys.ExactLastSeen, "14:32 -> 23/09/2026 14:32:07", ConfigPreferences.getBoolean(Keys.ExactLastSeen), ExactLastSeen::init);
            items.add(exactLastSeen);
        }

        items.add(shadows);

        // Stories
        stories = new ConfigItem(ConfigItem.HEADER, Keys.StoriesSettings);
        items.add(stories);

        disableStories = new ConfigItem(ConfigItem.SWITCH, Keys.DisableStories, true, ConfigPreferences.getBoolean(Keys.DisableStories), DisableStories::init);
        items.add(disableStories);

        items.add(shadows);

        // Messages
        messages = new ConfigItem(ConfigItem.HEADER, Keys.MessagesSettings);
        items.add(messages);

        showDeletedMessages = new ConfigItem(ConfigItem.SWITCH, Keys.ShowDeletedMessages, ConfigPreferences.getBoolean(Keys.ShowDeletedMessages), ShowDeletedMessages::init);
        items.add(showDeletedMessages);

        if (!ClientManager.is(ClientManager.Client.NagramX)) {
            showMessageId = new ConfigItem(ConfigItem.SWITCH, Keys.ShowMessageID, ConfigPreferences.getBoolean(Keys.ShowMessageID), MessageTimeModifier::init);
            items.add(showMessageId);
        }

        saveEditsHistory = new ConfigItem(ConfigItem.SWITCH, Keys.SaveEditsHistory, ConfigPreferences.getBoolean(Keys.SaveEditsHistory), SaveEditsHistory::init);
        items.add(saveEditsHistory);

        showSecondsInTime = new ConfigItem(ConfigItem.SWITCH, Keys.ShowSecondsInTime, "14:32 -> 14:32:07", ConfigPreferences.getBoolean(Keys.ShowSecondsInTime), MessageTimeModifier::init);
        items.add(showSecondsInTime);

        showDeletedTime = new ConfigItem(ConfigItem.SWITCH, Keys.ShowDeletedTime, ConfigPreferences.getBoolean(Keys.ShowDeletedTime), MessageTimeModifier::init);
        items.add(showDeletedTime);

        alertDeleted = new ConfigItem(ConfigItem.SWITCH, Keys.AlertDeleted, ConfigPreferences.getBoolean(Keys.AlertDeleted), null);
        items.add(alertDeleted);

        alertEdited = new ConfigItem(ConfigItem.SWITCH, Keys.AlertEdited, ConfigPreferences.getBoolean(Keys.AlertEdited), null);
        items.add(alertEdited);

        voicePlaybackSpeed = new ConfigItem(ConfigItem.SWITCH, Keys.VoicePlaybackSpeed, "1.5x", ConfigPreferences.getBoolean(Keys.VoicePlaybackSpeed), VoicePlaybackSpeed::init);
        items.add(voicePlaybackSpeed);

        noStoriesPreload = new ConfigItem(ConfigItem.SWITCH, Keys.NoStoriesPreload, ConfigPreferences.getBoolean(Keys.NoStoriesPreload), BatterySaver::init);
        items.add(noStoriesPreload);

        hideStoriesBar = new ConfigItem(ConfigItem.SWITCH, Keys.HideStoriesBar, ConfigPreferences.getBoolean(Keys.HideStoriesBar), BatterySaver::init);
        items.add(hideStoriesBar);

        chatLock = new ConfigItem(ConfigItem.SWITCH, Keys.ChatLock, ConfigPreferences.getBoolean(Keys.ChatLock), ChatLock::init);
        items.add(chatLock);

        confirmSending = new ConfigItem(ConfigItem.SWITCH, Keys.ConfirmSending, ConfigPreferences.getBoolean(Keys.ConfirmSending), ConfirmSending::init);
        items.add(confirmSending);

        undoSend = new ConfigItem(ConfigItem.SWITCH, Keys.UndoSend, ConfigPreferences.getBoolean(Keys.UndoSend), UndoSend::init);
        items.add(undoSend);

        reminders = new ConfigItem(ConfigItem.SWITCH, Keys.Reminders, ConfigPreferences.getBoolean(Keys.Reminders), null);
        items.add(reminders);

        hideSponsoredMessages = new ConfigItem(ConfigItem.SWITCH, Keys.HideSponsoredMessages, ConfigPreferences.getBoolean(Keys.HideSponsoredMessages), HideSponsoredMessages::init);
        items.add(hideSponsoredMessages);

        items.add(shadows);

        // Security
        securityHeader = new ConfigItem(ConfigItem.HEADER, Keys.SecuritySettings);
        items.add(securityHeader);

        appLock = new ConfigItem(ConfigItem.SWITCH, Keys.AppLock, ConfigPreferences.getBoolean(Keys.AppLock), AppLock::init);
        items.add(appLock);

        appLockTimeout = new ConfigItem(ConfigItem.TEXT, Keys.AppLockTimeout, true, () -> {});
        items.add(appLockTimeout);

        secureScreen = new ConfigItem(ConfigItem.SWITCH, Keys.SecureScreen, ConfigPreferences.getBoolean(Keys.SecureScreen), SecureScreen::init);
        items.add(secureScreen);

        secureChats = new ConfigItem(ConfigItem.SWITCH, Keys.SecureChats, ConfigPreferences.getBoolean(Keys.SecureChats), SecureScreen::init);
        items.add(secureChats);

        totalDelete = new ConfigItem(ConfigItem.SWITCH, Keys.TotalDelete, ConfigPreferences.getBoolean(Keys.TotalDelete), TotalDelete::init);
        items.add(totalDelete);

        antiTrack = new ConfigItem(ConfigItem.SWITCH, Keys.AntiTrack, ConfigPreferences.getBoolean(Keys.AntiTrack), AntiTrack::init);
        items.add(antiTrack);

        privacyExposure = new ConfigItem(ConfigItem.TEXT, Keys.PrivacyExposure);
        items.add(privacyExposure);

        cleanMetadata = new ConfigItem(ConfigItem.SWITCH, Keys.CleanMetadata, ConfigPreferences.getBoolean(Keys.CleanMetadata), MediaCleaner::init);
        items.add(cleanMetadata);

        locationGuard = new ConfigItem(ConfigItem.SWITCH, Keys.LocationGuard, ConfigPreferences.getBoolean(Keys.LocationGuard), LocationGuard::init);
        items.add(locationGuard);

        sessionsReview = new ConfigItem(ConfigItem.TEXT, Keys.SessionsReview);
        items.add(sessionsReview);

        privacyHarden = new ConfigItem(ConfigItem.TEXT, Keys.PrivacyHarden);
        items.add(privacyHarden);

        privacyWatch = new ConfigItem(ConfigItem.SWITCH, Keys.PrivacyWatch, ConfigPreferences.getBoolean(Keys.PrivacyWatch), PrivacyGuard::watchInit);
        items.add(privacyWatch);

        linkGuard = new ConfigItem(ConfigItem.SWITCH, Keys.LinkGuard, ConfigPreferences.getBoolean(Keys.LinkGuard), LinkGuard::init);
        items.add(linkGuard);

        shareGuard = new ConfigItem(ConfigItem.SWITCH, Keys.ShareGuard, ConfigPreferences.getBoolean(Keys.ShareGuard), ShareGuard::init);
        items.add(shareGuard);

        newAccountAlert = new ConfigItem(ConfigItem.SWITCH, Keys.NewAccountAlert, ConfigPreferences.getBoolean(Keys.NewAccountAlert), NewAccountAlert::init);
        items.add(newAccountAlert);

        items.add(shadows);

        // Connections
        connections = new ConfigItem(ConfigItem.HEADER, Keys.ConnectionsSettings);
        items.add(connections);

        downloadSpeed = new ConfigItem(ConfigItem.SWITCH, Keys.DownloadSpeed, ConfigPreferences.getBoolean(Keys.DownloadSpeed), DownloadSpeed::init);
        items.add(downloadSpeed);

        items.add(shadows);

        // Media
        media = new ConfigItem(ConfigItem.HEADER, Keys.MediaSettings);
        items.add(media);

        if (!ClientManager.is(ClientManager.Client.Nekogram) && !ClientManager.is(ClientManager.Client.Cherrygram)) {
            secretMediaSave = new ConfigItem(ConfigItem.SWITCH, Keys.SecretMediaSave, ConfigPreferences.getBoolean(Keys.SecretMediaSave), SecretMediaSave::init);
            items.add(secretMediaSave);
        }

        preventMedia = new ConfigItem(ConfigItem.SWITCH, Keys.PreventMedia, ConfigPreferences.getBoolean(Keys.PreventMedia), PreventMedia::init);
        items.add(preventMedia);

        enableSavingStories = new ConfigItem(ConfigItem.SWITCH, Keys.EnableSavingStories, ConfigPreferences.getBoolean(Keys.EnableSavingStories), EnableSavingStories::init);
        items.add(enableSavingStories);

        enableVoiceMessageSaving = new ConfigItem(ConfigItem.SWITCH, Keys.EnableVoiceMessageSaving, ConfigPreferences.getBoolean(Keys.EnableVoiceMessageSaving), VoiceToMusicHook::init);
        items.add(enableVoiceMessageSaving);

        batchDownload = new ConfigItem(ConfigItem.SWITCH, Keys.BatchDownload, ConfigPreferences.getBoolean(Keys.BatchDownload), null);
        items.add(batchDownload);

        items.add(shadows);

        // UI
        ui = new ConfigItem(ConfigItem.HEADER, Keys.UiSettings);
        items.add(ui);

        hidePinnedMessages = new ConfigItem(ConfigItem.SWITCH, Keys.HidePinnedMessages, ConfigPreferences.getBoolean(Keys.HidePinnedMessages), HidePinnedMessages::init);
        items.add(hidePinnedMessages);

        disableChannelSwipeBack = new ConfigItem(ConfigItem.SWITCH, Keys.DisableChannelSwipeBack, ConfigPreferences.getBoolean(Keys.DisableChannelSwipeBack), DisableChannelSwipeBack::init);
        items.add(disableChannelSwipeBack);

        disableProfileSwipeBack = new ConfigItem(ConfigItem.SWITCH, Keys.DisableProfileSwipeBack, ConfigPreferences.getBoolean(Keys.DisableProfileSwipeBack), DisableProfileSwipeBack::init);
        items.add(disableProfileSwipeBack);

        compactMode = new ConfigItem(ConfigItem.SWITCH, Keys.CompactMode, ConfigPreferences.getBoolean(Keys.CompactMode), () -> {});
        items.add(compactMode);
        settingsTheme = new ConfigItem(ConfigItem.TEXT, Keys.SettingsTheme, true, () -> {});
        items.add(settingsTheme);
        settingsAccent = new ConfigItem(ConfigItem.TEXT, Keys.SettingsAccent, true, () -> {});
        items.add(settingsAccent);

        hideProxySponsor = new ConfigItem(ConfigItem.SWITCH, Keys.HideProxySponsor, true, ConfigPreferences.getBoolean(Keys.HideProxySponsor), HideProxySponsor::init);
        items.add(hideProxySponsor);

        if (!ClientManager.is(ClientManager.Client.Telegraph) && !ClientManager.is(ClientManager.Client.Nekogram) && !ClientManager.is(ClientManager.Client.Cherrygram)) {
            showUserID = new ConfigItem(ConfigItem.SWITCH, Keys.ShowUserID, ConfigPreferences.getBoolean(Keys.ShowUserID), EditOnlineTextView::init);
            items.add(showUserID);
            customCalendar = new ConfigItem(ConfigItem.TEXT, Keys.Calendar, true, HijriDate::init);
            items.add(customCalendar);
        }

        items.add(shadows);

        // Other Features
        otherFeatures = new ConfigItem(ConfigItem.HEADER, Keys.OtherFeaturesSettings);
        items.add(otherFeatures);

        removesContentSaving = new ConfigItem(ConfigItem.SWITCH, Keys.RemovesContentSaving, ConfigPreferences.getBoolean(Keys.RemovesContentSaving), RemovesContentSaving::init);
        items.add(removesContentSaving);

        telegramPremium = new ConfigItem(ConfigItem.SWITCH, Keys.TelegramPremium, ConfigPreferences.getBoolean(Keys.TelegramPremium), TelePremium::init);
        items.add(telegramPremium);

        if (!ClientManager.is(ClientManager.Client.Telegraph)) {
            disableNumberRounding = new ConfigItem(ConfigItem.SWITCH, Keys.DisableNumberRounding, "5.3K -> 5300", ConfigPreferences.getBoolean(Keys.DisableNumberRounding), DisableNumberRounding::init);
            hideUpdateApp = new ConfigItem(ConfigItem.SWITCH, Keys.HideUpdateApp, true, ConfigPreferences.getBoolean(Keys.HideUpdateApp), HideUpdateApp::init);
            fixTLError = new ConfigItem(ConfigItem.SWITCH, Keys.FixTLError, ConfigPreferences.getBoolean(Keys.FixTLError), FixTLError::init);
            items.add(disableNumberRounding);
            items.add(hideUpdateApp);
            items.add(fixTLError);
        }

        items.add(shadows);

        btnChannel = new ConfigItem(ConfigItem.TEXT, Keys.DeveloperChannel);
        items.add(btnChannel);

        items.add(shadows);

        backupHeader = new ConfigItem(ConfigItem.HEADER, Keys.BackupSettings);
        items.add(backupHeader);
        btnCheckUpdate = new ConfigItem(ConfigItem.TEXT, Keys.CheckForUpdates);
        items.add(btnCheckUpdate);
        items.add(new ConfigItem(ConfigItem.TEXT, Keys.Compatibility));
        btnExportSettings = new ConfigItem(ConfigItem.TEXT, Keys.ExportSettings);
        items.add(btnExportSettings);
        btnImportSettings = new ConfigItem(ConfigItem.TEXT, Keys.ImportSettings);
        items.add(btnImportSettings);
        btnViewEditsHistory = new ConfigItem(ConfigItem.TEXT, Keys.ViewEditsHistory);
        items.add(btnViewEditsHistory);
        btnQuickReplies = new ConfigItem(ConfigItem.TEXT, Keys.QuickReplies);
        items.add(btnQuickReplies);
        btnClearEditsHistory = new ConfigItem(ConfigItem.TEXT, Keys.ClearEditsHistory);
        items.add(btnClearEditsHistory);

        items.add(shadows);

        btnRestartApp = new ConfigItem(ConfigItem.TEXT, Keys.RestartApp);
        items.add(btnRestartApp);

        items.add(shadows);

        items.add(new ConfigItem(ConfigItem.INFO, Keys.CreditInfo));

        readFeature();
        rebuildView();

    }

    // ---- View over the full item list: search, collapsible sections, favorites, restart banner ----
    private static final String PREF_COLLAPSED = "OpGramCollapsed";
    private static final String PREF_FAVORITES = "OpGramFavorites";

    private static String searchQuery = "";
    private static final java.util.Set<String> collapsed = new java.util.HashSet<>();
    private static final java.util.Set<String> favorites = new java.util.LinkedHashSet<>();
    private static final List<ConfigItem> viewItems = new ArrayList<>();
    private static boolean viewStateLoaded = false;
    private static boolean restartPending = false;

    private static ConfigItem restartBanner;
    private static ConfigItem tipsItem;
    private static ConfigItem favoritesHeader;

    private static void loadViewState() {
        if (viewStateLoaded) return;
        viewStateLoaded = true;
        String c = ConfigPreferences.getString(PREF_COLLAPSED);
        if (c == null) {
            // First run: every section starts collapsed so the page is short and scannable.
            for (ConfigItem it : items) {
                if (it.getType() == ConfigItem.HEADER) collapsed.add(it.getKey());
            }
            saveCollapsed();
        } else {
            for (String k : c.split(",")) if (!k.isEmpty()) collapsed.add(k);
        }
        String f = ConfigPreferences.getString(PREF_FAVORITES);
        if (f != null) {
            for (String k : f.split(",")) if (!k.isEmpty()) favorites.add(k);
        }
    }

    private static void saveCollapsed() {
        ConfigPreferences.putString(PREF_COLLAPSED, android.text.TextUtils.join(",", collapsed));
    }

    private static void saveFavorites() {
        ConfigPreferences.putString(PREF_FAVORITES, android.text.TextUtils.join(",", favorites));
    }

    public static void setSearchQuery(String q) {
        searchQuery = q == null ? "" : q.trim().toLowerCase();
        rebuildView();
    }

    public static String getSearchQuery() { return searchQuery; }

    public static boolean isCollapsed(String headerKey) { return collapsed.contains(headerKey); }

    public static void toggleCollapseByKey(String headerKey) {
        if (headerKey == null) return;
        if (!collapsed.remove(headerKey)) collapsed.add(headerKey);
        saveCollapsed();
        rebuildView();
    }

    // ---- favorites ----
    public static boolean isFavorite(String key) { return favorites.contains(key); }

    /** Toggles a favorite; returns true if the option is now a favorite. */
    public static boolean toggleFavorite(String key) {
        boolean now = !favorites.remove(key);
        if (now) favorites.add(key);
        saveFavorites();
        rebuildView();
        return now;
    }

    // ---- restart notice ----
    public static boolean isRestartPending() { return restartPending; }

    public static void setRestartPending(boolean v) {
        restartPending = v;
        rebuildView();
    }

    public static boolean isRestartBanner(ConfigItem it) { return it != null && it == restartBanner; }

    // ---- reset a whole section ----
    /** Items that belong to the section that starts at the given header key. */
    private static List<ConfigItem> sectionItems(String headerKey) {
        List<ConfigItem> out = new ArrayList<>();
        boolean in = false;
        for (ConfigItem it : items) {
            if (it.getType() == ConfigItem.HEADER) {
                if (in) break;
                in = headerKey.equals(it.getKey());
                continue;
            }
            if (in) out.add(it);
        }
        return out;
    }

    /** True if the section has at least one switch (backup/buttons sections cannot be reset). */
    public static boolean isResettable(String headerKey) {
        if (headerKey == null || (favoritesHeader != null && headerKey.equals(favoritesHeader.getKey()))) return false;
        for (ConfigItem it : sectionItems(headerKey)) {
            if (it.getType() == ConfigItem.SWITCH || it.getType() == ConfigItem.EXPANDABLE_SWITCH) return true;
        }
        return false;
    }

    /** Turns off every switch of the section. Returns true if anything changed. */
    public static boolean resetSection(String headerKey) {
        boolean changed = false;
        for (ConfigItem it : sectionItems(headerKey)) {
            if (it.getType() == ConfigItem.SWITCH && it.isEnable()) {
                it.setEnable(false);
                changed = true;
            } else if (it.getType() == ConfigItem.EXPANDABLE_SWITCH) {
                if (it.getChildren() != null) {
                    for (ConfigItem child : it.getChildren()) {
                        if (child.isEnable()) { child.setEnable(false); changed = true; }
                    }
                }
                if (it.isEnable()) it.setEnable(false);
            } else if (it.getType() == ConfigItem.TEXT && Keys.Calendar.equals(it.getKey()) && it.getCustomCalendar() != 0) {
                it.setCustomCalendar(0);
                changed = true;
            }
        }
        if (changed) restartPending = true;
        rebuildView();
        return changed;
    }

    /** Rebuilds the visible list from the full one. */
    public static void rebuildView() {
        loadViewState();
        viewItems.clear();
        boolean searching = !searchQuery.isEmpty();

        if (restartPending) {
            if (restartBanner == null) restartBanner = new ConfigItem(ConfigItem.TEXT, Keys.RestartPendingBanner);
            viewItems.add(restartBanner);
        }

        List<String> sections = getSectionKeys();
        if (selectedSection != null && !sections.contains(selectedSection)) selectedSection = null;

        if (!searching) {
            if (tipsItem == null) tipsItem = new ConfigItem(ConfigItem.INFO, Keys.SettingsTips);
            if (selectedSection == null) {
                buildHome(sections);
                if (!isCompact()) viewItems.add(tipsItem);
                return;
            }
            if (!isCompact()) viewItems.add(tipsItem);
            if (Keys.Favorites.equals(selectedSection)) {
                if (favoritesHeader == null) favoritesHeader = new ConfigItem(ConfigItem.HEADER, Keys.Favorites);
                viewItems.add(favoritesHeader);
                viewItems.addAll(favoriteItems());
                viewItems.add(shadows);
                return;
            }
        }

        boolean currentHidden = true;
        for (ConfigItem it : items) {
            int type = it.getType();
            if (type == ConfigItem.HEADER) {
                currentHidden = !searching && !it.getKey().equals(selectedSection);
                if (!searching && !currentHidden) viewItems.add(it);
                continue;
            }
            if (searching) {
                if (type == ConfigItem.DIVIDER || !matches(it)) continue;
                viewItems.add(it);
            } else {
                if (currentHidden) continue;
                viewItems.add(it);
            }
        }
    }

    private static List<ConfigItem> favoriteItems() {
        List<ConfigItem> favs = new ArrayList<>();
        for (String k : favorites) {
            for (ConfigItem it : items) {
                if (it.getType() == ConfigItem.SWITCH && k.equals(it.getKey())) { favs.add(it); break; }
            }
        }
        return favs;
    }

    private static String selectedSection = null;

    /** Tab keys in display order: favorites first (only when there are any), then every section header. */
    public static List<String> getSectionKeys() {
        loadViewState();
        List<String> out = new ArrayList<>();
        if (!favoriteItems().isEmpty()) out.add(Keys.Favorites);
        for (ConfigItem it : items) {
            if (it.getType() == ConfigItem.HEADER) out.add(it.getKey());
        }
        return out;
    }

    public static String getSelectedSection() { return selectedSection; }

    private static final java.util.Map<String, ConfigItem> sectionRows = new java.util.HashMap<>();

    private static ConfigItem sectionRow(String key) {
        ConfigItem row = sectionRows.get(key);
        if (row == null) {
            row = new ConfigItem(ConfigItem.TEXT, key);
            sectionRows.put(key, row);
        }
        return row;
    }

    private static final java.util.Map<String, ConfigItem> groupLabels = new java.util.HashMap<>();

    private static ConfigItem groupLabel(String key) {
        ConfigItem row = groupLabels.get(key);
        if (row == null) {
            row = new ConfigItem(ConfigItem.TEXT, key);
            groupLabels.put(key, row);
        }
        return row;
    }

    public static boolean isGroupLabel(ConfigItem it) {
        return it != null && it.getType() == ConfigItem.TEXT && groupLabels.get(it.getKey()) == it;
    }

    private static final java.util.Map<String, ConfigItem> homeRows = new java.util.HashMap<>();
    private static final java.util.Map<String, String> homeTipNames = new java.util.HashMap<>();

    private static ConfigItem homeRow(String key) {
        ConfigItem row = homeRows.get(key);
        if (row == null) {
            boolean multi = Keys.HomeTitle.equals(key) || Keys.HomeHero.equals(key);
            row = new ConfigItem(multi ? ConfigItem.INFO : ConfigItem.TEXT, key);
            homeRows.put(key, row);
        }
        return row;
    }

    public static boolean isHomeTitle(ConfigItem it) { return it != null && homeRows.get(it.getKey()) == it && Keys.HomeTitle.equals(it.getKey()); }
    public static boolean isHomeHero(ConfigItem it) { return it != null && homeRows.get(it.getKey()) == it && Keys.HomeHero.equals(it.getKey()); }
    public static boolean isHomeTip(ConfigItem it) { return it != null && homeRows.get(it.getKey()) == it && it.getKey().startsWith("Tip:"); }

    private static int[] protectionCount() {
        int on = 0, total = 0;
        for (String k : new String[]{Keys.GhostModeSettings, Keys.StoriesSettings, Keys.SecuritySettings}) {
            for (ConfigItem it : sectionItems(k)) {
                if (it.getType() == ConfigItem.SWITCH || it.getType() == ConfigItem.EXPANDABLE_SWITCH) {
                    total++;
                    if (it.isEnable()) on++;
                }
            }
        }
        return new int[]{on, total};
    }

    private static int allSettingsCount() {
        int n = 0;
        for (ConfigItem it : items) if (it.getType() == ConfigItem.SWITCH || it.getType() == ConfigItem.EXPANDABLE_SWITCH) n++;
        return n;
    }

    /** Title text for the home screen: "OpGram" + subtitle. */
    public static String homeTitleText() {
        return "OpGram\n" + Translator.get(Keys.HomeSubtitle, Branding.VERSION, allSettingsCount());
    }

    /** 0 good, 1 medium, 2 low. */
    public static int homeLevel() {
        int[] c = protectionCount();
        double r = c[1] == 0 ? 0 : (double) c[0] / c[1];
        return r >= 0.6 ? 0 : r >= 0.3 ? 1 : 2;
    }

    public static String homeHeroText() {
        int[] c = protectionCount();
        int lvl = homeLevel();
        String head = Translator.get(lvl == 0 ? Keys.HeroGood : lvl == 1 ? Keys.HeroMid : Keys.HeroLow);
        int tips = homeTipNames.size();
        String sub = tips > 0 ? Translator.get(Keys.HeroSubTips, c[0], c[1], tips) : Translator.get(Keys.HeroSub, c[0], c[1]);
        return "\uD83D\uDEE1  " + head + "\n" + sub;
    }

    private static void buildHome(List<String> sections) {
        viewItems.add(homeRow(Keys.HomeTitle));
        homeTipNames.clear();
        List<ConfigItem> tipItems = new ArrayList<>();
        ConfigItem[] candidates = {appLock, secureScreen, cleanMetadata, privacyWatch, locationGuard, linkGuard, antiTrack, secureChats};
        for (ConfigItem c : candidates) {
            if (c != null && !c.isEnable() && homeTipNames.size() < 3) {
                homeTipNames.put("Tip:" + c.getKey(), c.getKey());
                tipItems.add(homeRow("Tip:" + c.getKey()));
            }
        }
        viewItems.add(homeRow(Keys.HomeHero));
        if (!tipItems.isEmpty()) {
            viewItems.add(groupLabel(Keys.LabelTips));
            viewItems.addAll(tipItems);
        }
        viewItems.add(groupLabel(Keys.LabelSections));
        for (String key : sections) viewItems.add(sectionRow(key));
    }

    public static String homeTipText(ConfigItem it) {
        String name = homeTipNames.get(it.getKey());
        return "\u26A0\uFE0F  " + Translator.get(Keys.TipEnable, name == null ? "" : Translator.get(name));
    }

    public static boolean isSectionRow(ConfigItem it) {
        return it != null && it.getType() == ConfigItem.TEXT && sectionRows.get(it.getKey()) == it;
    }

    /** "enabled/total" switches of a section, e.g. "2/5". */
    public static String sectionSummary(String key) {
        int on = 0, total = 0;
        if (Keys.Favorites.equals(key)) {
            total = favoriteItems().size();
            for (ConfigItem it : favoriteItems()) if (it.isEnable()) on++;
        } else {
            for (ConfigItem it : sectionItems(key)) {
                if (it.getType() == ConfigItem.SWITCH || it.getType() == ConfigItem.EXPANDABLE_SWITCH) {
                    total++;
                    if (it.isEnable()) on++;
                }
            }
        }
        return total == 0 ? "" : on + "/" + total;
    }

    /** Inside a section (and not searching): go back to the section list. Returns true if it handled the back. */
    public static boolean goBackToIndex() {
        if (selectedSection != null && searchQuery.isEmpty()) {
            selectSection(null);
            return true;
        }
        return false;
    }

    public static void selectSection(String key) {
        selectedSection = key;
        rebuildView();
    }

    private static boolean matches(ConfigItem it) {
        String label = Translator.get(it.getKey());
        if (label != null && label.toLowerCase().contains(searchQuery)) return true;
        String desc = Translator.getOrNull(it.getKey() + "Desc");
        if (desc != null && desc.toLowerCase().contains(searchQuery)) return true;
        String key = it.getKey();
        return key != null && key.toLowerCase().contains(searchQuery);
    }

    public static List<ConfigItem> getItems() {
        if (viewItems.isEmpty()) rebuildView();
        return viewItems;
    }

    public static List<ConfigItem> getAllItems() { return items; }

    public static void readFeature() {
        try {
            for (ConfigItem item : items) {
                if (item == null) continue;
                if (item.getType() != ConfigItem.SWITCH && item.getCustomCalendar() == 0) continue;
                if (item.isEnable()) {
                    // one broken feature must not stop the rest (e.g. an unmapped class on a new Telegram build)
                    try { item.run(); } catch (Throwable t) { Logger.e(t); }
                }
            }

            if (!ClientManager.is(ClientManager.Client.Telegraph) && !ClientManager.is(ClientManager.Client.Nekogram) && !ClientManager.is(ClientManager.Client.Cherrygram)) {
                FeatureInitializer.init();
                CopyNameHook.init();
                EditOnlineTextView.init();
            }
            AlwaysSaveMedia.init();

            if (ClientManager.is(ClientManager.Client.Telegraph)) Telegraph.removeAd();

        } catch (Throwable e) {
            Logger.e(e);
        }
    }

    public static boolean isGhostMode(){
        return hideSeen.isEnable() ||
                (hideListened != null && hideListened.isEnable()) ||
                (hideRecording != null && hideRecording.isEnable()) ||
                hideStoryView.isEnable() ||
                hideTyping.isEnable() ||
                hideOnline.isEnable() ||
                markReadAfterSend.isEnable();
    }

}
