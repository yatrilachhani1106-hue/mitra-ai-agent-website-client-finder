package com.nextleval.mitra;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

/** Offline persistence: leads live only on this phone (SharedPreferences JSON). */
public class LeadStore {
    private static final String PREFS = "mitra";
    private static final String KEY = "leads_json";
    private final SharedPreferences prefs;

    public LeadStore(Context ctx) {
        prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public List<Lead> load() {
        List<Lead> out = new ArrayList<>();
        String raw = prefs.getString(KEY, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                out.add(Lead.fromJson(arr.getJSONObject(i)));
            }
        } catch (JSONException ignored) {
        }
        return out;
    }

    public void save(List<Lead> leads) {
        JSONArray arr = new JSONArray();
        for (Lead l : leads) arr.put(l.toJson());
        prefs.edit().putString(KEY, arr.toString()).apply();
    }
}
