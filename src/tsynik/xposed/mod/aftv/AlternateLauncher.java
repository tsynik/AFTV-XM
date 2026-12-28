package tsynik.xposed.mod.aftv;

import static de.robv.android.xposed.XposedHelpers.findAndHookMethod;

import android.app.AndroidAppHelper;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
//import android.os.Build;
import android.os.Bundle;
import android.util.Log;

import java.util.List;
import java.util.Set;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

public class AlternateLauncher implements IXposedHookLoadPackage {
    private static final String TAG = "AlternateLauncher";

    @Override
    public void handleLoadPackage(LoadPackageParam lpparam) throws Throwable {
        if (lpparam == null || lpparam.packageName == null) {
            Log.w(TAG, "handleLoadPackage: lpparam or packageName is null, skipping");
            return;
        }

        // hook KFTV Launcher
        if (lpparam.packageName.equals("com.amazon.tv.launcher")) {
            findAndHookMethod("com.amazon.tv.GlobalSettings", lpparam.classLoader, "getFrozenMode", new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                    boolean hasUserLauncher = false;
                    try {
                        Context ctx = AndroidAppHelper.currentApplication();
                        if (ctx != null) {
                            PackageManager pm = ctx.getPackageManager();
                            Intent homeIntent = new Intent(Intent.ACTION_MAIN);
                            homeIntent.addCategory(Intent.CATEGORY_HOME);

                            List<ResolveInfo> homes;
//                            if (Build.VERSION.SDK_INT >= 33) {
//                                homes = pm.queryIntentActivities(homeIntent,
//                                        PackageManager.ResolveInfoFlags.of(0));
//                            } else {
                                homes = pm.queryIntentActivities(homeIntent, 0);
//                            }

                            for (ResolveInfo ri : homes) {
                                if (ri == null || ri.activityInfo == null
                                        || ri.activityInfo.name == null) continue;
                                String name = ri.activityInfo.name;
                                // Ignore the Amazon launcher itself and it's stubs
                                if (name.contains("com.amazon.tv.launcher") ||
                                        name.contains("com.amazon.firehomestarter") ||
                                        name.contains("com.amazon.tv.settings.v2")) continue;
                                // Found a third-party / user launcher
                                hasUserLauncher = true;
                                if (BuildConfig.DEBUG)
                                    Log.i(TAG, "### found user launcher: " + name
                                            + " priority=" + ri.priority);
                                break;
                            }
                        } else {
                            Log.w(TAG, "getFrozenMode: currentApplication() is null");
                        }
                    } catch (Throwable t) {
                        Log.e(TAG, "getFrozenMode: PM query failed", t);
                    }

                    if (hasUserLauncher) {
                        if (BuildConfig.DEBUG)
                            Log.i(TAG, "### getFrozenMode -> true (user launcher present)");
                        param.setResult(true);
                    } else {
                        if (BuildConfig.DEBUG)
                            Log.i(TAG, "### getFrozenMode -> false (no user launcher)");
                        param.setResult(false);
                    }
                }
            });
        }

        if (!lpparam.packageName.equals("android"))
            return;

        // Use the alternate launcher instead of the Amazon launcher
        findAndHookMethod("com.android.server.pm.PackageManagerService", lpparam.classLoader, "chooseBestActivity", Intent.class, String.class, int.class, List.class, int.class, new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                if (param == null || param.args == null || param.args.length < 4) {
                    Log.w(TAG, "chooseBestActivity: unexpected args, skipping");
                    return;
                }

                Object rawQuery = param.args[3];
                Object rawIntent = param.args[0];
                if (!(rawQuery instanceof List) || !(rawIntent instanceof Intent)) {
                    Log.w(TAG, "chooseBestActivity: args[3] or args[0] has unexpected type, skipping");
                    return;
                }

                @SuppressWarnings("unchecked")
                List<ResolveInfo> query = (List<ResolveInfo>) rawQuery;
                Intent intent = (Intent) rawIntent;

                if (query == null || query.isEmpty() || intent == null) {
                    Log.w(TAG, "chooseBestActivity: query is null/empty or intent is null, skipping");
                    return;
                }

                Set<String> categories = intent.getCategories();
                Bundle extras = intent.getExtras();
                boolean loadSettings = false;

                if (BuildConfig.DEBUG) Log.d(TAG, "### I ### " + intent.toString());
                if (extras != null) {
                    for (String key : extras.keySet()) {
                        if (BuildConfig.DEBUG)
                            Log.d(TAG, "### E ### " + key + " : " + (extras.get(key) != null ? extras.get(key) : "NULL"));
                    }
                }
                for (int i = 0; i < query.size(); i++) {
                    ResolveInfo ri = query.get(i);
                    if (ri == null || ri.activityInfo == null) continue;
                    if (BuildConfig.DEBUG)
                        Log.d(TAG, "### " + i + " ### " + ri.activityInfo.name + " priority: " + ri.priority);
                }

                if (Intent.ACTION_MAIN.equals(intent.getAction())
                        && categories != null
                        && categories.size() == 1
                        && categories.contains(Intent.CATEGORY_HOME)) {

                    // Check if we load Settings
                    if (extras != null && extras.containsKey("navigate_node")) {
                        Object node = extras.get("navigate_node");
                        if ("l_settings".equals(node)) {
                            loadSettings = true;
                        }
                    }

                    // Find user launcher index
                    int index = 0;
                    for (int i = 0; i < query.size(); i++) {
                        ResolveInfo ri = query.get(i);
                        if (ri == null || ri.activityInfo == null || ri.activityInfo.name == null) continue;

                        if (ri.activityInfo.name.contains("com.tv.leanback.launcher")) {
                            index = i;
                            if (BuildConfig.DEBUG)
                                Log.d(TAG, "### L ### found leanback launcher at index " + index);
                            // break; // allow override with user launcher
                        }
                        if (ri.priority == 0) {
                            index = i;
                            if (BuildConfig.DEBUG)
                                Log.d(TAG, "### L ### found user launcher at index " + index);
                            break;
                        }
                    }

                    // If user or leanback launcher found and 1st one is Amazon Launcher
                    // swap them so the user one is used instead
                    ResolveInfo first = query.get(0);
                    if (index > 0
                            && first != null
                            && first.activityInfo != null
                            && first.activityInfo.name != null
                            && first.activityInfo.name.contains("com.amazon.tv.launcher.ui.HomeActivity")
                            && !loadSettings) {
                        ResolveInfo userLauncher = query.get(index);
                        if (userLauncher != null) {
                            query.set(index, first);
                            query.set(0, userLauncher);
                        }
                    }
                }
            }
        });
    }
}