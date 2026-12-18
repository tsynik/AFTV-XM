package tsynik.xposed.mod.aftv;

import android.app.Notification;
import android.app.PendingIntent;
import android.graphics.Bitmap;
import android.os.AsyncTask;
import android.service.notification.StatusBarNotification;
import android.util.Log;

import java.util.UUID;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodReplacement;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

// import android.graphics.Bitmap.CompressFormat;

import tsynik.xposed.mod.aftv.BuildConfig;

@SuppressWarnings("WeakerAccess")
public class RecsFixer implements IXposedHookLoadPackage {

    private static final String TAG = "RecsFixer";
    // private static Bitmap icon;

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam)
            throws Throwable {

        if (lpparam.packageName.equals("com.amazon.device.sale.service")) {
            //Class<?> ImageCache = XposedHelpers.findClassIfExists("com.amazon.device.sale.api.imageprocessing.ImageCache", lpparam.classLoader);
            // static final Bitmap.CompressFormat defaultCompressionFormat = Bitmap.CompressFormat.JPEG;
            // static final String defaultMimeType = "image/jpeg";
            // static final String cacheDirName = "SaleImageCache";
            //if (ImageCache != null) {
            //	    if (BuildConfig.DEBUG) Log.d(TAG, "### ImageCache ### OVERRIDE");
            //		XposedHelpers.setStaticObjectField(ImageCache, "defaultCompressionFormat", Bitmap.CompressFormat.PNG);
            //		XposedHelpers.setStaticObjectField(ImageCache, "defaultMimeType", "image/png");
            //		XposedHelpers.setStaticObjectField(ImageCache, "cacheDirName", ".SaleImageCache");
            //}

            Class<?> NotificationImageHandler = XposedHelpers.findClassIfExists("com.amazon.device.sale.service.handlers.NotificationImageHandler", lpparam.classLoader);
            // processLargeIcon(Notification notification, String pkgName, int notificationId, UUID objectID, String categories)
            if (NotificationImageHandler != null)
                XposedHelpers.findAndHookMethod(NotificationImageHandler, "processLargeIcon", Notification.class, String.class, int.class, UUID.class, String.class, new XC_MethodReplacement() {
                    @Override
                    protected Object replaceHookedMethod(MethodHookParam param) throws Throwable {
                        Bitmap icon = (Bitmap) XposedHelpers.getObjectField(param.args[0], "largeIcon");
                        if (BuildConfig.DEBUG)
                            Log.d(TAG, "### processLargeIcon ### ########################");
                        if (BuildConfig.DEBUG)
                            Log.d(TAG, "### processLargeIcon ### thisObject " + param.thisObject);
                        if (BuildConfig.DEBUG) Log.d(TAG, "### processLargeIcon ### icon " + icon);
                        if (BuildConfig.DEBUG)
                            Log.d(TAG, "### processLargeIcon ### pkgName " + param.args[1]);
                        if (BuildConfig.DEBUG)
                            Log.d(TAG, "### processLargeIcon ### notificationId " + param.args[2]);
                        if (BuildConfig.DEBUG)
                            Log.d(TAG, "### processLargeIcon ### UUID " + param.args[3]);
                        if (BuildConfig.DEBUG)
                            Log.d(TAG, "### processLargeIcon ### categories " + param.args[4]);
                        AsyncTask<Void, Void, Void> at = (AsyncTask) XposedHelpers.callMethod(param.thisObject, "processImages", icon, param.args[1], param.args[2], param.args[3], "largeicon", param.args[4]);
                        // XposedHelpers.setObjectField(param.args[0], "largeIcon", icon);
                        return at;
                    }
                });
            // com.amazon.device.sale.api.utils.NotificationUtil
            // sendRecommendation(Context context, int notificationId, String title, String text, int smallIconResId, Bitmap largeIcon, PendingIntent contentIntent)
            Class<?> AbstractRecommendationHandler = XposedHelpers.findClassIfExists("com.amazon.device.sale.service.handlers.AbstractRecommendationHandler", lpparam.classLoader);
            // final Context context = (Context) AndroidAppHelper.currentApplication();
            if (AbstractRecommendationHandler != null)
                XposedHelpers.findAndHookMethod(AbstractRecommendationHandler, "processNotification", StatusBarNotification.class, new XC_MethodReplacement() {
                    @Override
                    protected Object replaceHookedMethod(MethodHookParam param) throws Throwable {
                        if (BuildConfig.DEBUG)
                            Log.d(TAG, "### AbstractRecommendationHandler ### processNotification ### " + param.args[0]);
                        StatusBarNotification sbn = (StatusBarNotification) param.args[0];
                        int notificationId = sbn.getId();
                        Notification notification = sbn.getNotification();
                        String title = notification.extras.getString("android.title");
                        String text = notification.extras.getString("android.text");
                        int smallIconResId = (int) notification.icon;
                        Bitmap largeIcon = (Bitmap) notification.largeIcon;
                        PendingIntent contentIntent = notification.contentIntent;
                        // if (BuildConfig.DEBUG) Log.d(TAG, "### processNotification ###\n" + notification);
                        // Actions[] actions = notification.actions;
                        // final Context context = (Context) XposedHelpers.getObjectField(param.thisObject, "mContext");
                        // Class<?> NotificationUtil = XposedHelpers.findClassIfExists("com.amazon.device.sale.api.utils.NotificationUtil", lpparam.classLoader);
                        // XposedHelpers.callStaticMethod(NotificationUtil, "sendRecommendation", context, notificationId, title, text, smallIconResId, largeIcon, contentIntent);
                        return null;
                    }
                });
//			Class<?> NotificationHandler = XposedHelpers.findClassIfExists("com.amazon.device.sale.service.handlers.NotificationHandler", lpparam.classLoader);
//			if (NotificationHandler != null) XposedHelpers.findAndHookMethod(NotificationHandler, "processNotification", StatusBarNotification.class, new XC_MethodReplacement() {
//				@Override
//				protected Object replaceHookedMethod(MethodHookParam param) throws Throwable {
//					if (BuildConfig.DEBUG) Log.d(TAG, "### NotificationHandler ### processNotification ### " + param.args[0]);
//					return null;
//				}
//			});

//				@Override
//				protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
//					// Notification notification, String pkgName, int notificationId, UUID objectID, String categories
//					icon = (Bitmap) XposedHelpers.getObjectField(param.args[0], "largeIcon");
//					if (BuildConfig.DEBUG) Log.d(TAG, "### processLargeIcon ### thisObject " + param.thisObject);
//					if (BuildConfig.DEBUG) Log.d(TAG, "### processLargeIcon ### icon " + icon);
//					if (BuildConfig.DEBUG) Log.d(TAG, "### processLargeIcon ### pkgName " + param.args[1]);
//					if (BuildConfig.DEBUG) Log.d(TAG, "### processLargeIcon ### notificationId " + param.args[2]);
//					if (BuildConfig.DEBUG) Log.d(TAG, "### processLargeIcon ### UUID " + param.args[3]);
//					if (BuildConfig.DEBUG) Log.d(TAG, "### processLargeIcon ### categories " + param.args[4]);
//
//					// .param p1, "bmp"    # Landroid/graphics/Bitmap;
//					// .param p2, "pkgName"    # Ljava/lang/String;
//					// .param p3, "notificationId"    # I
//					// .param p4, "objectID"    # Ljava/util/UUID;
//					// .param p5, "bmpkey"    # Ljava/lang/String;
//					// .param p6, "categories"    # Ljava/lang/String;
//					AsyncTask<Void, Void, Void> as = (AsyncTask) XposedHelpers.callMethod(param.thisObject, "processImages", icon, param.args[1], param.args[2], param.args[3], "largeicon" , param.args[4]);
//					param.setResult(as);
//				}
//				@Override
//				protected void afterHookedMethod(MethodHookParam param) throws Throwable {
//					icon = (Bitmap) XposedHelpers.getObjectField(param.args[0], "largeIcon");
//					if (BuildConfig.DEBUG) Log.d(TAG, "### processLargeIcon ### afterHookedMethod largeIcon " + icon);
//				}
//			});
        }
    }
}
