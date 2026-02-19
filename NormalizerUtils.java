import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class NormalizerUtils {
    private static final char space = (char) 32;
    private static final String vav = "و";
    private static final char digit1From = (char) 1776; //۰
    private static final char digit1To = (char) 1785;//۹
    private static final char digit2From = (char) 1632;//٠
    private static final char digit2To = (char) 1641;//٩
    private static final Map<Character, Character> convertChars;
    private static final Map<String, String> numberWordToValue = new HashMap<>();

    // Longest-first alternation of valid number words (units/tens/hundreds + colloquials)
    private static final String numWordsAlt =
            "(?:صفر|یک|دو|سه|چهار|پنج|شش|شیش|هفت|هشت|نه|" +   // units
                    "ده|بیست|سی|چهل|پنجاه|شصت|هفتاد|هشتاد|نود|" +       // tens
                    "صد|دویست|سیصد|چهارصد|پانصد|پونصد|ششصد|شیشصد|هفتصد|هشتصد|نهصد)"; // hundreds

    // Same set + 'و'
    private static final String allWordsAlt = "(?:" + numWordsAlt + "|و)";

    // Match spans like "پانصد و بیست و سه" (whitespace boundaries)
    private static final Pattern numberWordSpan = Pattern.compile(
            "(?<!\\S)(?:" + numWordsAlt + ")(?:\\s+(?:" + allWordsAlt + "))*?(?!\\S)",
            Pattern.UNICODE_CHARACTER_CLASS);

    // Split fused XوY only when both sides are number-words: "بیستوچهار" → "بیست و چهار"
    private static final Pattern fusedVavSplitter = Pattern.compile(
            "(?<!\\S)(" + numWordsAlt + ")و\\s*(" + numWordsAlt + ")(?!\\S)",
            Pattern.UNICODE_CHARACTER_CLASS);

    static {
        numberWordToValue = new HashMap<>();
        convertChars = new HashMap<>();
        // 1) Arabic-Indic digits: U+0660..U+0669 (decimal 1632..1641)
        for (int i = 0; i < 10; i++) {
            convertChars.put((char) ('\u0660' + i), (char) ('0' + i));
        }
        // 2) Eastern Arabic/Persian digits: U+06F0..U+06F9 (decimal 1776..1785)
        for (int i = 0; i < 10; i++) {
            convertChars.put((char) ('\u06F0' + i), (char) ('0' + i));
        }

        //add All space
        for (int i = (char) 8192; i <= (char) 8202; i++) {
            convertChars.put((char) i, space);
        }
        convertChars.put((char) 8287, space);
        convertChars.put((char) 8239, space);
        convertChars.put((char) 160, space);
        convertChars.put((char) 12288, space);

        //add all half spaces
        convertChars.put((char) 8204, space);
        convertChars.put((char) 8203, space);
        convertChars.put((char) 8288, space);
        convertChars.put((char) 65279, space);

        //add all control spaces
        convertChars.put('\u0009', space);// tab
        convertChars.put('\n', space);// \f
        convertChars.put('\u000C', space);
        //todo    trimCharsList.add(controlSpace4);
        convertChars.put('\u000b', space);// vertical tab
        convertChars.put('\u0085', space);//line break
        convertChars.put('\u1680', space);// ogham space mark
        convertChars.put('\u2028', space);// line separator
        convertChars.put('\u2029', space);// paragraph separator

        //add all Persian Chars
        //  a آ persianAlef
        convertChars.put((char) 1570, (char) 1575); //آ
        convertChars.put((char) 65153, (char) 1575); //ﺁ
        convertChars.put((char) 65154, (char) 1575); //ﺂ

        // be ب
        convertChars.put((char) 65167, (char) 1576); //ﺏ
        convertChars.put((char) 65168, (char) 1576); //ﺐ
        convertChars.put((char) 65169, (char) 1576); //ﺑ
        convertChars.put((char) 65170, (char) 1576); //ﺒ
        convertChars.put((char) 2209, (char) 1576); //ࢡ

        // pe پ
        convertChars.put((char) 64344, (char) 1662); //ﭘ
        convertChars.put((char) 64345, (char) 1662); //ﭙ
        convertChars.put((char) 64342, (char) 1662); //ﭖ
        convertChars.put((char) 64343, (char) 1662); //ﭗ

        // te ت
        convertChars.put((char) 65173, (char) 1578); //ﺕ
        convertChars.put((char) 65174, (char) 1578); //ﺖ
        convertChars.put((char) 65175, (char) 1578); //ﺗ
        convertChars.put((char) 65176, (char) 1578); //ﺘ


        //the ث
        convertChars.put((char) 65178, (char) 1579); //ﺚ
        convertChars.put((char) 65180, (char) 1579); //ﺜ
        convertChars.put((char) 65179, (char) 1579); //ﺛ
        convertChars.put((char) 65177, (char) 1579); //ﺙ

        //jim ج
        convertChars.put((char) 65182, (char) 1580); //ﺞ
        convertChars.put((char) 65181, (char) 1580); //ﺝ
        convertChars.put((char) 65183, (char) 1580); //ﺟ
        convertChars.put((char) 65184, (char) 1580); //ﺠ

        //che چ
        convertChars.put((char) 64380, (char) 1670); //ﭼ
        convertChars.put((char) 64381, (char) 1670); //ﭽ

        //heh ح
        convertChars.put((char) 65186, (char) 1581); //ﺢ
        convertChars.put((char) 65187, (char) 1581); //ﺣ
        convertChars.put((char) 65188, (char) 1581); //ﺤ
        convertChars.put((char) 65185, (char) 1581); //ﺡ

        //khe خ
        convertChars.put((char) 65189, (char) 1582); //ﺥ
        convertChars.put((char) 65190, (char) 1582); //ﺦ
        convertChars.put((char) 65191, (char) 1582); //ﺧ
        convertChars.put((char) 65192, (char) 1582); //ﺨ

        //dal د
        convertChars.put((char) 65193, (char) 1583); //ﺩ
        convertChars.put((char) 65194, (char) 1583); //ﺪ

        //zal ذ
        convertChars.put((char) 65196, (char) 1584); //ﺬ
        convertChars.put((char) 65195, (char) 1584); //ﺫ

        //re ر
        convertChars.put((char) 65197, (char) 1585); //ﺭ
        convertChars.put((char) 1683, (char) 1585); //ړ
        convertChars.put((char) 1684, (char) 1585); //ڔ
        convertChars.put((char) 1685, (char) 1585); //ڕ
        convertChars.put((char) 65198, (char) 1585); //ﺮ

        //ze ز
        convertChars.put((char) 65200, (char) 1586); //ﺰ
        convertChars.put((char) 65199, (char) 1586); //ﺯ

        //sin س
        convertChars.put((char) 65201, (char) 1587); //ﺱ
        convertChars.put((char) 65202, (char) 1587); //ﺲ
        convertChars.put((char) 65203, (char) 1587); //ﺳ
        convertChars.put((char) 65204, (char) 1587); //ﺴ

        //shin ش
        convertChars.put((char) 65205, (char) 1588); //ﺵ
        convertChars.put((char) 65206, (char) 1588); //ﺶ
        convertChars.put((char) 65207, (char) 1588); //ﺷ
        convertChars.put((char) 65208, (char) 1588); //ﺸ

        //sad ص
        convertChars.put((char) 65211, (char) 1589); //ﺻ
        convertChars.put((char) 65212, (char) 1589); //ﺼ
        convertChars.put((char) 65210, (char) 1589); //ﺺ
        convertChars.put((char) 65209, (char) 1589); //ﺹ

        //zad ض
        convertChars.put((char) 65213, (char) 1590); //ﺽ
        convertChars.put((char) 65216, (char) 1590); //ﻀ
        convertChars.put((char) 65215, (char) 1590); //ﺿ
        convertChars.put((char) 65214, (char) 1590); //ﺾ

        //ta ط
        convertChars.put((char) 65217, (char) 1591); //ﻁ
        convertChars.put((char) 65218, (char) 1591); //ﻂ
        convertChars.put((char) 65219, (char) 1591); //ﻃ
        convertChars.put((char) 65220, (char) 1591); //ﻄ

        //za ظ
        convertChars.put((char) 65223, (char) 1592); //ﻇ
        convertChars.put((char) 65224, (char) 1592); //ﻈ
        convertChars.put((char) 65221, (char) 1592); //ﻅ
        convertChars.put((char) 65222, (char) 1592); //ﻆ

        //eyn ع
        convertChars.put((char) 65225, (char) 1593); //ﻉ
        convertChars.put((char) 65226, (char) 1593); //ﻊ
        convertChars.put((char) 65227, (char) 1593); //ﻋ
        convertChars.put((char) 65228, (char) 1593); //ﻌ

        //gheyn غ
        convertChars.put((char) 65229, (char) 1594); //ﻍ
        convertChars.put((char) 65231, (char) 1594); //ﻏ
        convertChars.put((char) 65230, (char) 1594); //ﻎ
        convertChars.put((char) 65232, (char) 1594); //ﻐ

        //fe ف
        convertChars.put((char) 65233, (char) 1601); //ﻑ
        convertChars.put((char) 65234, (char) 1601); //ﻒ
        convertChars.put((char) 65235, (char) 1601); //ﻓ
        convertChars.put((char) 65236, (char) 1601); //ﻔ

        // ghaf ق
        convertChars.put((char) 65237, (char) 1602); //ﻕ
        convertChars.put((char) 65239, (char) 1602); //ﻗ
        convertChars.put((char) 65240, (char) 1602); //ﻘ
        convertChars.put((char) 65238, (char) 1602); //ﻖ

        // kaf ک
        convertChars.put((char) 1706, (char) 1705); //ڪ
        convertChars.put((char) 1707, (char) 1705); //ګ
        convertChars.put((char) 1708, (char) 1705); //ڬ
        convertChars.put((char) 1709, (char) 1705); //ڭ
        convertChars.put((char) 1710, (char) 1705); //ڮ
        convertChars.put((char) 65241, (char) 1705); //ﻙ
        convertChars.put((char) 65242, (char) 1705); //ﻚ
        convertChars.put((char) 65244, (char) 1705); //ﻜ
        convertChars.put((char) 65243, (char) 1705); //ﻛ
        convertChars.put((char) 64398, (char) 1705); //ﮎ
        convertChars.put((char) 64399, (char) 1705); //ﮏ
        convertChars.put((char) 64400, (char) 1705); //ﮐ
        convertChars.put((char) 64401, (char) 1705); //ﮑ
        convertChars.put((char) 1603, (char) 1705); //ك

        // gaf گ
        convertChars.put((char) 64403, (char) 1711); //ﮓ
        convertChars.put((char) 64404, (char) 1711); //ﮔ
        convertChars.put((char) 64405, (char) 1711); //ﮕ
        convertChars.put((char) 64402, (char) 1711); //ﮒ

        // lam ل
        convertChars.put((char) 65247, (char) 1604); //ﻟ
        convertChars.put((char) 65245, (char) 1604); //ﻝ
        convertChars.put((char) 65246, (char) 1604); //ﻞ
        convertChars.put((char) 65248, (char) 1604); //ﻠ

        // mim م
        convertChars.put((char) 65249, (char) 1605); //ﻡ
        convertChars.put((char) 65250, (char) 1605); //ﻢ
        convertChars.put((char) 65251, (char) 1605); //ﻣ
        convertChars.put((char) 65252, (char) 1605); //ﻤ

        // nun ن
        convertChars.put((char) 65253, (char) 1606); //ﻥ
        convertChars.put((char) 65254, (char) 1606); //ﻦ
        convertChars.put((char) 65255, (char) 1606); //ﻧ
        convertChars.put((char) 65256, (char) 1606); //ﻨ

        // vav و
        convertChars.put((char) 65261, (char) 1608); //ﻭ
        convertChars.put((char) 65262, (char) 1608); //ﻮ
        convertChars.put((char) 65157, (char) 1608); //ﺅ
        convertChars.put((char) 65158, (char) 1608); //ﺆ
        convertChars.put((char) 01654, (char) 1608); //ٶ
        convertChars.put((char) 01655, (char) 1608); //ٷ
        convertChars.put((char) 1572, (char) 1608); //  ؤ  to و

        // he ه
        convertChars.put((char) 65257, (char) 1607); //ﻩ
        convertChars.put((char) 65258, (char) 1607); //ﻪ
        convertChars.put((char) 65259, (char) 1607); //ﻫ
        convertChars.put((char) 65260, (char) 1607); //ﻬ
        convertChars.put((char) 1726, (char) 1607); //ھ
        convertChars.put((char) 1729, (char) 1607); //ہ
        convertChars.put((char) 1749, (char) 1607); //ە
        convertChars.put((char) 1730, (char) 1607); //ۂ
        convertChars.put((char) 1728, (char) 1607); //ۀ
        convertChars.put((char) 64426, (char) 1607); //ﮪ
        convertChars.put((char) 64427, (char) 1607); //ﮫ
        convertChars.put((char) 64428, (char) 1607); //ﮬ
        convertChars.put((char) 64429, (char) 1607); //ﮭ
        convertChars.put((char) 64420, (char) 1607); //ﮤ
        convertChars.put((char) 64421, (char) 1607); //ﮥ
        convertChars.put((char) 64422, (char) 1607); //ﮦ

        convertChars.put((char) 1577, (char) 1607); //ة
        convertChars.put((char) 1731, (char) 1607); //ۃ
        convertChars.put((char) 65171, (char) 1607); //ﺓ
        convertChars.put((char) 65172, (char) 1607); //ﺔ

        // ye ی
        convertChars.put((char) 1741, (char) 1740); //ۍ
        convertChars.put((char) 1742, (char) 1740); //ێ
        convertChars.put((char) 1744, (char) 1740); //ې
        convertChars.put((char) 1745, (char) 1740); //ۑ
        convertChars.put((char) 1746, (char) 1740); //ے
        convertChars.put((char) 65265, (char) 1740); //ﻱ
        convertChars.put((char) 65266, (char) 1740); //ﻲ
        convertChars.put((char) 65268, (char) 1740); //ﻴ
        convertChars.put((char) 65267, (char) 1740); //ﻳ
        convertChars.put((char) 65263, (char) 1740); //ﻯ
        convertChars.put((char) 65264, (char) 1740); //ﻰ
        convertChars.put((char) 64508, (char) 1740); //ﯼ
        convertChars.put((char) 64509, (char) 1740); //ﯽ
        convertChars.put((char) 64510, (char) 1740); //ﯾ
        convertChars.put((char) 64511, (char) 1740); //ﯿ
        convertChars.put((char) 1610, (char) 1740); //ي
        convertChars.put((char) 1609, (char) 1740); //ى

        // ee ئ
        convertChars.put((char) 65164, (char) 1740); //ﺌ
        convertChars.put((char) 65163, (char) 1740); //ﺋ
        convertChars.put((char) 65161, (char) 1740); //ﺉ
        convertChars.put((char) 65162, (char) 1740); //ﺊ
        convertChars.put((char) 1747, (char) 1740); //ۓ
        convertChars.put((char) 1656, (char) 1740); //ٸ
        convertChars.put((char) 2216, (char) 1740); //ࢨ
        convertChars.put((char) 1574, (char) 1740); //'ئ'

        // alef ا
        convertChars.put((char) 65165, (char) 1575); //ﺍ
        convertChars.put((char) 65166, (char) 1575); //ﺎ
        convertChars.put((char) 1573, (char) 1575); // إ to ا //إ
        convertChars.put((char) 65159, (char) 1575); //ﺇ
        convertChars.put((char) 65160, (char) 1575); //ﺈ
        convertChars.put((char) 1651, (char) 1575); //ٳ
        convertChars.put((char) 1571, (char) 1575); //أ
        convertChars.put((char) 65156, (char) 1575); //ﺄ
        convertChars.put((char) 1653, (char) 1575); //ٵ
        convertChars.put((char) 1650, (char) 1575); //ٲ
        convertChars.put((char) 64829, (char) 1575); // ﴽ to ا  //ﴽ
        convertChars.put((char) 64828, (char) 1575); //ﴼ
        convertChars.put((char) 64336, (char) 1575);// ٱ to ا
        convertChars.put((char) 65155, (char) 1575);// ﺃ to ا
        convertChars.put((char) 64337, (char) 1575); //ﭑ
        convertChars.put((char) 1649, (char) 1575); //ٱ


        // Erab dictionary //todo (char) 0 =>null
        convertChars.put((char) 1560, (char) 0);  //	ؘ
        convertChars.put((char) 1561, (char) 0);  //	ؙ
        convertChars.put((char) 1562, (char) 0);  //	ؚ
        convertChars.put((char) 1611, (char) 0);  //	ً
        convertChars.put((char) 1612, (char) 0);  //	ٌ
        convertChars.put((char) 1613, (char) 0);  //	ٍ
        convertChars.put((char) 1614, (char) 0);  //	َ
        convertChars.put((char) 1615, (char) 0);  //	ُ
        convertChars.put((char) 1616, (char) 0);  //	ِ
        convertChars.put((char) 1617, (char) 0);  //	 ّ
        convertChars.put((char) 1618, (char) 0);  //	ْ
        convertChars.put((char) 65136, (char) 0);  //	ﹰ
        convertChars.put((char) 65138, (char) 0);  //	ﹲ
        convertChars.put((char) 65140, (char) 0);  //	ﹴ
        convertChars.put((char) 65142, (char) 0);  //	ﹶ
        convertChars.put((char) 65144, (char) 0);  //	ﹸ
        convertChars.put((char) 65146, (char) 0);  //	ﹺ
        convertChars.put((char) 65148, (char) 0);  //	ﹼ
        convertChars.put((char) 65150, (char) 0);  //	ﹾ
        convertChars.put((char) 2291, (char) 0);  //	ࣳ
        convertChars.put((char) 2302, (char) 0);  //	ࣾ
        convertChars.put((char) 2277, (char) 0);  //	ࣥ
//    convertChars.put((char) 1569, (char) 0);  //	ء
        convertChars.put((char) 1620, (char) 0);  //	ٔ
        convertChars.put((char) 1621, (char) 0);  //	ٕ   // hamza_below
        convertChars.put((char) 1600, (char) 0);   // tatweel

        // Hamza
        convertChars.put((char) 1652, (char) 0); // high_hamza
        convertChars.put((char) 1631, (char) 0);// hamza_below

        // convertChars
        convertChars.put(digit1From, (char) (0 + 48));
        convertChars.put((char) 1777, (char) (1 + 48));
        convertChars.put((char) 1778, (char) (2 + 48));
        convertChars.put((char) 1779, (char) (3 + 48));
        convertChars.put((char) 1780, (char) (4 + 48));
        convertChars.put((char) 1781, (char) (5 + 48));
        convertChars.put((char) 1782, (char) (6 + 48));
        convertChars.put((char) 1783, (char) (7 + 48));
        convertChars.put((char) 1784, (char) (8 + 48));
        convertChars.put(digit1To, (char) (9 + 48));
        convertChars.put(digit2From, (char) (0 + 48));
        convertChars.put((char) 1633, (char) (1 + 48));
        convertChars.put((char) 1634, (char) (2 + 48));
        convertChars.put((char) 1635, (char) (3 + 48));
        convertChars.put((char) 1636, (char) (4 + 48));
        convertChars.put((char) 1637, (char) (5 + 48));
        convertChars.put((char) 1638, (char) (6 + 48));
        convertChars.put((char) 1639, (char) (7 + 48));
        convertChars.put((char) 1640, (char) (8 + 48));
        convertChars.put(digit2To, (char) (9 + 48));
        // ==== Persian number words → String digits (units / tens / hundreds; colloquials included) ====
        numberWordToValue.put("صفر", "0");
        numberWordToValue.put("یک", "1");
        numberWordToValue.put("دو", "2");
        numberWordToValue.put("سه", "3");
        numberWordToValue.put("چهار", "4");
        numberWordToValue.put("پنج", "5");
        numberWordToValue.put("شش", "6");
        numberWordToValue.put("شیش", "6");
        numberWordToValue.put("هفت", "7");
        numberWordToValue.put("هشت", "8");
        numberWordToValue.put("نه", "9");

        numberWordToValue.put("ده", "10");
        numberWordToValue.put("بیست", "20");
        numberWordToValue.put("سی", "30");
        numberWordToValue.put("چهل", "40");
        numberWordToValue.put("پنجاه", "50");
        numberWordToValue.put("شصت", "60");
        numberWordToValue.put("هفتاد", "70");
        numberWordToValue.put("هشتاد", "80");
        numberWordToValue.put("نود", "90");

        numberWordToValue.put("صد", "100");
        numberWordToValue.put("دویست", "200");
        numberWordToValue.put("سیصد", "300");
        numberWordToValue.put("چهارصد", "400");
        numberWordToValue.put("پانصد", "500");
        numberWordToValue.put("پونصد", "500");
        numberWordToValue.put("ششصد", "600");
        numberWordToValue.put("شیشصد", "600");
        numberWordToValue.put("هفتصد", "700");
        numberWordToValue.put("هشتصد", "800");
        numberWordToValue.put("نهصد", "900");

    }

    public static String normalizeString(String value) {
        if (value == null) {
            return null;
        }
        value = value.toUpperCase();
        value = cleanPersianText(value);
        value = normalizeNumbers(value);
        String[] split = StringUtils.split(value, space);//for extra space
        return StringUtils.join(split, space);
    }


    private static String cleanPersianText(String stringInput) {
        StringBuilder sb = new StringBuilder(stringInput.length());
        for (int i = 0; i < stringInput.length(); i++) {
            Character replaceCharacter = convertChars.get(stringInput.charAt(i));
            if (replaceCharacter == null) {
                sb.append(stringInput.charAt(i));
            } else if (replaceCharacter != (char) 0) {
                sb.append(replaceCharacter);
            }
        }
        return sb.toString().trim();
    }

    // add leading zeros to nationalId
    public static String normalizeNationalId(String code) {
        if (StringUtils.isBlank(code)) {
            return null;
        }
        return StringUtils.leftPad(code.trim(), 10, '0');
    }

    private static String normalizeNumbers(String number) {
        if (StringUtils.isBlank(number)) {
            return number;
        }

        // 1) Clean/normalize Persian chars and spaces first.
        String s = cleanPersianText(number);

        // 2) Expand fused "XوY" into "X و Y" repeatedly until stable.
        //    Handles things like: "بیستوچهار", "هفتصدو بیستو یک", etc.
        String prev;
        do {
            prev = s;
            s = fusedVavSplitter.matcher(s).replaceAll("$1 و $2");
        } while (!prev.equals(s));

        // 3) Replace each number-word span with its digit string.
        Matcher m = numberWordSpan.matcher(s);
        StringBuffer out = new StringBuffer();
        while (m.find()) {
            String span = m.group();
            String digits = numberWordsToDigits(span);
            if (digits == null) {
                // If something inside the span wasn't recognized, leave it as-is.
                m.appendReplacement(out, Matcher.quoteReplacement(span));
            } else {
                m.appendReplacement(out, digits);
            }
        }
        m.appendTail(out);

        return out.toString();
    }

    /** Converts a span like "پانصد و بیست و سه" or "بیست سه" into "523" / "23".
     *  Returns null if any token isn't a recognized number word. */
    private static String numberWordsToDigits(String span) {
        String[] parts = span.trim().split("\\s+");
        int sum = 0;

        for (String p : parts) {
            if ("و".equals(p)) continue; // ignore the connector

            String val = numberWordToValue.get(p);
            if (val == null) {
                return null; // unknown token -> don't convert this span
            }
            sum += Integer.parseInt(val); // add hundreds/tens/units
        }
        return String.valueOf(sum);
    }


}
