package com.nextleval.mitra;

import org.json.JSONException;
import org.json.JSONObject;

/** One website-client lead. Mirrors the Mitra agent's leads.csv columns. */
public class Lead {
    public long id;
    public String business = "";
    public String category = "";
    public String city = "";
    public String phone = "";        // digits, with country code if known
    public String instagram = "";    // handle without @
    /** none | social | live | broken */
    public String websiteStatus = "none";
    public double rating = 0;        // 0 = unknown
    public boolean recentlyOpened = false;
    /** new | sent | replied | client | not_interested */
    public String status = "new";
    public long createdAt = System.currentTimeMillis();
    public long followUpAt = 0;

    public int score() {
        return Scoring.score(this);
    }

    public JSONObject toJson() {
        JSONObject o = new JSONObject();
        try {
            o.put("id", id);
            o.put("business", business);
            o.put("category", category);
            o.put("city", city);
            o.put("phone", phone);
            o.put("instagram", instagram);
            o.put("websiteStatus", websiteStatus);
            o.put("rating", rating);
            o.put("recentlyOpened", recentlyOpened);
            o.put("status", status);
            o.put("createdAt", createdAt);
            o.put("followUpAt", followUpAt);
        } catch (JSONException ignored) {
        }
        return o;
    }

    public static Lead fromJson(JSONObject o) {
        Lead l = new Lead();
        l.id = o.optLong("id");
        l.business = o.optString("business");
        l.category = o.optString("category");
        l.city = o.optString("city");
        l.phone = o.optString("phone");
        l.instagram = o.optString("instagram");
        l.websiteStatus = o.optString("websiteStatus", "none");
        l.rating = o.optDouble("rating", 0);
        l.recentlyOpened = o.optBoolean("recentlyOpened", false);
        l.status = o.optString("status", "new");
        l.createdAt = o.optLong("createdAt", System.currentTimeMillis());
        l.followUpAt = o.optLong("followUpAt", 0);
        return l;
    }
}
