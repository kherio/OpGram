package com.my.televip.virtuals.ui;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import com.my.televip.logging.Logger;
import com.my.televip.obfuscate.Obfuscate;

import de.robv.android.xposed.XposedHelpers;

public class LaunchActivity {

    Object launchActivity;
    public FrameLayout frameLayout;

    public LaunchActivity(Object obj){
       launchActivity = obj;
       try {
           frameLayout = (FrameLayout) XposedHelpers.getObjectField(obj, Obfuscate.getFieldName("LaunchActivity","frameLayout"));
       } catch (Throwable t) {
           Logger.e(t);
       }
       if (frameLayout == null) frameLayout = fallback(obj);
    }

    /** The mapped field is null on some builds: use the biggest attached FrameLayout the activity holds, or its content view. */
    private static FrameLayout fallback(Object obj) {
        try {
            FrameLayout best = null;
            for (Class<?> c = obj.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                    if (!FrameLayout.class.isAssignableFrom(f.getType()) && f.getType() != ViewGroup.class) continue;
                    try {
                        f.setAccessible(true);
                        Object v = f.get(obj);
                        if (v instanceof FrameLayout && ((View) v).isAttachedToWindow() && ((View) v).getParent() != null) {
                            if (best == null || ((View) v).getWidth() * ((View) v).getHeight() > best.getWidth() * best.getHeight()) best = (FrameLayout) v;
                        }
                    } catch (Throwable ignored) {}
                }
            }
            if (best == null && obj instanceof Activity) {
                View content = ((Activity) obj).findViewById(android.R.id.content);
                if (content instanceof FrameLayout) best = (FrameLayout) content;
            }
            if (best != null) Logger.e("OpGram: LaunchActivity.frameLayout was null, using fallback " + best.getClass().getName());
            return best;
        } catch (Throwable t) {
            Logger.e(t);
            return null;
        }
    }
}
