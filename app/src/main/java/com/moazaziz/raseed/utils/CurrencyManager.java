package com.moazaziz.raseed.utils;

import android.content.Context;

public class CurrencyManager {

    private static final String PREFS_NAME = "currency_prefs";
    private static final String KEY_CURRENCY = "selected_currency";

    public static final String CURRENCY_ILS = "ILS";
    public static final String CURRENCY_USD = "USD";
    public static final String CURRENCY_JOD = "JOD";
    public static final String CURRENCY_SAR = "SAR";
    public static final String CURRENCY_EGP = "EGP";
    public static final String CURRENCY_AED = "AED";
    public static final String CURRENCY_QAR = "QAR";
    public static final String CURRENCY_KWD = "KWD";
    public static final String CURRENCY_BHD = "BHD";
    public static final String CURRENCY_OMR = "OMR";
    public static final String CURRENCY_LBP = "LBP";
    public static final String CURRENCY_SYP = "SYP";
    public static final String CURRENCY_IQD = "IQD";
    public static final String CURRENCY_LYD = "LYD";
    public static final String CURRENCY_TND = "TND";
    public static final String CURRENCY_DZD = "DZD";
    public static final String CURRENCY_MAD = "MAD";
    public static final String CURRENCY_SDG = "SDG";
    public static final String CURRENCY_YER = "YER";
    public static final String CURRENCY_EUR = "EUR";
    public static final String CURRENCY_GBP = "GBP";
    public static final String CURRENCY_TRY = "TRY";

    public static final String[] CURRENCIES = {
            CURRENCY_ILS, CURRENCY_USD, CURRENCY_JOD, CURRENCY_SAR,
            CURRENCY_EGP, CURRENCY_AED, CURRENCY_QAR, CURRENCY_KWD,
            CURRENCY_BHD, CURRENCY_OMR, CURRENCY_LBP, CURRENCY_SYP,
            CURRENCY_IQD, CURRENCY_LYD, CURRENCY_TND, CURRENCY_DZD,
            CURRENCY_MAD, CURRENCY_SDG, CURRENCY_YER, CURRENCY_EUR,
            CURRENCY_GBP, CURRENCY_TRY
    };

    public static final String[] CURRENCY_NAMES = {
            "₪ شيكل إسرائيلي",
            "$ دولار أمريكي",
            "د.أ دينار أردني",
            "ر.س ريال سعودي",
            "ج.م جنيه مصري",
            "د.إ درهم إماراتي",
            "ر.ق ريال قطري",
            "د.ك دينار كويتي",
            "د.ب دينار بحريني",
            "ر.ع ريال عماني",
            "ل.ل ليرة لبنانية",
            "ل.س ليرة سورية",
            "د.ع دينار عراقي",
            "د.ل دينار ليبي",
            "د.ت دينار تونسي",
            "د.ج دينار جزائري",
            "د.م درهم مغربي",
            "ج.س جنيه سوداني",
            "ر.ي ريال يمني",
            "€ يورو",
            "£ جنيه إسترليني",
            "₺ ليرة تركية"
    };

    // Static symbol — بيتحدث لما تتغير العملة
    private static String currentSymbol = "₪";

    public static void init(Context context) {
        String currency = getSavedCurrency(context);
        currentSymbol = getSymbolForCurrency(currency);
    }

    public static void saveCurrency(Context context, String currency) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_CURRENCY, currency)
                .apply();
        currentSymbol = getSymbolForCurrency(currency);
    }

    public static String getSavedCurrency(Context context) {
        return context.getSharedPreferences(PREFS_NAME,
                        Context.MODE_PRIVATE)
                .getString(KEY_CURRENCY, CURRENCY_ILS);
    }

    public static String getCurrentSymbol() {
        return currentSymbol;
    }

    public static String getCurrencySymbol(Context context) {
        return getSymbolForCurrency(getSavedCurrency(context));
    }

    public static String getCurrencyName(Context context) {
        String currency = getSavedCurrency(context);
        for (int i = 0; i < CURRENCIES.length; i++) {
            if (CURRENCIES[i].equals(currency)) {
                return CURRENCY_NAMES[i];
            }
        }
        return CURRENCY_NAMES[0];
    }

    private static String getSymbolForCurrency(String currency) {
        switch (currency) {
            case CURRENCY_USD: return "$";
            case CURRENCY_JOD: return "د.أ";
            case CURRENCY_SAR: return "ر.س";
            case CURRENCY_EGP: return "ج.م";
            case CURRENCY_AED: return "د.إ";
            case CURRENCY_QAR: return "ر.ق";
            case CURRENCY_KWD: return "د.ك";
            case CURRENCY_BHD: return "د.ب";
            case CURRENCY_OMR: return "ر.ع";
            case CURRENCY_LBP: return "ل.ل";
            case CURRENCY_SYP: return "ل.س";
            case CURRENCY_IQD: return "د.ع";
            case CURRENCY_LYD: return "د.ل";
            case CURRENCY_TND: return "د.ت";
            case CURRENCY_DZD: return "د.ج";
            case CURRENCY_MAD: return "د.م";
            case CURRENCY_SDG: return "ج.س";
            case CURRENCY_YER: return "ر.ي";
            case CURRENCY_EUR: return "€";
            case CURRENCY_GBP: return "£";
            case CURRENCY_TRY: return "₺";
            default:           return "₪";
        }
    }
}
