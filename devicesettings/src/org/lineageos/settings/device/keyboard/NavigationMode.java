/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.device.keyboard;

import org.lineageos.settings.device.R;

public enum NavigationMode {
    OFF("off", R.string.navigation_mode_off_title, R.string.navigation_mode_off_summary),
    DPAD("dpad", R.string.navigation_mode_dpad_title, R.string.navigation_mode_dpad_summary),
    TOUCH("touch", R.string.navigation_mode_touch_title, R.string.navigation_mode_touch_summary),
    CURSOR("cursor", R.string.navigation_mode_cursor_title,
            R.string.navigation_mode_cursor_summary),
    SCROLL("scroll", R.string.navigation_mode_scroll_title,
            R.string.navigation_mode_scroll_summary);

    private final String mKey;
    private final int mTitleResId;
    private final int mSummaryResId;

    NavigationMode(String key, int titleResId, int summaryResId) {
        mKey = key;
        mTitleResId = titleResId;
        mSummaryResId = summaryResId;
    }

    public String getKey() {
        return mKey;
    }

    public int getTitleResId() {
        return mTitleResId;
    }

    public int getSummaryResId() {
        return mSummaryResId;
    }

    public static NavigationMode fromKey(String key) {
        for (NavigationMode mode : values()) {
            if (mode.mKey.equals(key)) {
                return mode;
            }
        }
        throw new IllegalArgumentException("Unknown navigation mode " + key);
    }
}
