package tsynik.xposed.mod.aftv;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import android.content.Context;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XC_MethodReplacement;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Settings > Preferences > Language on Fire OS 7+ (com.amazon.tv.settings.v2).
 *
 * settings-overlay.apk renames four entries: SWEDISH -> Russian (ru-RU),
 * POLISH -> Ukrainian (uk-UA), DUTCH -> Belarusian (be-BY), JAPANESE -> Uzbek
 * (uz-UZ). Two things in Settings kept renamed entries from working:
 *  1. The default list uses locales from the code, so the renamed entry still
 *     applied the original language. The config driven list reads the code from the strings.
 *  2. A language is applied only after Amazon's language pack was installed,
 *     and there is none for Russian ("Overlay apk not found"). Without the
 *     package installation feature Settings applies the language directly.
 */
public class LanguageFix implements IXposedHookLoadPackage {
    private static final String PKG = "com.amazon.tv.settings.v2";
    private static final String LIST = "com.amazon.tv.sysappsutilslib.locale.LocaleListProvider";
    private static final String TEXT = "com.amazon.tv.sysappsutilslib.locale.LocalePageTextProvider";

    @Override
    public void handleLoadPackage(LoadPackageParam lpparam) {
        if (!PKG.equals(lpparam.packageName)) return;
        final ClassLoader cl = lpparam.classLoader;
        try {
            final Field map = XposedHelpers.findField(
                    XposedHelpers.findClass(TEXT, cl), "mLocalePageResourceMap");
            // Both or none: the list alone would offer languages that cannot be applied.
            XposedHelpers.findAndHookMethod("com.amazon.storage.rro.Utils", cl,
                    "isRROInstallationFeatureSupported", Context.class,
                    XC_MethodReplacement.returnConstant(false));
            XposedHelpers.findAndHookConstructor(LIST, cl, Context.class, boolean.class,
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                            param.setObjectExtra("old", map.get(null));
                            param.args[1] = true;
                        }

                        @Override
                        protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                            // Keep the built-in entries for code that still asks for them
                            Object old = param.getObjectExtra("old");
                            Object now = map.get(null);
                            if (!(old instanceof Map) || !(now instanceof Map)) return;
                            Map<Object, Object> all = new HashMap<Object, Object>((Map<?, ?>) old);
                            all.putAll((Map<?, ?>) now);
                            map.set(null, all);
                        }
                    });
            // Swedish, Polish and Dutch are an extra list behind a flag of the
            // setup app (on in RS8187): keep them on other firmware versions too.
            try {
                XposedHelpers.findAndHookMethod("com.amazon.tv.sysappsutilslib.locale.LocaleUtils", cl,
                        "enabledNewLanguagesInOOBE", Context.class,
                        XC_MethodReplacement.returnConstant(true));
            } catch (Throwable t) {
                XposedBridge.log("[LanguageFix] extra list: " + t);
            }
            XposedBridge.log("[LanguageFix] active");
        } catch (Throwable t) {
            XposedBridge.log("[LanguageFix] not applied: " + t);
        }
    }
}
