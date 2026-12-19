package tsynik.xposed.mod.aftv;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;
import android.util.SparseArray;
import android.view.KeyEvent;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.InputMethodSubtype;

import java.util.List;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.IXposedHookZygoteInit;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

import tsynik.xposed.mod.aftv.BuildConfig;

public class KeyBindings implements IXposedHookZygoteInit, IXposedHookLoadPackage {
    private static final int LONG_PRESS = 0x80000000;
    private static final String TAG = "KeyBindings";
    private static String PhoneWindowMgr;
    private static String FireTVKeyPolicyManager;
    private static String prefsFile;

    // static: initZygote runs in zygote, handleLoadPackage runs in the
    // target process (e.g. system_server) — they are different processes,
    // so an instance field would be null in handleLoadPackage.
    private static final SparseArray<String> bindings = new SparseArray<String>();

    @Override
    public void initZygote(StartupParam startupParam) throws Throwable {
        synchronized (bindings) {
            bindings.clear();
            // Add the home long press to nothing by default
            bindings.put(LONG_PRESS | KeyEvent.KEYCODE_HOME, null);
            // Google Search
            // bindings.put(0 | KeyEvent.KEYCODE_SEARCH, "com.google.android.katniss");
        }

// FIXME: sdcard permissions
//        XSharedPreferences prefs = new XSharedPreferences(new File("/data/media/0/key_bindings.xml"));
//        XSharedPreferences prefs = new XSharedPreferences(BuildConfig.APPLICATION_ID, "key_bindings");
//        prefsFile = prefs.getFile().toString(); // DEBUG
//        prefs.reload();
//
//        for (Entry<String, ?> e : prefs.getAll().entrySet()) {
//            String key = e.getKey();
//            int longPress = 0;
//            if (key.endsWith("_LONG")) {
//                longPress = LONG_PRESS;
//                key = key.substring(0, key.indexOf("_LONG"));
//            }
//            bindings.put(longPress | XposedHelpers.getStaticIntField(KeyEvent.class, key), (String) e.getValue());
//        }
    }

    @Override
    public void handleLoadPackage(LoadPackageParam lpparam) throws Throwable {
        // DEBUG
//        if (BuildConfig.DEBUG) Log.d(TAG, "### prefs file ### " + prefsFile);
//        XSharedPreferences prefs = new XSharedPreferences(BuildConfig.APPLICATION_ID, "key_bindings");
//        prefs.makeWorldReadable();
//        XposedBridge.log(TAG + ": Pref file readable -> " + prefs.getFile().canRead());
//        if (!prefs.getFile().canRead()) {
//            XposedBridge.log(TAG + ": Making Pref file readable");
//            prefs.getFile().setReadable(true, false);
//        }
//        XposedBridge.log(TAG + ": Reloading prefs");
//        prefs.reload();

        // Only touch the system_server process
        if (!lpparam.packageName.equals("android"))
            return;

        // bindings may be empty if initZygote wasn't called in this process;
        // guard before use.
        int size;
        synchronized (bindings) {
            size = bindings.size();
        }

        // DEBUG
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("{ ");
        synchronized (bindings) {
            for (int i = 0; i < size; i++) {
                stringBuilder.append(bindings.keyAt(i)).append(" = ")
                        .append(bindings.valueAt(i));
                if (i < (size - 1)) {
                    stringBuilder.append(", ");
                }
            }
        }
        stringBuilder.append(" }");
        // if (BuildConfig.DEBUG) Log.d(TAG, "### bindings ### " + stringBuilder.toString());

        // Don't do the hook if the prefs were empty
        if (size == 0)
            return;

        if (Build.VERSION.SDK_INT >= 23) // MM
            PhoneWindowMgr = "com.android.server.policy.PhoneWindowManager";
        else
            PhoneWindowMgr = "com.android.internal.policy.impl.PhoneWindowManager";

        // Add a hook for setting up action on HOME long press
        if (bindings.get(LONG_PRESS | KeyEvent.KEYCODE_HOME) == null) {
            try {
                XposedHelpers.findAndHookConstructor(PhoneWindowMgr, lpparam.classLoader, new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                        // Set the long press home behavior: 0 - nothing, 1 - recents, 2 - assist, 3 - custom
                        Log.d(TAG, "### mLongPressOnHomeBehavior ### 2 ### ");
                        XposedHelpers.setIntField(param.thisObject, "mLongPressOnHomeBehavior", 2);
                        // Set the double press home behavior: 0 - nothing, 1 - recents, 2 - custom
                        Log.d(TAG, "### mDoubleTapOnHomeBehavior ### 1 ### ");
                        XposedHelpers.setIntField(param.thisObject, "mDoubleTapOnHomeBehavior", 1);
                    }
                });
            } catch (Throwable t) {
                Log.w(TAG, "PhoneWindowManager constructor hook failed: " + t);
            }
        }

        // For some reason, findAndHookMethod doesn't work for this
        try {
            Class<?> phoneWindowMgr = XposedHelpers.findClass(PhoneWindowMgr, lpparam.classLoader);
            XposedBridge.hookAllMethods(phoneWindowMgr, "interceptKeyBeforeDispatching", new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                    if (param.args == null || param.args.length < 2)
                        return;
                    KeyEvent event = (KeyEvent) param.args[1];
                    if (event == null)
                        return;

                    int repeatCount = event.getRepeatCount();
                    int kbCount = 0;

                    // Log.d(TAG, "interceptKeyBeforeDispatching ### KEYCODE " + event.getKeyCode() + " RC " + repeatCount);
                    if (event.getAction() == KeyEvent.ACTION_DOWN) {
                        int longPress = (event.getFlags() & KeyEvent.FLAG_LONG_PRESS) != 0 ? LONG_PRESS : 0;
                        String value = bindings.get(longPress | event.getKeyCode());
                        if (value != null) {
                            if (BuildConfig.DEBUG) Log.d(TAG, " ### LAUNCH ### " + value);
                            Context mContext = (Context) XposedHelpers.getObjectField(param.thisObject, "mContext");
                            if (mContext == null)
                                return;
                            Intent intent = mContext.getPackageManager().getLaunchIntentForPackage(value);
                            if (intent != null) {
                                mContext.startActivity(intent);
                                param.setResult(-1);
                            } else {
                                Log.w(TAG, "No launch intent for " + value);
                            }
                        }

                        // Keyboard switch on LONG PRESS MENU
                        if (longPress != 0 && event.getKeyCode() == KeyEvent.KEYCODE_MENU) {
                            if (BuildConfig.DEBUG) Log.d(TAG, " ### MENU_LONG ### ");
                            Context mContext = (Context) XposedHelpers.getObjectField(param.thisObject, "mContext");
                            if (mContext == null)
                                return;
                            InputMethodManager inputMgr = (InputMethodManager) mContext.getSystemService(Context.INPUT_METHOD_SERVICE);
                            if (inputMgr == null)
                                return;
                            List<InputMethodInfo> inputMethodList = inputMgr.getEnabledInputMethodList();
                            if (inputMethodList == null)
                                return;
                            for (InputMethodInfo method : inputMethodList) {
                                if (method == null)
                                    continue;
                                List<InputMethodSubtype> subMethods = inputMgr.getEnabledInputMethodSubtypeList(method, true);
                                if (subMethods == null)
                                    continue;
                                for (InputMethodSubtype submethod : subMethods) {
                                    if (submethod != null && "keyboard".equals(submethod.getMode())) {
                                        ++kbCount;
                                    }
                                }
                            }
                            if (kbCount > 1) inputMgr.showInputMethodPicker();
                            param.setResult(-1);
                        }
//                        // ASSIST on MIC BTN PRESS
//                        if (repeatCount == 0 & event.getKeyCode() == KeyEvent.KEYCODE_SEARCH) {
//                            if (BuildConfig.DEBUG) Log.d(TAG, " ### SEARCH ### ");
//                            Context mContext = (Context) XposedHelpers.getObjectField(param.thisObject, "mContext");
//                            // Intent searchintent = mContext.getPackageManager().getLaunchIntentForPackage("com.google.android.katniss");
//                            // mContext.startActivity(searchintent);
//                            Intent searchintent = new Intent("android.intent.action.ASSIST");
//                            mContext.sendBroadcast(searchintent);
//                            param.setResult(-1);
//                        }
                    }
                }
            });
        } catch (Throwable t) {
            Log.w(TAG, "interceptKeyBeforeDispatching hook failed: " + t);
        }

//        FireTVKeyPolicyManager = "com.amazon.policy.keypolicymanager.FireTVKeyPolicyManager";
//        XposedHelpers.findAndHookMethod(FireTVKeyPolicyManager, lpparam.classLoader, "isFgAppAllowedToAcceptVoice", new XC_MethodHook() {
//            @Override
//            protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
//                if (BuildConfig.DEBUG) Log.i(TAG, "### override isFgAppAllowedToAcceptVoice to true");
//                param.setResult(true);
//            }
//        });

//        XposedBridge.hookAllMethods(XposedHelpers.findClass(FireTVKeyPolicyManager, lpparam.classLoader), "handleKeyEventBeforeQueueingImpl", new XC_MethodHook() {
//            @Override
//            protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
//                KeyEvent event = (KeyEvent) param.args[0];
//                Log.d(TAG, "handleKeyEventBeforeQueueingImpl ### KEYCODE " + event.getKeyCode());
//            }
//        });

//        XposedBridge.hookAllMethods(XposedHelpers.findClass(FireTVKeyPolicyManager, lpparam.classLoader), "handleSearchEvent", new XC_MethodHook() {
//            @Override
//            protected void afterHookedMethod(MethodHookParam param) throws Throwable {
//                KeyEvent event = (KeyEvent) param.args[0];
//                boolean down = event.getAction() == 0;
//                int repeatCountSearch = (int) XposedHelpers.getObjectField(param.thisObject, "repeatCountSearch");
//                Log.d(TAG, "handleSearchEvent ### KEYCODE " + event.getKeyCode() + " DOWN " + down + " RCS " + repeatCountSearch);
//            }
//        });
    }
}