/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.device.keyboard;

import android.content.Context;
import android.os.Bundle;

import androidx.preference.PreferenceCategory;

import com.android.settingslib.widget.SelectorWithWidgetPreference;
import com.android.settingslib.widget.SettingsBasePreferenceFragment;

import org.lineageos.settings.device.R;

import java.util.HashMap;
import java.util.Map;

public class KeyboardSettingsFragment extends SettingsBasePreferenceFragment
        implements SelectorWithWidgetPreference.OnClickListener {

    private static final String NAVIGATION_MODE_CATEGORY_KEY = "navigation_mode";
    private static final String NAVIGATION_MODE_KEY_PREFIX = "navigation_mode_";

    private final Map<SelectorWithWidgetPreference, NavigationMode> mModePrefs = new HashMap<>();

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.keyboard_panel, rootKey);

        Context context = getContext();
        PreferenceCategory category = findPreference(NAVIGATION_MODE_CATEGORY_KEY);
        boolean supported = KeyboardUtils.isNavigationModeSupported(context);

        for (NavigationMode mode : KeyboardUtils.getSupportedModes(context)) {
            SelectorWithWidgetPreference pref = new SelectorWithWidgetPreference(context);
            pref.setKey(NAVIGATION_MODE_KEY_PREFIX + mode.getKey());
            pref.setTitle(mode.getTitleResId());
            pref.setSummary(mode.getSummaryResId());
            pref.setPersistent(false);
            pref.setEnabled(supported);
            pref.setOnClickListener(this);
            category.addPreference(pref);
            mModePrefs.put(pref, mode);
        }

        updateNavigationModePreferences(KeyboardUtils.getNavigationMode(context));
    }

    @Override
    public void onRadioButtonClicked(SelectorWithWidgetPreference pref) {
        NavigationMode mode = mModePrefs.get(pref);
        KeyboardUtils.setNavigationMode(getContext(), mode);
        updateNavigationModePreferences(mode);
    }

    private void updateNavigationModePreferences(NavigationMode mode) {
        mModePrefs.forEach((pref, prefMode) -> pref.setChecked(prefMode == mode));
    }
}
