package tsynik.xposed.mod.aftv;

public class XPrefs {

    private static final String TAG = "XPrefs";

//	private static WeakReference<XSharedPreferences> xSharedPreferences = new WeakReference<>(null);
//
//	public static XSharedPreferences getPrefs() {
//		XSharedPreferences preferences = xSharedPreferences.get();
//		if (BuildConfig.DEBUG) Log.d(TAG, "### IN ###");
//		// fixPermissions(); // create shared_prefs dir
//		if (preferences == null) {
//			preferences = new XSharedPreferences(BuildConfig.APPLICATION_ID);
//			// N
//			try { preferences.makeWorldReadable(); }
//			catch (Exception e) { e.printStackTrace(); }
//			if (BuildConfig.DEBUG) Log.d(TAG, "### File (NEW): " + preferences.getFile());
//			preferences.reload();
//			xSharedPreferences = new WeakReference<>(preferences);
//		} else {
//			if (BuildConfig.DEBUG) Log.d(TAG, "### File (OLD): " + preferences.getFile());
//			preferences.reload();
//		}
//		return preferences;
//	}
//
//	private static void fixPermissions() {
//		Context context = App.getAppContext();
//		File file = null;
//		String name = "key_bindings";
//		try {
//			if (Build.VERSION.SDK_INT >= 24)
//				try {
//					Method m = context.getClass().getMethod("getSharedPreferencesPath", new Class[] {String.class});
//					file = (File)m.invoke(context, new Object[]{name});
//				} catch (Throwable e) {
//					if (BuildConfig.DEBUG) Log.w(TAG, "Failed call getSharedPreferencesPath", e);
//				}
//			if (file == null) {
//				Method m = context.getClass().getMethod("getSharedPrefsFile", new Class[] {String.class});
//				file = (File)m.invoke(context, new Object[]{name});
//			}
//		} catch (Throwable e) {
//			if (BuildConfig.DEBUG) Log.w(TAG, "Failed call getSharedPrefsFile", e);
//			file = new File(context.getFilesDir(), "../shared_prefs/" + name + ".xml");
//		}
//		// File sharedPrefsFolder = new File(App.getAppContext().getDataDir().getAbsolutePath() + "/shared_prefs");
//		File sharedPrefsFolder = new File(file.getParent());
//		if (sharedPrefsFolder.exists()) {
//			sharedPrefsFolder.setExecutable(true, false);
//			sharedPrefsFolder.setReadable(true, false);
//			File f = new File(sharedPrefsFolder.getAbsolutePath() + "/" + "key_bindings" + ".xml");
//			if (f.exists()) {
//				f.setReadable(true, false);
//				f.setExecutable(true, false);
//				f.setWritable(true, false);
//			}
//		} else {
//			// N
//			try { sharedPrefsFolder.mkdirs(); }
//			catch (Exception e) { e.printStackTrace(); }
//		}
//	}
}
