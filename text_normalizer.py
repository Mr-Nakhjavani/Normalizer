"""This module provides a class for normalizing text queries in Persian."""
import re
import hashlib

from hazm import Normalizer


class TextNormalizer:
    """
    This class is responsible for normalizing queries in Persian to ensure consistency
    and improve the accuracy of search results.
    This class is implemented based on Hazm library and 
    using it's method to the necessary functions.

    Attributes:
        query (str): The query string to be normalized.

    Methods:
        normalize: Normalizes the query string using implemented functions in this class.
        hazm_normalization: Normalizes the query using Hazm library methods.
        number_converter: Converts numbers from Persian to English.
        remove_special_characters: Removes special characters from the query string.
        convert_to_lower_case: Converts the query string to lower case.
        alef_modify: Replace various forms of Alef with standard Alef and remove Erab after Alef.
        keep_number: Extracts all numbers (including negative and decimal)
            from the string, separated by space.
        replace: Case-insensitive replace of all occurrences of old with new in text.
        string_hash: Returns SHA-1 hash of the input string.
        hex_to_decimal: Converts a hex string (with or without '0x') to decimal string.
        decimal_to_hex: Converts a decimal string to hex string.
        farsi_char_clean: Cleans and normalizes Persian characters using mapping dictionaries.
        _init_persian_char_dicts: Initializes the mapping dictionaries 
            for Persian character normalization.
    """
    _UNITS = {'صفر': 0, 'یک': 1, 'دو': 2, 'سه': 3, 'چهار': 4, 'پنج': 5, 'شش': 6, 'شیش': 6, 'هفت': 7, 'هشت': 8, 'نه': 9}
    _TENS = {'ده': 10, 'بیست': 20, 'سی': 30, 'چهل': 40, 'پنجاه': 50, 'شصت': 60, 'هفتاد': 70, 'هشتاد': 80, 'نود': 90}
    _HUNDREDS = {'صد': 100, 'دویست': 200, 'سیصد': 300, 'چهارصد': 400, 'پانصد': 500, 'پونصد': 500, 'ششصد': 600,
                'شیشصد': 600, 'هفتصد': 700, 'هشتصد': 800, 'نهصد': 900}
    _MULTIPLIERS = {} # {'هزار': 1000, 'میلیون': 1_000_000, 'میلیارد': 1_000_000_000} this is commentd to avoid bugs in cases like : 7 میلیون 500 هزار تومن
    _NUM_WORDS = set(_UNITS) | set(_TENS) | set(_HUNDREDS) | set(_MULTIPLIERS)
    _ALL_WORDS = _NUM_WORDS | {'و'}
    _number_word_pattern = re.compile(
        # first token must be a real number word (units, tens, hundreds, multipliers)
        r'\b(?:' + '|'.join(sorted(_NUM_WORDS, key=len, reverse=True)) + r')'
        # subsequent tokens can be either real number words OR the conjunction 'و'
        r'(?:\s+(?:' + '|'.join(sorted(_ALL_WORDS, key=len, reverse=True)) + r'))*\b'
    )

    def __init__(self):
        self.normalizer = Normalizer(correct_spacing=False)
        self._init_persian_char_dicts()

    def normalize(self, query: str) -> str:
        """
        Normalizes the query string.
        """
        result = self.hazm_normalization(query)
        result = self.number_converter(result)
        result = self.remove_special_characters(result)
        result = self.convert_to_lower_case(result)
        result = self.farsi_char_clean(result)
        result = self.alef_modify(result)
        return result

    def hazm_normalization(self, query: str) -> str:
        """
        Normalizes the query using Hazm library methods.
        """
        return self.normalizer.normalize(query)

    def number_converter(self, number: str) -> str:
        """
        Converts numbers from Persian to English.
        """
        persian_digits = "۰۱۲۳۴۵۶۷۸۹"
        english_digits = "0123456789"
        translation_table = str.maketrans(persian_digits, english_digits)
        return number.translate(translation_table)

    def remove_special_characters(self, query: str) -> str:
        """
        Removes special characters from the query string.
        """
        return re.sub(r'[\u064B-\u0652]', '', query)

    def convert_to_lower_case(self, query: str) -> str:
        """
        Converts the query string to lower case.
        """
        return query.lower()

    def alef_modify(self, s: str) -> str:
        """
        Replace various forms of Alef with standard Alef and remove Erab after Alef.
        """
        if not s:
            return ""
        std_alef = chr(1575)
        alef_modification = [
            1573, 1571, 1570, 1653, 1651, 1650, 1649,
            65153, 65154, 65155, 65156, 65159, 65160,
            65165, 65166, 64336, 64337, 64828, 64829
        ]
        erab_modification = [
            1560, 1561, 1562, 1611, 1612, 1613, 1614,
            1615, 1616, 1617, 1618, 6513, 6513, 6514,
            6514, 6514, 6514, 6514, 6515, 2291, 2302,
            2277, 1569, 1620, 1621
        ]
        result = ''.join(std_alef if ord(
            c) in alef_modification else c for c in s)
        clean = ''
        if result:
            clean += '' if ord(result[0]) in erab_modification else result[0]
            for i in range(1, len(result)):
                if not (ord(result[i]) in erab_modification and ord(result[i - 1]) == ord(std_alef)):
                    clean += result[i]
        return clean

    def keep_number(self, s: str) -> str:
        """
        Extracts all numbers (including negative and decimal) from the string, separated by space.
        """
        if not s:
            return ""
        matches = re.findall(r'-?\d*\.?\d+', s)
        return ' '.join(matches)

    def replace(self, text: str, old: str, new: str) -> str:
        """
        Case-insensitive replace of all occurrences of old with new in text.
        """
        if text is None:
            return None
        if not old:
            return text
        if new is None:
            new = ""
        pattern = re.compile(re.escape(old), re.IGNORECASE)
        return pattern.sub(new, text)

    def string_hash(self, s: str) -> str:
        """
        Returns SHA-1 hash of the input string.
        """
        if s is None:
            return None
        return hashlib.sha1(s.encode('utf-8')).hexdigest()

    def hex_to_decimal(self, value: str) -> str:
        """
        Converts a hex string (with or without '0x') to decimal string.
        """
        if value is None:
            return None
        value = value.strip()
        if not value:
            return ""
        value = value.lower().replace('0x', '')
        try:
            return str(int(value, 16))
        except Exception as ex:
            raise RuntimeError(
                f"Error converting hex '{value}' to decimal") from ex

    def decimal_to_hex(self, value: str) -> str:
        """
        Converts a decimal string to hex string.
        """
        if value is None:
            return None
        value = value.strip()
        if not value:
            return ""
        try:
            return hex(int(value, 10))[2:]
        except Exception:
            raise ValueError("Invalid decimal value") from NotImplementedError

    def farsi_char_clean(self, s: str) -> str:
        """
        Cleans and normalizes Persian characters using mapping dictionaries.
        """
        if s is None:
            return None
        if not s:
            return ""
        s = "".join(self._dict.get(c, c) for c in s)
        s = "".join(chr(1607) if ord(c) == 1577 else c for c in s)
        result = []
        for c in s:
            if c in self._erab:
                if self._erab[c] == -1:
                    continue
                result.append(chr(self._erab[c]))
            else:
                result.append(c)
        return "".join(result)

    def _init_persian_char_dicts(self):
        """
        Initializes mapping dictionaries for Persian characters.
        """
        self._dict = {
            chr(1570): chr(1570), chr(65153): chr(1570),
            chr(65154): chr(1570), chr(1576): chr(1576),
            chr(65167): chr(1576), chr(65168): chr(1576),
            chr(1662): chr(1662), chr(64344): chr(1662),
            chr(1578): chr(1578), chr(65173): chr(1578),
            chr(1579): chr(1579), chr(65178): chr(1579),
            chr(1580): chr(1580), chr(65182): chr(1580),
            chr(1670): chr(1670), chr(64380): chr(1670),
            chr(1581): chr(1581), chr(65186): chr(1581),
            chr(1582): chr(1582), chr(65189): chr(1582),
            chr(1583): chr(1583), chr(65193): chr(1583),
            chr(1584): chr(1584), chr(65196): chr(1584),
            chr(1585): chr(1585), chr(65197): chr(1585),
            chr(1586): chr(1586), chr(65200): chr(1586),
            chr(1688): chr(1688),
            chr(1587): chr(1587), chr(65201): chr(1587),
            chr(1588): chr(1588), chr(65205): chr(1588),
            chr(1589): chr(1589), chr(65211): chr(1589),
            chr(1590): chr(1590), chr(65213): chr(1590),
            chr(1591): chr(1591), chr(65217): chr(1591),
            chr(1592): chr(1592), chr(65223): chr(1592),
            chr(1593): chr(1593), chr(65225): chr(1593),
            chr(1594): chr(1594), chr(65229): chr(1594),
            chr(1601): chr(1601), chr(65233): chr(1601),
            chr(1602): chr(1602), chr(65237): chr(1602),
            chr(1705): chr(1705), chr(1706): chr(1705),
            chr(1603): chr(1705),
            chr(1711): chr(1711), chr(64403): chr(1711),
            chr(1604): chr(1604), chr(65247): chr(1604),
            chr(1605): chr(1605), chr(65249): chr(1605),
            chr(1606): chr(1606), chr(65253): chr(1606),
            chr(1608): chr(1608), chr(65261): chr(1608),
            chr(1572): chr(1572), chr(65157): chr(1572),
            chr(1607): chr(1607), chr(65257): chr(1607),
            chr(1577): chr(1577), chr(65171): chr(1577),
            chr(1740): chr(1740), chr(1610): chr(1740),
            chr(1609): chr(1740),
            chr(1574): chr(1574), chr(65164): chr(1574),
            chr(1575): chr(1575), chr(65165): chr(1575),
            chr(1573): chr(1573), chr(65159): chr(1573),
            chr(65155): chr(65155), chr(1571): chr(65155),
            chr(64829): chr(64829), chr(64828): chr(64829),
            chr(64336): chr(64336), chr(64337): chr(64336),
            chr(1649): chr(64336),
            chr(1569): chr(1569),
            chr(1620): chr(1620), chr(1652): chr(1620),
            chr(1621): chr(1621), chr(1631): chr(1621),
        }
        # Erab mapping: if the value is -1, the character will be removed;
        # otherwise, it will be replaced by the provided mapping.
        self._erab = {
            chr(1560): -1, chr(1561): -1, chr(1562): -1,
            chr(1611): -1, chr(1612): -1, chr(1613): -1,
            chr(1614): -1, chr(1615): -1, chr(1616): -1,
            chr(1617): -1, chr(1618): -1, chr(65136): -1,
            chr(65138): -1, chr(65140): -1, chr(65142): -1,
            chr(65144): -1, chr(65146): -1, chr(65148): -1,
            chr(65150): -1, chr(2291): -1, chr(2302): -1,
            chr(2277): -1, chr(1569): -1, chr(1620): -1, chr(1621): -1,
            chr(1574): 1740, chr(1572): 1608, chr(64829): 1575,
            chr(64336): 1575, chr(65155): 1575, chr(1573): 1575,
        }
        
        
    def normalize_spelled_out_numbers(self, text: str, replace_numbers: bool = True) -> str:
        def preprocess_vav(text):
            number_words_pattern = '|'.join(sorted(self._NUM_WORDS, key=len, reverse=True))
            split_regex = re.compile(r'\b(' + number_words_pattern + r')و(?:\s*)(' + number_words_pattern + r')\b')
            while True:
                new_text = split_regex.sub(r'\1 و \2', text)
                if new_text == text:
                    break
                text = new_text
            return text

        def tokenize_number_words(num_text):
            return num_text.split()

        def parse_number(num_text):
            tokens = tokenize_number_words(num_text)
            total = 0
            current = 0
            for tok in tokens:
                if tok == 'و':
                    continue
                if tok in self._MULTIPLIERS:
                    current = max(current, 1) * self._MULTIPLIERS[tok]
                    total += current
                    current = 0
                elif tok in self._HUNDREDS:
                    current += self._HUNDREDS[tok]
                elif tok in self._TENS:
                    current += self._TENS[tok]
                elif tok in self._UNITS:
                    current += self._UNITS[tok]
                else:
                    return None
            return total + current

        text = preprocess_vav(text)

        def _replace(match):
            num_text = match.group()
            # tokenize (splits on spaces now that we've fixed vav)
            tokens = tokenize_number_words(num_text)
            # If none of the tokens is a real number word, skip replacement
            if not any(tok in self._NUM_WORDS for tok in tokens):
                return num_text
            # Otherwise parse as before
            val = parse_number(num_text)
            if val is None:
                return num_text
            if replace_numbers:
                return str(val)
            else:
                # keep original and append digits
                return f"{num_text} ({val})"


        return self._number_word_pattern.sub(_replace, text)