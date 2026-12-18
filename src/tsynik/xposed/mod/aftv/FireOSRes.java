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
    private int DRAWABLE_MENU_ITEMS;
    private static final String TAG = "FireOSRes";

    @Override
    public void initZygote(StartupParam startupParam) throws Throwable {
        // System Wide Resources
        MODULE_PATH = startupParam.modulePath;
        XModuleResources modRes = XModuleResources.createInstance(MODULE_PATH, null);
        // Avoid $(pn) strings
        XResources.setSystemWideReplacement("amazon.fireos", "string", "amazonshutdownmessage_power_off_message", modRes.getString(R.string.amazonshutdownmessage_power_off_message));
        // Fix [unknown device] in fireos-res for el, fi, hu, ru, sl locales
        XResources.setSystemWideReplacement("amazon.fireos", "string", "i18n_pn_generic", modRes.getString(R.string.i18n_pn_generic));
        XResources.setSystemWideReplacement("amazon.fireos", "string", "i18n_pn_short", modRes.getString(R.string.i18n_pn_short));
        XResources.setSystemWideReplacement("amazon.fireos", "string", "i18n_pn_medium", modRes.getString(R.string.i18n_pn_medium));
        XResources.setSystemWideReplacement("amazon.fireos", "string", "i18n_pn_long", modRes.getString(R.string.i18n_pn_long));
        XResources.setSystemWideReplacement("amazon.fireos", "string", "i18n_pn_full", modRes.getString(R.string.i18n_pn_full));
        XResources.setSystemWideReplacement("amazon.fireos", "string", "i18n_pn_generational", modRes.getString(R.string.i18n_pn_generational));
        // Disable Metrics collection
        XResources.setSystemWideReplacement("amazon.fireos", "bool", "config_amazonusagestats_record_boot_metric", false);
        XResources.setSystemWideReplacement("amazon.fireos", "bool", "config_amazonusagestats_record_usage_metrics", false);
        XResources.setSystemWideReplacement("amazon.fireos", "bool", "config_amazonusagestats_record_network_metrics", false);
        XResources.setSystemWideReplacement("amazon.fireos", "bool", "config_amazonusagestats_record_user_presence_metrics", false);
        XResources.setSystemWideReplacement("amazon.fireos", "bool", "config_amazonusagestats_process_screen_events", false);
        XResources.setSystemWideReplacement("amazon.fireos", "bool", "config_amazonusagestats_process_keyguard_events", false);
        XResources.setSystemWideReplacement("amazon.fireos", "bool", "config_amazonusagestats_process_dream_events", false);
        XResources.setSystemWideReplacement("amazon.fireos", "bool", "config_amazonusagestats_amazon_app_collection", false);
        XResources.setSystemWideReplacement("amazon.fireos", "bool", "config_amazonusagestats_sideloaded_app_collection", false);
        XResources.setSystemWideReplacement("amazon.fireos", "bool", "config_amazonusagestats_usage_collection_setting", false);
        XResources.setSystemWideReplacement("amazon.fireos", "bool", "config_amazonusagestats_device_no_rtc", false);
        XResources.setSystemWideReplacement("amazon.fireos", "bool", "config_amazonusagestats_headless_network_retry", false);
        XResources.setSystemWideReplacement("amazon.fireos", "bool", "config_amazonusagestats_process_user_present", false);
        XResources.setSystemWideReplacement("amazon.fireos", "bool", "config_amazonusagestats_process_device_mode", false);
        XResources.setSystemWideReplacement("amazon.fireos", "bool", "config_amazonusagestats_process_total_usage", false);
        XResources.setSystemWideReplacement("amazon.fireos", "bool", "config_amazonusagestats_process_user_input", false);
        XResources.setSystemWideReplacement("amazon.fireos", "bool", "config_amazonusagestats_protometrics_globally_enabled", false);
        XResources.setSystemWideReplacement("amazon.fireos", "bool", "config_amazonprofileservice_postotaflow_enabled", false);
        XResources.setSystemWideReplacement("amazon.fireos", "bool", "config_amazonprofileservice_powertoinput_enabled", false);
        XResources.setSystemWideReplacement("amazon.fireos", "bool", "def_amzpackagemanager_installer_source_adb_blocked", false);
        // Launcher OOM Adjust
        XResources.setSystemWideReplacement("amazon.fireos", "array", "config_amazonoomadjpolicy_homeAdjProcNames", new String[]{"com.tv.leanback.launcher", "com.amazon.tv.launcher", "com.amazon.ags.app"});
        // Hook Power Off Layout amazonshutdownmessage_activity_powering_off
        // <LinearLayout
        //	android:gravity="center_horizontal"
        //	android:orientation="vertical"
        //	android:background="#ff000000"
        //	android:paddingLeft="@android:dimen/config_inCallNotificationVolume"
        //	android:paddingRight="@android:dimen/config_inCallNotificationVolume"
        //	android:layout_width="fill_parent"
        //	android:layout_height="fill_parent"
        //	xmlns:android="http://schemas.android.com/apk/res/android">
        //	<TextView
        //		android:textAppearance="?android:textAppearanceSmall"
        //		android:textColor="#ffffffff"
        //		android:layout_gravity="center_horizontal"
        //		android:id="@id/power_off_message"
        //		android:paddingTop="@android:dimen/config_inCallNotificationVolume"
        //		android:paddingBottom="@android:dimen/config_inCallNotificationVolume"
        //		android:layout_width="wrap_content"
        //		android:layout_height="wrap_content"
        //		android:fontFamily="helvetica_lt_75_bold" />
        // </LinearLayout>
        XResources.hookSystemWideLayout("amazon.fireos", "layout",
                "amazonshutdownmessage_activity_powering_off", new XC_LayoutInflated() {
                    @Override
                    public void handleLayoutInflated(LayoutInflatedParam liparam) throws Throwable {
                        if (BuildConfig.DEBUG)
                            Log.d(TAG, "### initZygote for amazonshutdownmessage_activity_powering_off");
                        // Root: fully transparent, no background of its own
                        liparam.view.setBackground(null);
                        // Text: style only
                        TextView poweroff = (TextView) liparam.view.findViewById(
                                liparam.res.getIdentifier("power_off_message", "id", "amazon.fireos"));
                        poweroff.setTextColor(Color.parseColor("#FFA724"));
                        poweroff.setTextSize(20.0f);
                        poweroff.setPadding(48, 48, 48, 48); // 48
                        poweroff.setTypeface(Typeface.create("helvetica_ne_lt_45_lt", Typeface.NORMAL));
                        // Draw the single rounded card on the DecorView, inset from screen edges
                        liparam.view.post(new Runnable() {
                            @Override
                            public void run() {
                                ViewParent p = liparam.view.getParent();
                                View decor = liparam.view;
                                while (p instanceof View) {
                                    decor = (View) p;
                                    p = decor.getParent();
                                }
                                float density = liparam.view.getResources().getDisplayMetrics().density;
                                int inset = (int) (160 * density + 0.5f); // 160dp: configurable inset from screen edges
                                GradientDrawable card = new GradientDrawable();
                                card.setShape(GradientDrawable.RECTANGLE);
                                card.setColor(Color.parseColor("#F5000000")); // 95% F22D2F31
                                card.setCornerRadius(8 * density);
                                card.setStroke((int) (2 * density), Color.parseColor("#04FFFFFF"));
                                // Outside the inset: transparent. Inside: the rounded card.
                                decor.setBackground(new InsetDrawable(card, inset, inset, inset, inset));
                            }
                        });
                    }
                });
    }
}