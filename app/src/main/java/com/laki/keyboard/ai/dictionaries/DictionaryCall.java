package com.laki.keyboard.ai.dictionaries;

import android.content.Context;
import com.laki.keyboard.ai.dictionaries.personname.*;
import com.laki.keyboard.ai.dictionaries.words.english.*;
import com.laki.keyboard.ai.dictionaries.words.hinglish.*;
import com.laki.keyboard.ai.loaders.SQLiteDictionaryHelper;

import java.util.HashMap;
import java.util.Map;

public class DictionaryCall {

    public static Map<String, Byte> getDictionaryByLetter(Context context, char letter) {
        if (context != null && com.laki.keyboard.utils.Method.isGitHubDictionaryEnabled()) {
            Map<String, Byte> sqliteDict = SQLiteDictionaryHelper.getInstance(context).getWordsByLetter(letter);
            if (sqliteDict != null && !sqliteDict.isEmpty()) {
                return sqliteDict;
            }
        }

        return getDictionaryByLetter(letter);
    }

    public static Map<String, Byte> getDictionaryByLetter(char letter) {
        letter = Character.toLowerCase(letter);

        Map<String, Byte> result = new HashMap<>();

        switch (letter) {

            case 'a':
                result.putAll(AWordDictionary.getDictionary());
                result.putAll(AHinglishWord.getDictionary());
                result.putAll(APersonNameDictionary.getDictionary());
                break;

            case 'b':
                result.putAll(BWordDictionary.getDictionary());
                result.putAll(BHinglishWord.getDictionary());
                result.putAll(BPersonNameDictionary.getDictionary());
                break;

            case 'c':
                result.putAll(CWordDictionary.getDictionary());
                result.putAll(CHinglishWord.getDictionary());
                result.putAll(CPersonNameDictionary.getDictionary());
                break;

            case 'd':
                result.putAll(DWordDictionary.getDictionary());
                result.putAll(DHinglishWord.getDictionary());
                result.putAll(DPersonNameDictionary.getDictionary());
                break;

            case 'e':
                result.putAll(EWordDictionary.getDictionary());
                result.putAll(EHinglishWord.getDictionary());
                result.putAll(EPersonNameDictionary.getDictionary());
                break;

            case 'f':
                result.putAll(FWordDictionary.getDictionary());
                result.putAll(FHinglishWord.getDictionary());
                result.putAll(FPersonNameDictionary.getDictionary());
                break;

            case 'g':
                result.putAll(GWordDictionary.getDictionary());
                result.putAll(GHinglishWord.getDictionary());
                result.putAll(GPersonNameDictionary.getDictionary());
                break;

            case 'h':
                result.putAll(HWordDictionary.getDictionary());
                result.putAll(HHinglishWord.getDictionary());
                result.putAll(HPersonNameDictionary.getDictionary());
                break;

            case 'i':
                result.putAll(IWordDictionary.getDictionary());
                result.putAll(IHinglishWord.getDictionary());
                result.putAll(IPersonNameDictionary.getDictionary());
                break;

            case 'j':
                result.putAll(JWordDictionary.getDictionary());
                result.putAll(JHinglishWord.getDictionary());
                result.putAll(JPersonNameDictionary.getDictionary());
                break;

            case 'k':
                result.putAll(KWordDictionary.getDictionary());
                result.putAll(KHinglishWord.getDictionary());
                result.putAll(KPersonNameDictionary.getDictionary());
                break;

            case 'l':
                result.putAll(LWordDictionary.getDictionary());
                result.putAll(LHinglishWord.getDictionary());
                result.putAll(LPersonNameDictionary.getDictionary());
                break;

            case 'm':
                result.putAll(MWordDictionary.getDictionary());
                result.putAll(MHinglishWord.getDictionary());
                result.putAll(MPersonNameDictionary.getDictionary());
                break;

            case 'n':
                result.putAll(NWordDictionary.getDictionary());
                result.putAll(NHinglishWord.getDictionary());
                result.putAll(NPersonNameDictionary.getDictionary());
                break;

            case 'o':
                result.putAll(OWordDictionary.getDictionary());
                result.putAll(OHinglishWord.getDictionary());
                result.putAll(OPersonNameDictionary.getDictionary());
                break;

            case 'p':
                result.putAll(PWordDictionary.getDictionary());
                result.putAll(PHinglishWord.getDictionary());
                result.putAll(PPersonNameDictionary.getDictionary());
                break;

            case 'q':
                result.putAll(QWordDictionary.getDictionary());
                result.putAll(QHinglishWord.getDictionary());
                result.putAll(QPersonNameDictionary.getDictionary());
                break;

            case 'r':
                result.putAll(RWordDictionary.getDictionary());
                result.putAll(RHinglishWord.getDictionary());
                result.putAll(RPersonNameDictionary.getDictionary());
                break;

            case 's':
                result.putAll(SWordDictionary.getDictionary());
                result.putAll(SHinglishWord.getDictionary());
                result.putAll(SPersonNameDictionary.getDictionary());
                break;

            case 't':
                result.putAll(TWordDictionary.getDictionary());
                result.putAll(THinglishWord.getDictionary());
                result.putAll(TPersonNameDictionary.getDictionary());
                break;

            case 'u':
                result.putAll(UWordDictionary.getDictionary());
                result.putAll(UHinglishWord.getDictionary());
                result.putAll(UPersonNameDictionary.getDictionary());
                break;

            case 'v':
                result.putAll(VWordDictionary.getDictionary());
                result.putAll(VHinglishWord.getDictionary());
                result.putAll(VPersonNameDictionary.getDictionary());
                break;

            case 'w':
                result.putAll(WWordDictionary.getDictionary());
                result.putAll(WHinglishWord.getDictionary());
                result.putAll(WPersonNameDictionary.getDictionary());
                break;

            case 'x':
                result.putAll(XWordDictionary.getDictionary());
                result.putAll(XHinglishWord.getDictionary());
                result.putAll(XPersonNameDictionary.getDictionary());
                break;

            case 'y':
                result.putAll(YWordDictionary.getDictionary());
                result.putAll(YHinglishWord.getDictionary());
                result.putAll(YPersonNameDictionary.getDictionary());
                break;

            case 'z':
                result.putAll(ZWordDictionary.getDictionary());
                result.putAll(ZHinglishWord.getDictionary());
                result.putAll(ZPersonNameDictionary.getDictionary());
                break;

            default:
                return null;
        }

        return result;
    }
}

