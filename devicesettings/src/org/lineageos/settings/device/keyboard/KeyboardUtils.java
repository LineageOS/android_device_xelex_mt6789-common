/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.device.keyboard;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.text.TextUtils;
import android.util.Log;

import androidx.preference.PreferenceManager;

import org.lineageos.internal.util.FileUtils;
import org.lineageos.settings.device.R;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class KeyboardUtils {

    private static final String TAG = KeyboardUtils.class.getSimpleName();

    private static final String NAVIGATION_MODE_KEY = "keyboard_navigation_mode";
    private static final String NODE_WILDCARD = "*";

    public static List<NavigationMode> getSupportedModes(Context context) {
        Resources res = context.getResources();
        String[] keys = res.getStringArray(R.array.config_navigationModes);
        String[] values = res.getStringArray(R.array.config_navigationModeValues);
        if (keys.length != values.length) {
            Log.e(TAG, "Navigation mode and value arrays differ in length");
            return List.of();
        }

        List<NavigationMode> modes = new ArrayList<>(keys.length);
        for (String key : keys) {
            modes.add(NavigationMode.fromKey(key));
        }
        return modes;
    }

    public static boolean isNavigationModeSupported(Context context) {
        String node = getNode(context);
        return getSupportedModes(context).size() > 1
                && node != null && FileUtils.isFileWritable(node);
    }

    public static NavigationMode getNavigationMode(Context context) {
        List<NavigationMode> modes = getSupportedModes(context);
        int index = getModeValues(context).indexOf(
                getPreferences(context).getString(NAVIGATION_MODE_KEY, null));
        if (index >= 0 && index < modes.size()) {
            return modes.get(index);
        }
        return modes.isEmpty() ? NavigationMode.DPAD : modes.get(0);
    }

    public static void setNavigationMode(Context context, NavigationMode mode) {
        String value = getModeValue(context, mode);
        if (value == null) {
            Log.e(TAG, "Unsupported navigation mode " + mode.getKey());
            return;
        }
        getPreferences(context).edit().putString(NAVIGATION_MODE_KEY, value).apply();
        writeModeValue(context, value);
    }

    public static void restoreNavigationMode(Context context) {
        String value = getModeValue(context, getNavigationMode(context));
        if (value != null) {
            writeModeValue(context, value);
        }
    }

    private static SharedPreferences getPreferences(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context);
    }

    private static List<String> getModeValues(Context context) {
        return Arrays.asList(context.getResources().getStringArray(
                R.array.config_navigationModeValues));
    }

    private static String getModeValue(Context context, NavigationMode mode) {
        int index = getSupportedModes(context).indexOf(mode);
        return index >= 0 ? getModeValues(context).get(index) : null;
    }

    private static void writeModeValue(Context context, String value) {
        String node = getNode(context);
        if (node == null || !FileUtils.writeLine(node, value)) {
            Log.e(TAG, "Failed to set navigation mode " + value);
        }
    }

    private static String getNode(Context context) {
        String path = context.getString(R.string.config_navigationModeNode);
        if (TextUtils.isEmpty(path)) {
            return null;
        }

        File node = new File("/");
        for (String segment : path.split("/")) {
            if (segment.isEmpty()) {
                continue;
            }
            if (!segment.contains(NODE_WILDCARD)) {
                node = new File(node, segment);
                continue;
            }
            Pattern pattern = toPattern(segment);
            String[] matches = node.list((dir, name) -> pattern.matcher(name).matches());
            if (matches == null || matches.length == 0) {
                return null;
            }
            node = new File(node, matches[0]);
        }
        return node.getPath();
    }

    private static Pattern toPattern(String segment) {
        return Pattern.compile(Arrays.stream(segment.split(Pattern.quote(NODE_WILDCARD), -1))
                .map(Pattern::quote)
                .collect(Collectors.joining(".*")));
    }
}
