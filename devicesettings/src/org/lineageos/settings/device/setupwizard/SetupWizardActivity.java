/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.device.setupwizard;

import android.util.SparseArray;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import org.lineageos.settings.device.keyboard.KeyboardUtils;
import org.lineageos.settings.device.keyboard.NavigationMode;
import org.lineageos.settings.device.R;

public class SetupWizardActivity extends SetupWizardBaseActivity {

    @Override
    protected int getLayoutResId() {
        return R.layout.setupwizard;
    }

    @Override
    protected int getTitleResId() {
        return R.string.setupwizard_title;
    }

    @Override
    protected int getIconResId() {
        return R.drawable.ic_keyboard_outline;
    }

    @Override
    protected void setupPage() {
        final RadioGroup group = requireViewById(R.id.navigation_mode_group);
        final LayoutInflater inflater = getLayoutInflater();
        final SparseArray<NavigationMode> modesById = new SparseArray<>();
        final NavigationMode currentMode = KeyboardUtils.getNavigationMode(this);
        final boolean supported = KeyboardUtils.isNavigationModeSupported(this);

        for (NavigationMode mode : KeyboardUtils.getSupportedModes(this)) {
            inflater.inflate(R.layout.setupwizard_navigation_mode, group, true);

            final RadioButton button = group.requireViewById(R.id.navigation_mode_title);
            button.setId(View.generateViewId());
            button.setText(mode.getTitleResId());
            button.setEnabled(supported);

            final TextView summary = group.requireViewById(R.id.navigation_mode_summary);
            summary.setId(View.NO_ID);
            summary.setText(mode.getSummaryResId());

            modesById.put(button.getId(), mode);
            if (mode == currentMode) {
                group.check(button.getId());
            }
        }

        group.setOnCheckedChangeListener((radioGroup, checkedId) ->
                KeyboardUtils.setNavigationMode(this, modesById.get(checkedId)));
    }
}
