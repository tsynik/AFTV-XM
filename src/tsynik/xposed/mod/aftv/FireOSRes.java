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

public class FireOSRes implements IXposedHookZygoteInit {
    private String MODULE_PATH;
    private static final String TAG = "FireOSRes";

    @Override
    public void initZygote(StartupParam startupParam) throws Throwable {
        // System Wide Resources
        MODULE_PATH = startupParam.modulePath;
        XModuleResources modRes = XModuleResources.createInstance(MODULE_PATH, null);
        String locale = getSystemLocale();

        // Avoid $(pn) strings
        if (locale != null && locale.startsWith("be")) {
            setStringReplacement(modRes, "amazonshutdownmessage_power_off_message", R.string.amazonshutdownmessage_power_off_message_be);
            setStringReplacement(modRes, "def_cod_notif_description",R.string.def_cod_notif_description_be);
            setStringReplacement(modRes, "def_cod_notif_title",R.string.def_cod_notif_title_be);
            setStringReplacement(modRes, "def_datamonitoring_limit_header",R.string.def_datamonitoring_limit_header_be);
            setStringReplacement(modRes, "def_datamonitoring_warning_reached",R.string.def_datamonitoring_warning_reached_be);
            setStringReplacement(modRes, "input_lock_notif_body",R.string.input_lock_notif_body_be);
            setStringReplacement(modRes, "input_lock_notif_title",R.string.input_lock_notif_title_be);
            setStringReplacement(modRes, "input_unlock_notif_title",R.string.input_unlock_notif_title_be);
            setStringReplacement(modRes, "log_upload_text",R.string.log_upload_text_be);
            setStringReplacement(modRes, "log_upload_title",R.string.log_upload_title_be);
            setStringReplacement(modRes, "temperatureobserver_thermalWarningText",R.string.temperatureobserver_thermalWarningText_be);
            setStringReplacement(modRes, "thermal_warning_cool_down",R.string.thermal_warning_cool_down_be);
            setStringReplacement(modRes, "thermal_warning_device_hot",R.string.thermal_warning_device_hot_be);
            setStringReplacement(modRes, "troubleshoot_new_title",R.string.troubleshoot_new_title_be);
            setStringReplacement(modRes, "troubleshoot_line_1",R.string.troubleshoot_line_1_be);
            setStringReplacement(modRes, "troubleshoot_line_2",R.string.troubleshoot_line_2_be);
            setStringReplacement(modRes, "troubleshoot_title",R.string.troubleshoot_title_be);
            setStringReplacement(modRes, "troubleshoot_line1",R.string.troubleshoot_line1_be);
            setStringReplacement(modRes, "troubleshoot_line2",R.string.troubleshoot_line2_be);
            setStringReplacement(modRes, "troubleshoot_line3",R.string.troubleshoot_line3_be);
            setStringReplacement(modRes, "troubleshoot_line4",R.string.troubleshoot_line4_be);
            setStringReplacement(modRes, "troubleshoot_line5",R.string.troubleshoot_line5_be);
            setStringReplacement(modRes, "troubleshoot_line6",R.string.troubleshoot_line6_be);
            setStringReplacement(modRes, "troubleshoot_line7",R.string.troubleshoot_line7_be);
        } else if (locale != null && locale.startsWith("el")) {
            setStringReplacement(modRes, "amazonshutdownmessage_power_off_message", R.string.amazonshutdownmessage_power_off_message_el);
        } else if (locale != null && locale.startsWith("fi")) {
            setStringReplacement(modRes, "amazonshutdownmessage_power_off_message", R.string.amazonshutdownmessage_power_off_message_fi);
        } else if (locale != null && locale.startsWith("hu")) {
            setStringReplacement(modRes, "amazonshutdownmessage_power_off_message", R.string.amazonshutdownmessage_power_off_message_hu);
        } else if (locale != null && locale.startsWith("ru")) {
            setStringReplacement(modRes, "amazonshutdownmessage_power_off_message", R.string.amazonshutdownmessage_power_off_message_ru);
            setStringReplacement(modRes, "def_cod_notif_description",R.string.def_cod_notif_description_ru);
            setStringReplacement(modRes, "def_cod_notif_title",R.string.def_cod_notif_title_ru);
            setStringReplacement(modRes, "def_datamonitoring_limit_header",R.string.def_datamonitoring_limit_header_ru);
            setStringReplacement(modRes, "def_datamonitoring_warning_reached",R.string.def_datamonitoring_warning_reached_ru);
            setStringReplacement(modRes, "input_lock_notif_body",R.string.input_lock_notif_body_ru);
            setStringReplacement(modRes, "input_lock_notif_title",R.string.input_lock_notif_title_ru);
            setStringReplacement(modRes, "input_unlock_notif_title",R.string.input_unlock_notif_title_ru);
            setStringReplacement(modRes, "log_upload_text",R.string.log_upload_text_ru);
            setStringReplacement(modRes, "log_upload_title",R.string.log_upload_title_ru);
            setStringReplacement(modRes, "temperatureobserver_thermalWarningText",R.string.temperatureobserver_thermalWarningText_ru);
            setStringReplacement(modRes, "thermal_warning_cool_down",R.string.thermal_warning_cool_down_ru);
            setStringReplacement(modRes, "thermal_warning_device_hot",R.string.thermal_warning_device_hot_ru);
            setStringReplacement(modRes, "troubleshoot_new_title",R.string.troubleshoot_new_title_ru);
            setStringReplacement(modRes, "troubleshoot_line_1",R.string.troubleshoot_line_1_ru);
            setStringReplacement(modRes, "troubleshoot_line_2",R.string.troubleshoot_line_2_ru);
            setStringReplacement(modRes, "troubleshoot_title",R.string.troubleshoot_title_ru);
            setStringReplacement(modRes, "troubleshoot_line1",R.string.troubleshoot_line1_ru);
            setStringReplacement(modRes, "troubleshoot_line2",R.string.troubleshoot_line2_ru);
            setStringReplacement(modRes, "troubleshoot_line3",R.string.troubleshoot_line3_ru);
            setStringReplacement(modRes, "troubleshoot_line4",R.string.troubleshoot_line4_ru);
            setStringReplacement(modRes, "troubleshoot_line5",R.string.troubleshoot_line5_ru);
            setStringReplacement(modRes, "troubleshoot_line6",R.string.troubleshoot_line6_ru);
            setStringReplacement(modRes, "troubleshoot_line7",R.string.troubleshoot_line7_ru);
        } else if (locale != null && locale.startsWith("sl")) {
            setStringReplacement(modRes, "amazonshutdownmessage_power_off_message", R.string.amazonshutdownmessage_power_off_message_sl);
        } else if (locale != null && locale.startsWith("uk")) {
            setStringReplacement(modRes, "amazonshutdownmessage_power_off_message", R.string.amazonshutdownmessage_power_off_message_uk);
            setStringReplacement(modRes, "def_cod_notif_description",R.string.def_cod_notif_description_uk);
            setStringReplacement(modRes, "def_cod_notif_title",R.string.def_cod_notif_title_uk);
            setStringReplacement(modRes, "def_datamonitoring_limit_header",R.string.def_datamonitoring_limit_header_uk);
            setStringReplacement(modRes, "def_datamonitoring_warning_reached",R.string.def_datamonitoring_warning_reached_uk);
            setStringReplacement(modRes, "input_lock_notif_body",R.string.input_lock_notif_body_uk);
            setStringReplacement(modRes, "input_lock_notif_title",R.string.input_lock_notif_title_uk);
            setStringReplacement(modRes, "input_unlock_notif_title",R.string.input_unlock_notif_title_uk);
            setStringReplacement(modRes, "log_upload_text",R.string.log_upload_text_uk);
            setStringReplacement(modRes, "log_upload_title",R.string.log_upload_title_uk);
            setStringReplacement(modRes, "temperatureobserver_thermalWarningText",R.string.temperatureobserver_thermalWarningText_uk);
            setStringReplacement(modRes, "thermal_warning_cool_down",R.string.thermal_warning_cool_down_uk);
            setStringReplacement(modRes, "thermal_warning_device_hot",R.string.thermal_warning_device_hot_uk);
            setStringReplacement(modRes, "troubleshoot_new_title",R.string.troubleshoot_new_title_uk);
            setStringReplacement(modRes, "troubleshoot_line_1",R.string.troubleshoot_line_1_uk);
            setStringReplacement(modRes, "troubleshoot_line_2",R.string.troubleshoot_line_2_uk);
            setStringReplacement(modRes, "troubleshoot_title",R.string.troubleshoot_title_uk);
            setStringReplacement(modRes, "troubleshoot_line1",R.string.troubleshoot_line1_uk);
            setStringReplacement(modRes, "troubleshoot_line2",R.string.troubleshoot_line2_uk);
            setStringReplacement(modRes, "troubleshoot_line3",R.string.troubleshoot_line3_uk);
            setStringReplacement(modRes, "troubleshoot_line4",R.string.troubleshoot_line4_uk);
            setStringReplacement(modRes, "troubleshoot_line5",R.string.troubleshoot_line5_uk);
            setStringReplacement(modRes, "troubleshoot_line6",R.string.troubleshoot_line6_uk);
            setStringReplacement(modRes, "troubleshoot_line7",R.string.troubleshoot_line7_uk);
        } else if (locale != null && locale.startsWith("uz")) {
            setStringReplacement(modRes, "amazonshutdownmessage_power_off_message", R.string.amazonshutdownmessage_power_off_message_uz);
            setStringReplacement(modRes, "def_cod_notif_description",R.string.def_cod_notif_description_uz);
            setStringReplacement(modRes, "def_cod_notif_title",R.string.def_cod_notif_title_uz);
            setStringReplacement(modRes, "def_datamonitoring_limit_header",R.string.def_datamonitoring_limit_header_uz);
            setStringReplacement(modRes, "def_datamonitoring_warning_reached",R.string.def_datamonitoring_warning_reached_uz);
            setStringReplacement(modRes, "input_lock_notif_body",R.string.input_lock_notif_body_uz);
            setStringReplacement(modRes, "input_lock_notif_title",R.string.input_lock_notif_title_uz);
            setStringReplacement(modRes, "input_unlock_notif_title",R.string.input_unlock_notif_title_uz);
            setStringReplacement(modRes, "log_upload_text",R.string.log_upload_text_uz);
            setStringReplacement(modRes, "log_upload_title",R.string.log_upload_title_uz);
            setStringReplacement(modRes, "temperatureobserver_thermalWarningText",R.string.temperatureobserver_thermalWarningText_uz);
            setStringReplacement(modRes, "thermal_warning_cool_down",R.string.thermal_warning_cool_down_uz);
            setStringReplacement(modRes, "thermal_warning_device_hot",R.string.thermal_warning_device_hot_uz);
            setStringReplacement(modRes, "troubleshoot_new_title",R.string.troubleshoot_new_title_uz);
            setStringReplacement(modRes, "troubleshoot_line_1",R.string.troubleshoot_line_1_uz);
            setStringReplacement(modRes, "troubleshoot_line_2",R.string.troubleshoot_line_2_uz);
            setStringReplacement(modRes, "troubleshoot_title",R.string.troubleshoot_title_uz);
            setStringReplacement(modRes, "troubleshoot_line1",R.string.troubleshoot_line1_uz);
            setStringReplacement(modRes, "troubleshoot_line2",R.string.troubleshoot_line2_uz);
            setStringReplacement(modRes, "troubleshoot_line3",R.string.troubleshoot_line3_uz);
            setStringReplacement(modRes, "troubleshoot_line4",R.string.troubleshoot_line4_uz);
            setStringReplacement(modRes, "troubleshoot_line5",R.string.troubleshoot_line5_uz);
            setStringReplacement(modRes, "troubleshoot_line6",R.string.troubleshoot_line6_uz);
            setStringReplacement(modRes, "troubleshoot_line7",R.string.troubleshoot_line7_uz);
        }

        // Fix [unknown device] in fireos-res for el, fi, hu, ru, sl locales
        int i18n_pn_generational_resId;
        int i18n_pn_generic_resId;
        if (locale != null && locale.startsWith("el")) {
            i18n_pn_generational_resId = R.string.i18n_pn_generational_el;
            i18n_pn_generic_resId = R.string.i18n_pn_generic_el;
        } else if (locale != null && locale.startsWith("fi")) {
            i18n_pn_generational_resId = R.string.i18n_pn_generational_fi;
            i18n_pn_generic_resId = R.string.i18n_pn_generic_fi;
        } else if (locale != null && locale.startsWith("hu")) {
            i18n_pn_generational_resId = R.string.i18n_pn_generational_hu;
            i18n_pn_generic_resId = R.string.i18n_pn_generic_hu;
        } else if (locale != null && locale.startsWith("ru")) {
            i18n_pn_generational_resId = R.string.i18n_pn_generational_ru;
            i18n_pn_generic_resId = R.string.i18n_pn_generic_ru;
        } else if (locale != null && locale.startsWith("sl")) {
            i18n_pn_generational_resId = R.string.i18n_pn_generational_sl;
            i18n_pn_generic_resId = R.string.i18n_pn_generic_sl;
        } else {
            i18n_pn_generational_resId = R.string.i18n_pn_generational;
            i18n_pn_generic_resId = R.string.i18n_pn_generic;
        }
        setStringReplacement(modRes, "i18n_pn_generic", i18n_pn_generic_resId);
        setStringReplacement(modRes, "i18n_pn_short", R.string.i18n_pn_short);
        setStringReplacement(modRes, "i18n_pn_medium", R.string.i18n_pn_medium);
        setStringReplacement(modRes, "i18n_pn_long", R.string.i18n_pn_long);
        setStringReplacement(modRes, "i18n_pn_full", R.string.i18n_pn_full);
        setStringReplacement(modRes, "i18n_pn_generational", i18n_pn_generational_resId);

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

    private String getSystemLocale() {
        try {
            Class<?> sp = Class.forName("android.os.SystemProperties");
            java.lang.reflect.Method get = sp.getMethod("get", String.class);
            String locale = (String) get.invoke(null, "persist.sys.locale");
            if (locale != null && !locale.isEmpty()) {
                return locale; // e.g. "zh-CN", "en-US"
            }
            // Fallback: older Android versions may use persist.sys.language/country
            String lang = (String) get.invoke(null, "persist.sys.language");
            String country = (String) get.invoke(null, "persist.sys.country");
            if (lang != null && !lang.isEmpty()) {
                return country != null && !country.isEmpty()
                        ? lang + "-" + country : lang;
            }
        } catch (Throwable t) {
            Log.w(TAG, "getSystemLocale failed: " + t);
        }
        return null;
    }
}