package tsynik.xposed.mod.aftv;

import android.content.res.XModuleResources;
import android.content.res.XResources;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.util.Log;
import android.view.View;
import android.view.ViewParent;
import android.widget.TextView;

import de.robv.android.xposed.IXposedHookZygoteInit;
import de.robv.android.xposed.callbacks.XC_LayoutInflated;

import tsynik.xposed.mod.aftv.BuildConfig;

public class FireOSRes implements IXposedHookZygoteInit {
    private String MODULE_PATH;
    private static final String TAG = "FireOSRes";

    @Override
    public void initZygote(StartupParam startupParam) throws Throwable {
        // System Wide Resources
        MODULE_PATH = startupParam.modulePath;
        XModuleResources modRes = XModuleResources.createInstance(MODULE_PATH, null);

        // Avoid $(pn) strings
        setStringReplacement(modRes, "amazonshutdownmessage_power_off_message",
                R.string.amazonshutdownmessage_power_off_message);
        // Fix [unknown device] in fireos-res for el, fi, hu, ru, sl locales
        setStringReplacement(modRes, "i18n_pn_generic", R.string.i18n_pn_generic);
        setStringReplacement(modRes, "i18n_pn_short", R.string.i18n_pn_short);
        setStringReplacement(modRes, "i18n_pn_medium", R.string.i18n_pn_medium);
        setStringReplacement(modRes, "i18n_pn_long", R.string.i18n_pn_long);
        setStringReplacement(modRes, "i18n_pn_full", R.string.i18n_pn_full);
        setStringReplacement(modRes, "i18n_pn_generational", R.string.i18n_pn_generational);

        // Disable Metrics collection
        setBoolReplacement("config_amazonusagestats_record_boot_metric", false);
        setBoolReplacement("config_amazonusagestats_record_usage_metrics", false);
        setBoolReplacement("config_amazonusagestats_record_network_metrics", false);
        setBoolReplacement("config_amazonusagestats_record_user_presence_metrics", false);
        setBoolReplacement("config_amazonusagestats_process_screen_events", false);
        setBoolReplacement("config_amazonusagestats_process_keyguard_events", false);
        setBoolReplacement("config_amazonusagestats_process_dream_events", false);
        setBoolReplacement("config_amazonusagestats_amazon_app_collection", false);
        setBoolReplacement("config_amazonusagestats_sideloaded_app_collection", false);
        setBoolReplacement("config_amazonusagestats_usage_collection_setting", false);
        setBoolReplacement("config_amazonusagestats_device_no_rtc", false);
        setBoolReplacement("config_amazonusagestats_headless_network_retry", false);
        setBoolReplacement("config_amazonusagestats_process_user_present", false);
        setBoolReplacement("config_amazonusagestats_process_device_mode", false);
        setBoolReplacement("config_amazonusagestats_process_total_usage", false);
        setBoolReplacement("config_amazonusagestats_process_user_input", false);
        setBoolReplacement("config_amazonusagestats_protometrics_globally_enabled", false);
        setBoolReplacement("config_amazonprofileservice_postotaflow_enabled", false);
        setBoolReplacement("config_amazonprofileservice_powertoinput_enabled", false);
        setBoolReplacement("def_amzpackagemanager_installer_source_adb_blocked", false);

        // Launcher OOM Adjust
        XResources.setSystemWideReplacement("amazon.fireos", "array",
                "config_amazonoomadjpolicy_homeAdjProcNames",
                new String[]{"com.tv.leanback.launcher",
                        "com.amazon.tv.launcher",
                        "com.amazon.ags.app"});

        // Hook Power Off Layout amazonshutdownmessage_activity_powering_off
        XResources.hookSystemWideLayout("amazon.fireos", "layout",
                "amazonshutdownmessage_activity_powering_off", new XC_LayoutInflated() {
                    @Override
                    public void handleLayoutInflated(LayoutInflatedParam liparam) throws Throwable {
                        if (BuildConfig.DEBUG)
                            Log.d(TAG, "### initZygote for amazonshutdownmessage_activity_powering_off");

                        try {
                            // Root: fully transparent, no background of its own
                            liparam.view.setBackground(null);
                            // Text: style only
                            int id = liparam.res.getIdentifier(
                                    "power_off_message", "id", "amazon.fireos");
                            if (id == 0) {
                                Log.w(TAG, "id power_off_message not found in amazon.fireos");
                                return;
                            }
                            TextView poweroff = (TextView) liparam.view.findViewById(id);
                            if (poweroff == null) {
                                Log.w(TAG, "TextView power_off_message not found in layout");
                                return;
                            }
                            poweroff.setTextColor(Color.parseColor("#FFA724"));
                            poweroff.setTextSize(20.0f);
                            poweroff.setPadding(48, 48, 48, 48); // 48dp text padding
                            poweroff.setTypeface(Typeface.create(
                                    "helvetica_ne_lt_45_lt", Typeface.NORMAL));
                            // Draw the single rounded card on the DecorView,
                            // inset from screen edges
                            liparam.view.post(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        ViewParent p = liparam.view.getParent();
                                        View decor = liparam.view;
                                        while (p instanceof View) {
                                            decor = (View) p;
                                            p = decor.getParent();
                                        }
                                        float density = liparam.view.getResources()
                                                .getDisplayMetrics().density;
                                        int inset = (int) (160 * density + 0.5f);
                                        GradientDrawable card = new GradientDrawable();
                                        card.setShape(GradientDrawable.RECTANGLE);
                                        card.setColor(Color.parseColor("#F5000000"));
                                        card.setCornerRadius(8 * density);
                                        card.setStroke((int) (2 * density),
                                                Color.parseColor("#04FFFFFF"));
                                        decor.setBackground(new InsetDrawable(
                                                card, inset, inset, inset, inset));
                                    } catch (Throwable t) {
                                        Log.w(TAG, "decor background failed: " + t);
                                    }
                                }
                            });
                        } catch (Throwable t) {
                            Log.w(TAG, "layout styling failed: " + t);
                        }
                    }
                });
    }

    /**
     * Safe string replacement: only replaces if the module resource exists
     * AND the target resource resolves. setSystemWideReplacement itself
     * tolerates missing target resources at zygote time, but reading
     * modRes.getString() throws if the module string is missing.
     */
    private void setStringReplacement(XModuleResources modRes,
                                      String targetName, int moduleResId) {
        try {
            String value = modRes.getString(moduleResId);
            XResources.setSystemWideReplacement(
                    "amazon.fireos", "string", targetName, value);
        } catch (Throwable t) {
            Log.w(TAG, "string replacement failed for " + targetName + ": " + t);
        }
    }

    private void setBoolReplacement(String targetName, boolean value) {
        try {
            XResources.setSystemWideReplacement(
                    "amazon.fireos", "bool", targetName, value);
        } catch (Throwable t) {
            Log.w(TAG, "bool replacement failed for " + targetName + ": " + t);
        }
    }
}