package tsynik.xposed.mod.aftv;

import android.annotation.SuppressLint;
import android.app.AndroidAppHelper;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.content.res.XModuleResources;
import android.content.res.XResources;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.io.File;
import java.util.Locale;

import de.robv.android.xposed.IXposedHookInitPackageResources;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.IXposedHookZygoteInit;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_InitPackageResources;
import de.robv.android.xposed.callbacks.XC_LayoutInflated;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

public class KatnissMod implements IXposedHookZygoteInit, IXposedHookInitPackageResources, IXposedHookLoadPackage {
    // Target:
    // android:versionCode="7200019"
    // android:versionName="2.2.0.138699360"
    private static final String T_PACKAGE = "com.google.android.katniss";
    private static final int T_PACKAGE_VC = 7200019;
    private static final String TAG = "KatnissMod";
    private static final String YT_PKG = "com.google.android.youtube.tv";
    private static final String MODULE_PKG = "tsynik.xposed.mod.aftv";
    private static String MODULE_PATH;
    private static volatile boolean sVersionChecked = false;
    private static volatile boolean sVersionSupported = false;

    @Override
    public void initZygote(StartupParam startupParam) throws Throwable {
        MODULE_PATH = startupParam.modulePath;
    }

    @Override
    public void handleLoadPackage(LoadPackageParam lpparam) throws Throwable {
        if (!lpparam.packageName.equals(T_PACKAGE)) return;

        try { // Katniss version check
            int vc = getVersionCodeFromApk(lpparam.appInfo.sourceDir);
            if (BuildConfig.DEBUG)
                Log.d(TAG, "Got version code " + vc);
            sVersionSupported = (vc == T_PACKAGE_VC);
        } catch (Throwable t) {
            sVersionSupported = true;
        }
        sVersionChecked = true;

        if (sVersionChecked && sVersionSupported) {
            Resources modRes = XModuleResources.createInstance(MODULE_PATH, null);
            int resId = modRes.getIdentifier("youtube", "drawable", MODULE_PKG);
            Drawable drawable = null;
            if (resId != 0) {
                drawable = modRes.getDrawable(resId, null);
            }
            hookCacheBle(lpparam.classLoader);
            hookAddYoutubeSwitch(lpparam.classLoader, drawable);
            hookHideYoutubeRow(lpparam.classLoader);
        }

        // material_grey_300 #ffe0e0e0
        // material_grey_400 #ffd7d7d7
        // material_grey_500 ff8d8d8d
        // FF555555 -> @color/search_text_color (material_grey_400 #ffd7d7d7)
        // B2555555 -> @color/search_text_color_70 (b2d7d7d7)
        // FF888888 (lb_grey) -> @color/search_subtext_color (material_grey_500 ff8d8d8d)
        try { // direct TextColors hack
            XC_MethodHook colorHook = new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                    Object arg = param.args[0];
                    if (arg instanceof Integer) {
                        int color = (Integer) arg;
                        if (color == 0xFF555555) {
                            param.args[0] = Color.parseColor("#ffd7d7d7");
                        } else if (color == 0xB2555555) {
                            param.args[0] = Color.parseColor("#b2d7d7d7");
                        } else if (color == 0xFF888888) {
                            param.args[0] = Color.parseColor("#ff8d8d8d");
                        }
                    } else if (arg instanceof android.content.res.ColorStateList) {
                        android.content.res.ColorStateList csl =
                                (android.content.res.ColorStateList) arg;
                        int color = csl.getDefaultColor();
                        if (color == 0xFF555555) {
                            param.args[0] = android.content.res.ColorStateList.valueOf(
                                    Color.parseColor("#ffd7d7d7"));
                        } else if (color == 0xB2555555) {
                            param.args[0] = android.content.res.ColorStateList.valueOf(
                                    Color.parseColor("#b2d7d7d7"));
                        } else if (color == 0xFF888888) {
                            param.args[0] = android.content.res.ColorStateList.valueOf(
                                    Color.parseColor("#ff8d8d8d"));
                        }
                    }
                }
            };
            XposedHelpers.findAndHookMethod(TextView.class, "setTextColor",
                    int.class, colorHook);
            XposedHelpers.findAndHookMethod(TextView.class, "setTextColor",
                    android.content.res.ColorStateList.class, colorHook);
        } catch (Throwable t) {
            Log.w(TAG, "setTextColor color hooks failed: " + t);
        }

        try { // rounded corners for browse items (bhd)
            XposedHelpers.findAndHookConstructor(
                    "bhd",
                    lpparam.classLoader,
                    Context.class, int.class,
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                            ViewGroup vg = (ViewGroup) param.thisObject;
                            float density = vg.getResources().getDisplayMetrics().density;
                            // background with rounded corners
                            GradientDrawable bg = new GradientDrawable();
                            bg.setShape(GradientDrawable.RECTANGLE);
                            bg.setColor(Color.parseColor("#ff263239"));
                            bg.setCornerRadius(4 * density); // 4 dp
                            vg.setBackground(bg);
                            // foreground stroke
                            GradientDrawable fg = new GradientDrawable();
                            fg.setShape(GradientDrawable.RECTANGLE);
                            fg.setColor(Color.TRANSPARENT);
                            fg.setCornerRadius(4 * density); // 4 dp
                            fg.setStroke((int) (1 * density), Color.parseColor("#05ffffff"));
                            XposedHelpers.callMethod(vg, "setForeground", fg);
                            // setClipToOutline is API 21+, not in API 19 android.jar
                            XposedHelpers.callMethod(vg, "setClipToOutline", true);
                        }
                    });
        } catch (Throwable t) {
            Log.w(TAG, "bhd constructor hook failed: " + t);
        }

        try { // disable writes the unstable counter, or ble.c - the unstable app key check, true if NOT unstable
            XposedBridge.hookAllMethods(XposedHelpers.findClass("ble", lpparam.classLoader), "b",
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            if (param.args.length == 2 && param.args[0] instanceof String) {
                                param.setResult(null); // skip — don't write unstable: key
                            }
                        }
                    });
        } catch (Throwable t) {
            Log.w(TAG, "ble constructor hook failed: " + t);
        }
    }

    @Override
    public void handleInitPackageResources(
            XC_InitPackageResources.InitPackageResourcesParam resparam) throws Throwable {
        if (!resparam.packageName.equals(T_PACKAGE))
            return;

        if (sVersionChecked && !sVersionSupported) {
            Log.w(TAG, "Unsupported Katniss version, skipping overlays.");
            return;
        }

        if (BuildConfig.DEBUG)
            Log.d(TAG, "### handleInitPackageResources called for: " + resparam.packageName);

        XModuleResources modRes =
                XModuleResources.createInstance(MODULE_PATH, resparam.res);

        // ---- update RU strings ----
        if (isRussianLocale(resparam.res)) {
            replaceIfExists(resparam, "string", "today", modRes.getString(R.string.today));
            replaceIfExists(resparam, "string", "weather_card_humidity", modRes.getString(R.string.weather_card_humidity));
            replaceIfExists(resparam, "string", "weather_card_wind", modRes.getString(R.string.weather_card_wind));
        } else {
            if (BuildConfig.DEBUG)
                Log.d(TAG, "### handleInitPackageResources: skip locale strings");
        }

        // ---- drawable replacement (guarded, since app_icon may be renamed) ----
        replaceIfExists(resparam, "drawable", "ic_search_default", modRes.fwd(R.drawable.ic_search_default));
        // ---- background dimmer (static forward)
        // replaceIfExists(resparam, "layout", "search_background", modRes.fwd(R.layout.search_background));
        // ---- colors ----
        // 2d2f31: amazon_primary, 1a1a1a: amazon_primarydark,  fda50f: amazon orange
        // F5 -96%, FA - 98%, FC - 99
        replaceIfExists(resparam, "color", "card_bg_background_color", "#f5263239");
        replaceIfExists(resparam, "color", "card_bg_background_color_opaque", "#ff263239");
        replaceIfExists(resparam, "color", "card_bg_background_color_transparent", "#00263239");
        replaceIfExists(resparam, "color", "card_grid_text", "#ff303030"); // material_grey_850 [ff303030]
        replaceIfExists(resparam, "color", "card_light_text", "#ff757575"); // material_grey_600 [ff757575]
        replaceIfExists(resparam, "color", "card_text", "#ff8d8d8d"); // material_grey_500 [ff8d8d8d]
        replaceIfExists(resparam, "color", "card_title_text", "#ff707070"); // material_grey_650 [ff707070]
        replaceIfExists(resparam, "color", "entity_detail_rating_title_color", "#ffd7d7d7"); // material_grey_400 [ff555555]
        replaceIfExists(resparam, "color", "lb_background_protection", "#90000000"); // [99000000]
        replaceIfExists(resparam, "color", "search_box_hint_text_color", "#80d7d7d7"); // [66222222]
        replaceIfExists(resparam, "color", "search_item_background_color", "#ff263239"); // ff263239 [ffeeeeee]
        // main search panel color
        replaceIfExists(resparam, "color", "search_overlay_upper_bg_color", "#ff263239"); // ff263239 [ffeeeeee]
        replaceIfExists(resparam, "color", "search_text_big_hint_color", "#80d7d7d7");
        replaceIfExists(resparam, "color", "search_text_editing_color", "#ffd7d7d7");
        replaceIfExists(resparam, "color", "search_text_pending_color", "#b2d7d7d7");
        replaceIfExists(resparam, "color", "search_text_primary_color", "#ffe0e0e0"); // [ff444444]
        replaceIfExists(resparam, "color", "sport_card_text_dark", "#ffd7d7d7"); // material_grey_400 [ff555555]
        replaceIfExists(resparam, "color", "sport_card_text_light", "#ff8d8d8d"); // material_grey_500 [ff888888]
        // this is semi-transparent dim over whole screen under search bar
        replaceIfExists(resparam, "color", "overlay_background", "#90000000"); // [cc000000] - 80% black
        // Colors actually used by search_bar.xml
//        replaceIfExists(resparam, "color", "search_box_hint_text_color", "#ffe0e0e0"); [66222222]
//        replaceIfExists(resparam, "color", "search_text_display_color", "#ffe0e0e0"); [ffeeeeee]
//        replaceIfExists(resparam, "color", "search_text_small_query_hint_color", "#80d7d7d7"); // [80eeeeee]
//        replaceIfExists(resparam, "color", "search_text_small_user_action_hint_color", "#ffd7d7d7"); // [ffeeeeee]
        // Theme-referenced colors
//        replaceIfExists(resparam, "color", "card_text_primary_color", "#ffd7d7d7");
//        replaceIfExists(resparam, "color", "card_text_primary_color_half_alpha", "#e6d7d7d7");
//        replaceIfExists(resparam, "color", "card_text_secondary_color", "#ffb0b0b0");
//        replaceIfExists(resparam, "color", "search_result_text_color", "#ffe0e0e0");
//        replaceIfExists(resparam, "color", "search_bar_background", "#ff263239");
        // ---- dimens ----
        // replaceDimenIfExists(resparam, "abc_switch_padding", 0f, TypedValue.COMPLEX_UNIT_DIP);
        replaceDimenIfExists(resparam, "entity_details_title_big_font", 34f, TypedValue.COMPLEX_UNIT_SP);
        replaceDimenIfExists(resparam, "lb_action_button_corner_radius", 4.0f, TypedValue.COMPLEX_UNIT_DIP);
        replaceDimenIfExists(resparam, "search_bar_prompt_text_margin_top", 64f, TypedValue.COMPLEX_UNIT_DIP); // 64dp
        replaceDimenIfExists(resparam, "search_top_opaque_overlay_height_keyboard", 110f, TypedValue.COMPLEX_UNIT_DIP);
        replaceDimenIfExists(resparam, "search_top_opaque_overlay_height_voice", 110f, TypedValue.COMPLEX_UNIT_DIP);
        replaceDimenIfExists(resparam, "simple_answer_text_left_right_padding", 50f, TypedValue.COMPLEX_UNIT_DIP);
        replaceDimenIfExists(resparam, "search_result_item_description_text_size", 12f, TypedValue.COMPLEX_UNIT_SP);
        replaceDimenIfExists(resparam, "search_help_image_max_height", 104f, TypedValue.COMPLEX_UNIT_DIP);
        replaceDimenIfExists(resparam, "search_help_image_max_width", 104f, TypedValue.COMPLEX_UNIT_DIP);

        // add screen background dimmer (same as lb_background_protection)
        int bgLayoutId = resparam.res.getIdentifier("search_background", "layout", T_PACKAGE);
        if (bgLayoutId != 0) {
            resparam.res.hookLayout(T_PACKAGE, "layout", "search_background",
                    new XC_LayoutInflated() {
                        @Override
                        public void handleLayoutInflated(LayoutInflatedParam liparam) throws Throwable {
                            if (BuildConfig.DEBUG)
                                Log.d(TAG, "### layout inflated: search_background");
                            ViewGroup root = (ViewGroup) liparam.view;
                            View dim = new View(liparam.view.getContext());
                            dim.setBackgroundColor(Color.parseColor("#90000000"));
                            root.addView(dim);
                            ViewGroup.LayoutParams lp = dim.getLayoutParams();
                            lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
                            lp.height = ViewGroup.LayoutParams.MATCH_PARENT;
                            dim.setLayoutParams(lp);
                        }
                    });
        }
        // make search bar thin
        int layoutId = resparam.res.getIdentifier("search_bar", "layout", T_PACKAGE);
        if (layoutId == 0) {
            Log.w(TAG, "layout 'search_bar' not found in " + T_PACKAGE + ", skipping hookLayout");
        } else {
            resparam.res.hookLayout(T_PACKAGE, "layout", "search_bar",
                    new XC_LayoutInflated() {
                        @Override
                        public void handleLayoutInflated(LayoutInflatedParam liparam) throws Throwable {
                            if (BuildConfig.DEBUG)
                                Log.d(TAG, "### layout inflated: search_bar");
                            liparam.view.post(new Runnable() {
                                @Override
                                public void run() {
                                    // Position the view in the panel as search_bar_prompt_text_margin_top in XML
                                    View speakPrompt = liparam.view.findViewById(
                                            liparam.res.getIdentifier("speak_prompt", "id", T_PACKAGE));
                                    if (speakPrompt != null) {
                                        float density = liparam.view.getResources().getDisplayMetrics().density;
                                        ViewGroup.MarginLayoutParams lp =
                                                (ViewGroup.MarginLayoutParams) speakPrompt.getLayoutParams();
                                        lp.topMargin = (int) (64 * density + 0.5f); // 64dp
                                        speakPrompt.setLayoutParams(lp);
                                    }
                                    // Move mic dots up
                                    View logoView = liparam.view.findViewById(
                                            liparam.res.getIdentifier("logo_view", "id", T_PACKAGE));
                                    if (logoView != null) {
                                        float density = liparam.view.getResources().getDisplayMetrics().density;
                                        logoView.setTranslationY(-24 * density);
                                    }
                                }
                            });
                        }
                    });
        }
    }

    private static int getVersionCodeFromApk(String apkPath) {
        try {
            @SuppressLint("PrivateApi") Class<?> parserCls = Class.forName("android.content.pm.PackageParser");
            Object parser = parserCls.newInstance();
            Object pkg = parserCls.getMethod("parsePackage", File.class, int.class)
                    .invoke(parser, new File(apkPath), 0);
            return (int) pkg.getClass().getField("mVersionCode").get(pkg);
        } catch (Throwable t) {
            return -1;
        }
    }

    /**
     * Replace a resource only if it actually exists in the target package.
     * A missing name logs a warning and is skipped instead of throwing
     * Resources.NotFoundException and aborting the rest of the method.
     */
    private void replaceIfExists(
            XC_InitPackageResources.InitPackageResourcesParam resparam,
            String type, String name, Object value) {
        int id = resparam.res.getIdentifier(name, type, T_PACKAGE);
        if (id == 0) {
            Log.w(TAG, "resource not found: " + type + "/" + name
                    + " in " + T_PACKAGE + " — skipped");
            return;
        }
        Object replacement = value;
        if ("color".equals(type) && value instanceof String) {
            try {
                replacement = Color.parseColor((String) value);
            } catch (Throwable t) {
                Log.w(TAG, "invalid color string for " + name + ": " + value);
                return;
            }
        }
        try {
            resparam.res.setReplacement(T_PACKAGE, type, name, replacement);
        } catch (Throwable t) {
            Log.w(TAG, "setReplacement failed for " + type + "/" + name + ": " + t);
        }
    }

    private void replaceDimenIfExists(
            XC_InitPackageResources.InitPackageResourcesParam resparam,
            String name, float value, int unit) {
        int id = resparam.res.getIdentifier(name, "dimen", T_PACKAGE);
        if (id == 0) {
            Log.w(TAG, "dimen not found: " + name);
            return;
        }
        try {
            resparam.res.setReplacement(T_PACKAGE, "dimen", name,
                    new XResources.DimensionReplacement(value, unit));
        } catch (Throwable t) {
            Log.w(TAG, "dimen replacement failed for " + name + ": " + t);
        }
    }

    private static boolean isRussianLocale(Resources res) {
        try {
            Configuration cfg = res.getConfiguration();
            Locale locale = cfg.locale;
            return locale != null && "ru".equals(locale.getLanguage());
        } catch (Throwable t) {
            return false;
        }
    }

    /*** YouTube switcher ***/
    private static volatile Object cachedBle = null;

    private static Object getBleInstance() {
        return cachedBle;
    }

    private void hookCacheBle(ClassLoader cl) {
        try {
            XposedBridge.hookAllConstructors(XposedHelpers.findClass("biy", cl), new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        if (cachedBle != null) return;
                        for (Object arg : param.args) {
                            if (arg != null && "ble".equals(arg.getClass().getName())) {
                                cachedBle = arg;
                                if (BuildConfig.DEBUG)
                                    Log.d(TAG, "cached ble from biy constructor");
                                break;
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                }
            });
            if (BuildConfig.DEBUG)
                Log.d(TAG, "hookCacheBle installed");
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": hookCacheBle failed: " + t);
        }
    }

    private void hookAddYoutubeSwitch(ClassLoader cl, Drawable icon) {
        try {
            XposedBridge.hookAllMethods(
                    XposedHelpers.findClass(
                            "com.google.android.katniss.setting.SearchableAppsPreferenceFragment", cl),
                    "c", new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            try {
                                Object screen = param.args[0];
                                if (screen == null) return;
                                //Context ctx = AndroidAppHelper.currentApplication();
                                Object manager = XposedHelpers.getObjectField(param.thisObject, "a");
                                Context ctx = (Context) XposedHelpers.getObjectField(manager, "a");
                                if (ctx == null) return;

                                Object ble = getBleInstance();
                                if (ble == null) {
                                    try {
                                        Object fBle = XposedHelpers.getObjectField(param.thisObject, "c");
                                        if (fBle != null) {
                                            cachedBle = fBle;
                                            ble = fBle;
                                        }
                                    } catch (Throwable ignored) {
                                    }
                                }

                                // getPreferenceCount() = m()
                                int count = (Integer) XposedHelpers.callMethod(screen, "m");
                                for (int i = 0; i < count; i++) {
                                    // getPreference(int) = a(int)
                                    Object p = XposedHelpers.callMethod(screen, "a",
                                            new Class[]{int.class}, i);
                                    String key = (String) XposedHelpers.getObjectField(p, "s");
                                    if (YT_PKG.equals(key)) {
                                        return;
                                    }
                                }

                                // Create SwitchPreference
                                Class<?> switchPrefClass = XposedHelpers.findClass(
                                        "android.support.v14.preference.SwitchPreference", cl);
                                Object switchPref = XposedHelpers.newInstance(switchPrefClass, ctx);

                                // Set key (field s)
                                XposedHelpers.setObjectField(switchPref, "s", YT_PKG);

                                // Set title (method b(CharSequence))
                                XposedHelpers.callMethod(switchPref, "b", "YouTube");

                                // Set checked (method e(boolean) from TwoStatePreference)
                                boolean enabled = true;
                                if (ble != null) {
                                    enabled = (Boolean) XposedHelpers.callMethod(ble, "c", YT_PKG, 0);
                                }
                                XposedHelpers.callMethod(switchPref, "e", enabled);

                                // Set listener (field n)
                                XposedHelpers.setObjectField(switchPref, "n", param.thisObject);

                                // Follow others
                                XposedHelpers.setObjectField(switchPref, "w", false);

                                // Set icon (field r = Drawable)
                                try {
                                    // Drawable icon = ctx.getPackageManager().getApplicationIcon(YT_PKG);
                                    if (icon != null) {
                                        XposedHelpers.setObjectField(switchPref, "r", icon);
                                        XposedHelpers.setObjectField(switchPref, "q", 0);
                                    }
                                } catch (Throwable t) {
                                    XposedBridge.log(TAG + ": set YouTube icon failed: " + t);
                                }

                                // Refresh the preference view (b_ = notifyChanged)
                                try {
                                    XposedHelpers.callMethod(switchPref, "b_");
                                } catch (Throwable ignored) {
                                }

                                // Place 1st (setOrder)
                                XposedHelpers.setIntField(switchPref, "o", -1);

                                // Add to screen (method b(Preference))
                                Class<?> prefClass = XposedHelpers.findClass(
                                        "android.support.v7.preference.Preference", cl);
                                XposedHelpers.callMethod(screen, "b",
                                        new Class[]{prefClass}, switchPref);

                                if (BuildConfig.DEBUG)
                                    Log.d(TAG, "added YouTube switch, enabled=" + enabled);
                            } catch (Throwable t) {
                                XposedBridge.log(TAG + ": add YouTube switch failed: " + t);
                            }
                        }
                    }
            );
            if (BuildConfig.DEBUG)
                Log.d(TAG, "hookAddYoutubeSwitch installed");
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": hookAddYoutubeSwitch failed: " + t);
        }
    }

    private void hookHideYoutubeRow(ClassLoader cl) {
        try {
            final Class<?> gmClass = XposedHelpers.findClass("gm", cl);
            final Class<?> rvClass = XposedHelpers.findClass(
                    "android.support.v7.widget.RecyclerView", cl);

            XposedBridge.hookAllMethods(XposedHelpers.findClass("gk", cl), "a",
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            try {
                                if (param.args.length != 2) return;
                                Object gm = param.args[0];
                                if (gm == null || !gmClass.isInstance(gm)) return;
                                Object viewObj = param.args[1];
                                if (!(viewObj instanceof android.view.View)) return;
                                android.view.View view = (android.view.View) viewObj;

                                Object gg = XposedHelpers.getObjectField(gm, "k");
                                if (gg == null) return;
                                Object ep = XposedHelpers.getObjectField(gg, "b");
                                if (ep == null) return;
                                String header = (String) XposedHelpers.getObjectField(ep, "a");
                                if (!"YouTube".equals(header)) return;

                                Object ble = getBleInstance();
                                if (ble == null) return;
                                boolean enabled = (Boolean) XposedHelpers.callMethod(ble, "c", YT_PKG, 0);

                                // Find the RecyclerView item (direct child of RecyclerView)
                                android.view.View v = view;
                                android.view.View parent = (android.view.View) v.getParent();
                                while (parent != null && !rvClass.isInstance(parent)) {
                                    v = parent;
                                    parent = (android.view.View) v.getParent();
                                }
                                if (v == null || parent == null || !rvClass.isInstance(parent)) {
                                    if (BuildConfig.DEBUG)
                                        Log.d(TAG, "YouTube row item view not found");
                                    return;
                                }

                                ViewGroup.LayoutParams lp = v.getLayoutParams();
                                if (lp == null) {
                                    if (BuildConfig.DEBUG)
                                        Log.d(TAG, "YouTube row has no LayoutParams");
                                    return;
                                }

                                if (!enabled) {
                                    if (lp.height != 0) {
                                        if (BuildConfig.DEBUG)
                                            Log.d(TAG, "collapsing YouTube row, orig height=" + lp.height
                                                    + " v=" + v.getClass().getName());
                                        lp.height = 0;
                                        v.setLayoutParams(lp);
                                    }
                                    v.setVisibility(android.view.View.GONE);
                                } else {
                                    if (v.getVisibility() == android.view.View.GONE) {
                                        lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                                        v.setLayoutParams(lp);
                                        v.setVisibility(android.view.View.VISIBLE);
                                        if (BuildConfig.DEBUG)
                                            Log.d(TAG, "restored YouTube row");
                                    }
                                }
                            } catch (Throwable t) {
                                XposedBridge.log(TAG + ": hide YouTube row failed: " + t);
                            }
                        }
                    }
            );
            if (BuildConfig.DEBUG)
                Log.d(TAG, "hookHideYoutubeRow installed");
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": hookHideYoutubeRow failed: " + t);
        }
    }
}