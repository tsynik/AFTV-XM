package tsynik.xposed.mod.aftv;

import android.app.AndroidAppHelper;
import android.app.SearchManager;
import android.app.SearchableInfo;
import android.content.ComponentName;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.content.res.XModuleResources;
import android.content.res.XResources;
import android.database.ContentObserver;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.io.File;
import java.util.List;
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

//import android.util.AttributeSet;

public class KatnissMod implements IXposedHookZygoteInit, IXposedHookInitPackageResources, IXposedHookLoadPackage {
    // Target:
    // android:versionCode="7200019"
    // android:versionName="2.2.0.138699360"
    private static final String T_PACKAGE = "com.google.android.katniss";
    private static final int T_PACKAGE_VC = 7200019; // 2.2
    private static final int T_PACKAGE_42 = 14000400; // 4.2
    private static final String TAG = "KatnissMod";
    private static String MODULE_PATH;
    private static volatile boolean sVersionChecked = false;
    private static volatile boolean sVersionSupported = false;

    @Override
    public void initZygote(StartupParam startupParam) throws Throwable {
        MODULE_PATH = startupParam.modulePath;
    }

    private void dumpEcoEnum(ClassLoader cl) {
        try {
            Class<?> eco = XposedHelpers.findClass("eco", cl);
            Object[] values = (Object[]) XposedHelpers.callStaticMethod(eco, "values");
            XposedBridge.log(TAG + ": === eco enum values ===");
            for (Object v : values) {
                XposedBridge.log(TAG + ":   " + v + " (ordinal="
                        + XposedHelpers.callMethod(v, "ordinal") + ")");
            }
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": dump eco failed: " + t);
        }
    }

    @Override
    public void handleLoadPackage(LoadPackageParam lpparam) throws Throwable {
        Log.d(TAG, "handleLoadPackage called, pkg=" + lpparam.packageName
                + ", process=" + lpparam.processName);
        // No security exceptions for gservices for all
        if (lpparam.packageName.equals("android")
                || lpparam.packageName.equals(T_PACKAGE)) {
            hookRegisterContentObserver(lpparam.classLoader);
        }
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

        if (lpparam.packageName.equals(T_PACKAGE) && getVersionCodeFromApk(lpparam.appInfo.sourceDir) == T_PACKAGE_42) { // 4.22
            hookHdmiService(lpparam.classLoader);
            hookFontLoading(lpparam.classLoader);
            hookEceAJ(lpparam.classLoader);
            hookMarFilter(lpparam.classLoader);
            hookMavH(lpparam.classLoader);
            hookDvl(lpparam.classLoader);
            hookDvlC(lpparam.classLoader);
            //hookPopulateAhR(lpparam.classLoader);
            //hookManL(lpparam.classLoader);
            hookManM(lpparam.classLoader);
            hookForceToggle(lpparam.classLoader);
            hookAppOnCreate(lpparam.classLoader);

            // One-time method dumps for diagnosing the search dispatch path
            hookEceListGetters(lpparam.classLoader);
//            dumpMethods(lpparam.classLoader, "dvl");
//            dumpMethods(lpparam.classLoader, "dyo");
//            dumpMethods(lpparam.classLoader, "eeo");
//            dumpMethods(lpparam.classLoader, "edb");
//            dumpMethods(lpparam.classLoader, "edc");
//            dumpMethods(lpparam.classLoader, "eco");
//            dumpMethods(lpparam.classLoader, "mar");
//            dumpMethods(lpparam.classLoader, "mav");
//            dumpMethods(lpparam.classLoader, "man");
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

        if (sVersionChecked && sVersionSupported) {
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
//            try { // superclass Framelayout, not only for browse items
//                XposedHelpers.findAndHookConstructor("cz", lpparam.classLoader,
//                        Context.class, AttributeSet.class, int.class,
//                        new XC_MethodHook() {
//                            @Override
//                            protected void afterHookedMethod(MethodHookParam param) throws Throwable {
//                                ViewGroup vg = (ViewGroup) param.thisObject;
//                                float density = vg.getResources().getDisplayMetrics().density;
//                                GradientDrawable fg = new GradientDrawable();
//                                fg.setShape(GradientDrawable.RECTANGLE);
//                                fg.setColor(Color.TRANSPARENT);
//                                fg.setCornerRadius(4 * density);
//                                fg.setStroke((int) (1 * density), Color.parseColor("#10ffffff"));
//                                XposedHelpers.callMethod(vg, "setForeground", fg);
//                                Log.d(TAG, "cz foreground set: " + fg);
//                            }
//                        });
//            } catch (Throwable t) {
//                Log.w(TAG, "cz constructor hook failed: " + t);
//            }
        }
    }

    @Override
    public void handleInitPackageResources(XC_InitPackageResources.InitPackageResourcesParam resparam) throws Throwable {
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

        // add screen backgroud dimmer (same as lb_background_protection)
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
                                    View speakPrompt = liparam.view.findViewById(
                                            liparam.res.getIdentifier("speak_prompt", "id", T_PACKAGE));
                                    if (speakPrompt != null) {
                                        float density = liparam.view.getResources().getDisplayMetrics().density;
                                        // Position the view in the panel as search_bar_prompt_text_margin_top in XML
                                        ViewGroup.MarginLayoutParams lp =
                                                (ViewGroup.MarginLayoutParams) speakPrompt.getLayoutParams();
                                        lp.topMargin = (int) (64 * density + 0.5f); // 64dp
                                        speakPrompt.setLayoutParams(lp);
                                    }
                                    // Move mic dots up
                                    View logoView = liparam.view.findViewById(
                                            liparam.res.getIdentifier("logo_view", "id", T_PACKAGE));
                                    if (logoView != null) {
                                        ViewGroup.MarginLayoutParams lp =
                                                (ViewGroup.MarginLayoutParams) logoView.getLayoutParams();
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
            Class<?> parserCls = Class.forName("android.content.pm.PackageParser");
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
            Log.w(TAG, "setReplacement failed for " + type + "/" + name
                    + ": " + t);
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
            return locale != null && "ru".equals(locale.getLanguage()); // without country
            // return locale != null && "ru".equals(locale.getLanguage()) && "RU".equals(locale.getCountry());
        } catch (Throwable t) {
            return false;
        }
    }


    /// 4.2

    private void hookRegisterContentObserver(ClassLoader cl) {
        try {
            XposedHelpers.findAndHookMethod(
                    "android.content.ContentResolver", cl,
                    "registerContentObserver",
                    Uri.class, boolean.class, ContentObserver.class, int.class,
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            Uri uri = (Uri) param.args[0];
                            if (uri == null) return;
                            String authority = uri.getAuthority();
                            if ("com.google.android.gsf.gservices".equals(authority)
                                    || "com.google.settings".equals(authority)) {
                                param.setResult(null);
                            }
                        }
                    }
            );
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": hook registerContentObserver failed: " + t);
        }
    }

    private void hookFontLoading(ClassLoader cl) {
        try {
            XposedHelpers.findAndHookMethod(
                    "android.content.res.Resources", cl,
                    "getFont", int.class,
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                        }

                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            if (param.hasThrowable()) {
                                Throwable t = param.getThrowable();
                                if (t instanceof Resources.NotFoundException) {
                                    param.setThrowable(null);
                                    param.setResult(Typeface.DEFAULT);
                                }
                            }
                        }
                    }
            );
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": hook Resources.getFont failed: " + t);
        }

        try {
            XposedHelpers.findAndHookMethod(
                    "android.content.ContentResolver", cl,
                    "query",
                    Uri.class, String[].class, String.class, String[].class, String.class,
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            Uri uri = (Uri) param.args[0];
                            if (uri != null && uri.getAuthority() != null
                                    && uri.getAuthority().contains("gms.fonts")) {
                                param.setResult(null); // 返回 null Cursor，触发 fallback
                            }
                        }
                    }
            );
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": hook gms.fonts failed: " + t);
        }
        // direct hack
        try {
            Class<?> fi = XposedHelpers.findClass("fi", cl);
            XposedBridge.hookAllMethods(fi, "f", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (param.hasThrowable()
                            && param.getThrowable() instanceof Resources.NotFoundException) {
                        param.setThrowable(null);
                        param.setResult(Typeface.DEFAULT);
                    }
                }
            });
            XposedBridge.hookAllMethods(fi, "b", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (param.hasThrowable()
                            && param.getThrowable() instanceof Resources.NotFoundException) {
                        param.setThrowable(null);
                        param.setResult(Typeface.DEFAULT);
                    }
                }
            });
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": hook fi.f/b failed: " + t);
        }

    }

    private void hookHdmiService(ClassLoader cl) {
        try {
            XposedHelpers.findAndHookMethod(
                    "android.app.ContextImpl", cl,
                    "getSystemService", String.class,
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            String name = (String) param.args[0];
                            if ("hdmi_control".equals(name)) {
                                // Return null to make Katniss think the device does not support HDMI-CEC
                                param.setResult(null);
                            }
                        }
                    }
            );
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": hook getSystemService(hdmi_control) failed: " + t);
        }
    }

    private static volatile java.util.List<Object> cachedManObjects = null;

    private void hookDvlC(ClassLoader cl) {
        try {
            XposedHelpers.findAndHookMethod("dvl", cl, "c", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        XposedBridge.log(TAG + ": dvl.c() original -> " + param.getResult());
                        // Check caller stack for dvi
                        boolean fromDvi = false;
                        for (StackTraceElement e : new Throwable().getStackTrace()) {
                            if (e.getClassName().contains("dvi")) {
                                fromDvi = true;
                                break;
                            }
                        }
                        if (fromDvi && cachedManObjects != null && !cachedManObjects.isEmpty()) {
                            XposedBridge.log(TAG + ": dvl.c() returning cached man objects, size="
                                    + cachedManObjects.size());
                            param.setResult(new java.util.ArrayList<>(cachedManObjects));
                        }
                    } catch (Throwable t) {
                        XposedBridge.log(TAG + ": dvl.c() cache failed: " + t);
                    }
                }
            });
            XposedBridge.log(TAG + ": hookDvlC installed");
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": hook dvl.c failed: " + t);
        }
    }

    private void hookEceAJ(ClassLoader cl) {
        try {
            XposedHelpers.findAndHookMethod(
                    "ech", cl, "aJ",
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            try {
                                Object result = param.getResult();
                                java.util.List<String> list = new java.util.ArrayList<>();
                                if (result instanceof java.util.List) {
                                    list.addAll((java.util.List<String>) result);
                                }
                                Context ctx = AndroidAppHelper.currentApplication();
                                if (ctx != null) {
                                    SearchManager sm = (SearchManager) ctx.getSystemService(Context.SEARCH_SERVICE);
                                    if (sm != null) {
                                        List<SearchableInfo> infos = sm.getSearchablesInGlobalSearch();
                                        if (infos != null) {
                                            for (SearchableInfo si : infos) {
                                                ComponentName cn = si.getSearchActivity();
                                                if (cn != null) {
                                                    String p = cn.getPackageName();
                                                    if (p != null && !list.contains(p)) {
                                                        list.add(p);
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                param.setResult(list);
                            } catch (Throwable t) {
                                XposedBridge.log(TAG + ": hook ece.aJ inner failed: " + t);
                            }
                        }
                    }
            );
            XposedBridge.log(TAG + ": hookEceAJ installed");
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": find ece.aJ failed: " + t);
        }
    }

    private void hookMarFilter(ClassLoader cl) {
        try {
            XposedHelpers.findAndHookMethod(
                    "maq", cl, "test", Object.class,
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            param.setResult(false);
                        }
                    }
            );
            XposedHelpers.findAndHookMethod("mar", cl, "b", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    Object result = param.getResult();
                    int size = result != null
                            ? (int) XposedHelpers.callMethod(result, "size") : 0;
                    XposedBridge.log(TAG + ": mar.b() result size = " + size);
                    for (int i = 0; i < size; i++) {
                        Object item = XposedHelpers.callMethod(result, "get", i);
                        XposedBridge.log(TAG + ":   item[" + i + "] pkg="
                                + XposedHelpers.callMethod(item, "g")
                                + " l()=" + XposedHelpers.callMethod(item, "l")
                                + " k()=" + XposedHelpers.callMethod(item, "k"));
                    }
                    for (int i = 0; i < size; i++) {
                        Object item = XposedHelpers.callMethod(result, "get", i);
                        Class<?> c = item.getClass();
                        while (c != null && c != Object.class) {
                            try {
                                java.lang.reflect.Method m = c.getDeclaredMethod("l");
                                XposedBridge.log(TAG + ":   item[" + i + "] l() declared in " + c.getName()
                                        + " -> " + m);
                                break;
                            } catch (NoSuchMethodException e) {
                                c = c.getSuperclass();
                            }
                        }
                    }
                    java.util.List<Object> cached = new java.util.ArrayList<>();
                    for (int i = 0; i < size; i++) {
                        cached.add(XposedHelpers.callMethod(result, "get", i));
                    }
                    cachedManObjects = cached;
                }
            });
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": hook mar filter failed: " + t);
        }
    }

    private void hookMavH(ClassLoader cl) {
        try {
            XposedHelpers.findAndHookMethod("mav", cl, "h", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        Context ctx = AndroidAppHelper.currentApplication();
                        if (ctx == null) return;
                        SearchManager sm = (SearchManager) ctx.getSystemService(Context.SEARCH_SERVICE);
                        if (sm == null) return;
                        List<SearchableInfo> infos = sm.getSearchablesInGlobalSearch();
                        java.util.HashSet<String> pkgs = new java.util.HashSet<>();
                        Object orig = param.getResult();
                        if (orig instanceof java.util.Set) {
                            pkgs.addAll((java.util.Set<String>) orig);
                        }
                        if (infos != null) {
                            for (SearchableInfo si : infos) {
                                ComponentName cn = si.getSearchActivity();
                                if (cn != null && cn.getPackageName() != null) {
                                    pkgs.add(cn.getPackageName());
                                }
                            }
                        }
                        param.setResult(pkgs);
                    } catch (Throwable t) {
                        XposedBridge.log(TAG + ": mav.h() inject failed: " + t);
                    }
                }
            });
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": hook mav.h failed: " + t);
        }
    }

    private void hookManL(ClassLoader cl) {
        try {
            // Replace "X" with the class name from the diagnostic log
            XposedHelpers.findAndHookMethod("man", cl, "l", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    param.setResult(false);
                }
            });
            XposedBridge.log(TAG + ": hookManL installed on man.l()");

            XposedHelpers.findAndHookMethod("man", cl, "b", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    String pkg = (String) XposedHelpers.callMethod(param.thisObject, "g");
                    XposedBridge.log(TAG + ": man.b() pkg=" + pkg + " -> " + param.getResult());
                }
            });

            XposedBridge.hookAllMethods(XposedHelpers.findClass("man", cl), "i", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    XposedBridge.log(TAG + ": man.i() -> " + param.getResult());
                }
            });

            XposedBridge.hookAllMethods(XposedHelpers.findClass("man", cl), "j", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    XposedBridge.log(TAG + ": man.j() -> " + param.getResult());
                }
            });

            XposedHelpers.findAndHookMethod("mar", cl, "f", new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    try {
                        Object b = XposedHelpers.callMethod(param.thisObject, "b");
                        int size = (int) XposedHelpers.callMethod(b, "size");
                        StringBuilder sb = new StringBuilder();
                        for (int i = 0; i < size; i++) {
                            Object item = XposedHelpers.callMethod(b, "get", i);
                            sb.append(XposedHelpers.callMethod(item, "g"))
                                    .append("(k=").append(XposedHelpers.callMethod(item, "k")).append(") ");
                        }
                        XposedBridge.log(TAG + ": mar.f() called, items: " + sb);
                    } catch (Throwable t) {
                        XposedBridge.log(TAG + ": mar.f() log failed: " + t);
                    }
                }
            });
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": hook man.l failed: " + t);
        }
    }

    private void hookManM(ClassLoader cl) {
        try {
            XposedHelpers.findAndHookMethod(
                    "man", cl, "m",
                    String.class, int.class, java.util.Map.class,
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            String pkg = (String) XposedHelpers.callMethod(param.thisObject, "g");
                            String query = (String) param.args[0];
                            XposedBridge.log(TAG + ": man.m() pkg=" + pkg
                                    + " query=" + query
                                    + " arg1=" + param.args[1]
                                    + " extras=" + param.args[2]);
                        }
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            Object cursor = param.getResult();
                            String pkg = (String) XposedHelpers.callMethod(param.thisObject, "g");
                            int count = -1;
                            if (cursor instanceof android.database.Cursor) {
                                count = ((android.database.Cursor) cursor).getCount();
                            }
                            XposedBridge.log(TAG + ": man.m() result pkg=" + pkg
                                    + " cursor=" + cursor + " count=" + count);
                        }
                    }
            );
            XposedBridge.log(TAG + ": hookManM installed");
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": hook man.m failed: " + t);
        }
    }

    private void hookPopulateAhR(ClassLoader cl) {
        try {
            XposedHelpers.findAndHookMethod(
                    "com.google.android.apps.tvsearch.preferences.fragment.searchable.SearchableAppsPreferenceFragment",
                    cl, "aJ",
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            try {
                                Object ah = XposedHelpers.getObjectField(param.thisObject, "ah");
                                Object ai = XposedHelpers.getObjectField(param.thisObject, "ai");
                                if (ai == null) return;
                                Object marResult = XposedHelpers.callMethod(ai, "b");
                                int size = marResult != null
                                        ? (int) XposedHelpers.callMethod(marResult, "size") : 0;
                                if (size <= 0) return;
                                XposedHelpers.setObjectField(ah, "r", marResult);
                                XposedBridge.log(TAG + ": aJ pre: populated ah.r with " + size + " items");
                            } catch (Throwable t) {
                                XposedBridge.log(TAG + ": aJ pre-populate failed: " + t);
                            }
                        }
                    }
            );
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": hook aJ failed: " + t);
        }
    }

    private void hookForceToggle(ClassLoader cl) {
        try {
            Class<?> prefCls = XposedHelpers.findClass("androidx.preference.Preference", cl);
            XposedHelpers.findAndHookMethod(
                    "com.google.android.apps.tvsearch.preferences.fragment.searchable.SearchableAppsPreferenceFragment",
                    cl, "a",
                    prefCls, Object.class,
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            Object pref = param.args[0];
                            boolean value = (Boolean) param.args[1];
                            String key = (String) XposedHelpers.callMethod(pref, "getKey");
                            try {
                                Object aj = XposedHelpers.getObjectField(param.thisObject, "aj");
                                Object ah = XposedHelpers.getObjectField(param.thisObject, "ah");
                                Object ai = XposedHelpers.getObjectField(param.thisObject, "ai");
                                XposedHelpers.callMethod(aj, "bT", key, value);
                                XposedHelpers.callMethod(ah, "f");
                                XposedHelpers.callMethod(ai, "f");
                                param.setResult(true);
                                XposedBridge.log(TAG + ": hookForceToggle installed");
                            } catch (Throwable t) {
                                XposedBridge.log(TAG + ": force toggle failed: " + t);
                            }
                        }
                    }
            );
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": hook SearchableAppsPreferenceFragment.a failed: " + t);
        }
    }

    private void hookDvl(ClassLoader cl) {
        try {
            XposedHelpers.findAndHookMethod("dvl", cl, "a", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    XposedBridge.log(TAG + ": dvl.a() -> " + param.getResult());
                }
            });
            XposedHelpers.findAndHookMethod("dvl", cl, "b", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        Context ctx = AndroidAppHelper.currentApplication();
                        if (ctx == null) return;
                        SearchManager sm = (SearchManager) ctx.getSystemService(Context.SEARCH_SERVICE);
                        if (sm == null) return;
                        List<SearchableInfo> infos = sm.getSearchablesInGlobalSearch();
                        java.util.List<String> pkgs = new java.util.ArrayList<>();
                        if (infos != null) {
                            for (SearchableInfo si : infos) {
                                ComponentName cn = si.getSearchActivity();
                                if (cn != null) {
                                    String p = cn.getPackageName();
                                    if (p != null && !pkgs.contains(p)) pkgs.add(p);
                                }
                            }
                        }
                        Object orig = param.getResult();
                        if (orig instanceof java.util.List) {
                            for (Object o : (java.util.List<?>) orig) {
                                if (o instanceof String && !pkgs.contains(o)) {
                                    pkgs.add((String) o);
                                }
                            }
                        }
                        XposedBridge.log(TAG + ": dvl.b() system searchables = " + pkgs);
                        param.setResult(pkgs);
                    } catch (Throwable t) {
                        XposedBridge.log(TAG + ": dvl.b() system searchables failed: " + t);
                    }
                }
            });
            XposedHelpers.findAndHookMethod("dvl", cl, "c", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    XposedBridge.log(TAG + ": dvl.c() -> " + param.getResult());
                }
            });
            XposedHelpers.findAndHookMethod("dvl", cl, "d", boolean.class, new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    XposedBridge.log(TAG + ": dvl.d() beforeHook, arg=" + param.args[0]);
                    param.setResult(true);
                }
            });
            XposedBridge.hookAllMethods(XposedHelpers.findClass("dvl", cl), "d", new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    XposedBridge.log(TAG + ": hookAllMethods dvl.d() beforeHook, arg=" + param.args[0]);
                    param.setResult(true);
                }
            });
            XposedHelpers.findAndHookMethod("dvl", cl, "d", boolean.class, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    XposedBridge.log(TAG + ": dvl.d(" + param.args[0] + ") -> "
                            + (param.hasThrowable() ? "THREW " + param.getThrowable() : param.getResult()));
                }
            });
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": hook dvl failed: " + t);
        }
    }

    private void hookEceListGetters(ClassLoader cl) {
        String[] getters = {"aC", "aD", "aE", "aF", "aG", "aH", "aI", "aJ", "aK", "aL"};
        for (String name : getters) {
            try {
                XposedHelpers.findAndHookMethod("ech", cl, name, new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        Object r = param.getResult();
                        if (r instanceof java.util.List) {
                            XposedBridge.log(TAG + ": ece." + name + "() -> " + r);
                        }
                    }
                });
            } catch (Throwable t) {
                // some may not exist
            }
        }
        try {
            XposedHelpers.findAndHookMethod("ech", cl, "bs", java.util.List.class, new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    XposedBridge.log(TAG + ": ece.bs(" + param.args[0] + ")");
                }
            });
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": hook ece.bs failed: " + t);
        }
    }

    private void writeSearchablePackages() {
        try {
            Context ctx = AndroidAppHelper.currentApplication();
            if (ctx == null) {
                XposedBridge.log(TAG + ": no context for prefs write");
                return;
            }
            SearchManager sm = (SearchManager) ctx.getSystemService(Context.SEARCH_SERVICE);
            if (sm == null) return;
            List<SearchableInfo> infos = sm.getSearchablesInGlobalSearch();
            java.util.HashSet<String> pkgs = new java.util.HashSet<>();
            if (infos != null) {
                for (SearchableInfo si : infos) {
                    ComponentName cn = si.getSearchActivity();
                    if (cn != null) {
                        String p = cn.getPackageName();
                        if (p != null) pkgs.add(p);
                    }
                }
            }
            XposedBridge.log(TAG + ": writing searchable_packages = " + pkgs);

            android.content.SharedPreferences prefs = ctx.getSharedPreferences(
                    "com.google.android.katniss.search.summons", 0);
            prefs.edit().putStringSet("searchable_packages", pkgs).apply();
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": writeSearchablePackages failed: " + t);
        }
    }

    private void hookAppOnCreate(ClassLoader cl) {
        try {
            XposedHelpers.findAndHookMethod(
                    "android.app.Application", cl, "onCreate",
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            try {
                                writeSearchablePackages();
                            } catch (Throwable t) {
                                XposedBridge.log(TAG + ": writeSearchablePackages in onCreate failed: " + t);
                            }
                        }
                    }
            );
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": hook Application.onCreate failed: " + t);
        }
    }

    private void dumpMethods(ClassLoader cl, String className) {
        try {
            Class<?> c = XposedHelpers.findClass(className, cl);
            XposedBridge.log(TAG + ": === " + className + " ===");
            for (java.lang.reflect.Method m : c.getDeclaredMethods()) {
                XposedBridge.log(TAG + ":   " + m);
            }
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": dump " + className + " failed: " + t);
        }
    }

}