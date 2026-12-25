package com.app.helper;

import static android.content.Context.MODE_PRIVATE;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import com.app.utils.Constants;

import java.util.Locale;

public class LocaleManager {

    private static final String TAG = LocaleManager.class.getSimpleName();

    public static Context setLocale(Context c) {
        SharedPreferences pref = c.getSharedPreferences("LangPref", MODE_PRIVATE);
        if (!pref.contains(Constants.TAG_LANGUAGE_CODE)) {
            saveLanguagePref(c, Constants.DEFAULT_LANGUAGE_CODE, Constants.DEFAULT_LANGUAGE);
        }
        String languageCode = getLanguageCode(c);
        applyAppLocales(languageCode);
        return updateResources(c, languageCode);
    }

    /**
     * Put the current activity/application resources back to the saved app language.
     * Needed after a date picker (or similar) temporarily forces English.
     */
    public static void restore(Context context) {
        if (context == null) return;
        String languageCode = getLanguageCode(context);
        if (languageCode == null || languageCode.trim().isEmpty()) {
            languageCode = Constants.DEFAULT_LANGUAGE_CODE;
        }
        Locale locale = new Locale(languageCode);
        Locale.setDefault(locale);
        applyAppLocales(languageCode);
        try {
            Resources res = context.getResources();
            Configuration config = new Configuration(res.getConfiguration());
            config.setLocale(locale);
            config.setLayoutDirection(locale);
            res.updateConfiguration(config, res.getDisplayMetrics());
        } catch (Throwable ignored) {
        }
        Context app = context.getApplicationContext();
        if (app != null && app != context) {
            try {
                Resources res = app.getResources();
                Configuration config = new Configuration(res.getConfiguration());
                config.setLocale(locale);
                config.setLayoutDirection(locale);
                res.updateConfiguration(config, res.getDisplayMetrics());
            } catch (Throwable ignored) {
            }
        }
    }

    public static Context setNewLocale(Context c, String languageCode, String languageName) {
        saveLanguagePref(c, languageCode, languageName);
        Constants.LOCALE_CHANGED_FLAG = true;
        applyAppLocales(languageCode);
        return updateResources(c, languageCode);
    }

    /** Lets Play / AppCompat know the app language so language splits & resources stay in sync. */
    private static void applyAppLocales(String languageCode) {
        if (languageCode == null || languageCode.trim().isEmpty()) {
            languageCode = Constants.DEFAULT_LANGUAGE_CODE;
        }
        try {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(languageCode));
        } catch (Throwable ignored) {
            // Safe on older AppCompat / early Application attach
        }
    }

    public static String getLanguageCode(Context c) {
        SharedPreferences pref = c.getSharedPreferences("LangPref", MODE_PRIVATE);
        return pref.getString(Constants.TAG_LANGUAGE_CODE, Constants.DEFAULT_LANGUAGE_CODE);
    }

    public static String getLanguageName(Context c) {
        SharedPreferences pref = c.getSharedPreferences("LangPref", MODE_PRIVATE);
        return pref.getString(Constants.TAG_LANGUAGE, Constants.DEFAULT_LANGUAGE);
    }

    @SuppressLint("ApplySharedPref")
    private static void saveLanguagePref(Context c, String languageCode, String languageName) {
        SharedPreferences pref = c.getSharedPreferences("LangPref", MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();
        // use commit() instead of apply(), because sometimes we kill the application process immediately
        // which will prevent apply() to finish
        editor.putString(Constants.TAG_LANGUAGE, languageName);
        editor.putString(Constants.TAG_LANGUAGE_CODE, languageCode).commit();
    }
    private static Context updateResources(Context context, String languageCode) {
        Locale locale = new Locale(languageCode);
        Locale.setDefault(locale);

        Resources res = context.getResources();
        Configuration config = new Configuration(res.getConfiguration());
        config.setLocale(locale);
        config.setLayoutDirection(locale);
        context = context.createConfigurationContext(config);
        return context;
    }


   /* private static Context updateResources(Context context, String languageCode) {
        Locale locale = new Locale(languageCode);
        Locale.setDefault(locale);

        Resources res = context.getResources();
        Configuration config = new Configuration(res.getConfiguration());
        config.setLocale(locale);
        context = context.createConfigurationContext(config);
        return context;
    }
*/
    public static Locale getLocale(Resources res) {
        Configuration config = res.getConfiguration();
        return Build.VERSION.SDK_INT >= 24 ? config.getLocales().get(0) : config.locale;
    }

    public static boolean isRTL() {
        return Locale.getDefault().getLanguage().equals("ar");
    }

    public static boolean isRtlLanguage(Context c) {
        String code = c != null ? getLanguageCode(c) : null;
        if (code == null || code.trim().isEmpty()) {
            return isRTL();
        }
        return code.toLowerCase(Locale.US).startsWith("ar");
    }

}