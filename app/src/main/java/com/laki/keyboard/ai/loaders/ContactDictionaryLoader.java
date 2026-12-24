package com.laki.keyboard.ai.loaders;

import android.content.ContentResolver;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.provider.ContactsContract;
import androidx.core.content.ContextCompat;
import com.laki.keyboard.utils.helpers.LakiLogger;
import java.util.HashSet;
import java.util.Set;

/**
 * Loads contact names from the device and provides them to the AI Engine.
 * This prevents the keyboard from marking friends' names as typos.
 */
public class ContactDictionaryLoader {

    public static Set<String> loadContactNames(Context context) {
        Set<String> names = new HashSet<>();
        
        // Check for permission first
        if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.READ_CONTACTS) 
                != PackageManager.PERMISSION_GRANTED) {
            LakiLogger.w("ContactDictionaryLoader: READ_CONTACTS permission not granted.");
            return names;
        }

        ContentResolver cr = context.getContentResolver();
        String[] projection = new String[]{ContactsContract.Contacts.DISPLAY_NAME};
        
        try (Cursor cursor = cr.query(ContactsContract.Contacts.CONTENT_URI, projection, null, null, null)) {
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    int nameIndex = cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME);
                    if (nameIndex >= 0) {
                        String fullName = cursor.getString(nameIndex);
                        if (fullName != null) {
                            // Split full names into individual words (First, Last, etc.)
                            String[] parts = fullName.split("\\s+");
                            for (String part : parts) {
                                String clean = part.toLowerCase().trim();
                                if (clean.length() >= 2 && clean.matches("[a-z'-]+")) {
                                    names.add(clean);
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            LakiLogger.e("Error loading contacts", e);
        }
        
        LakiLogger.i("ContactDictionaryLoader: Loaded " + names.size() + " unique names from contacts.");
        return names;
    }
}


