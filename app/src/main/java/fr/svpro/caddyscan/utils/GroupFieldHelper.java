package fr.svpro.caddyscan.utils;

import android.content.Context;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;

import java.util.List;

/**
 * Populates the group AutoCompleteTextView with existing groups from the database.
 */
public class GroupFieldHelper {

    public static void populate(Context context,
                                AutoCompleteTextView actvGroup,
                                List<String> existingGroups) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                context,
                android.R.layout.simple_dropdown_item_1line,
                existingGroups);
        actvGroup.setAdapter(adapter);
        actvGroup.setThreshold(1); // show suggestions after 1 character
    }
}
