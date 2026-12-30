package com.nextleval.mitra;

/**
 * Lead scoring — same weights as the Mitra Python agent (agent.py),
 * so phone and desktop rank leads identically.
 */
public final class Scoring {
    private Scoring() {
    }

    public static int score(Lead l) {
        int s = 0;
        switch (l.websiteStatus) {
            case "none":
                s += 50;
                break;
            case "social":
                s += 35;
                break;
            case "broken":
                s += 30;
                break;
            default: // live website = weak lead
                s += 0;
        }
        if (!l.instagram.trim().isEmpty()) s += 15;
        if (l.rating >= 4.5) s += 20;
        else if (l.rating >= 4.0) s += 10;
        if (digits(l.phone).length() >= 10) s += 15;
        if (l.recentlyOpened) s += 15;
        return s;
    }

    public static String label(int score) {
        if (score >= 85) return "🔥 Hot";
        if (score >= 60) return "⭐ Warm";
        return "• Cold";
    }

    public static String digits(String phone) {
        return phone == null ? "" : phone.replaceAll("[^0-9]", "");
    }

    /** WhatsApp needs full international format; assume India for 10-digit numbers. */
    public static String whatsappNumber(String phone) {
        String d = digits(phone);
        if (d.length() == 10) return "91" + d;
        return d;
    }
}
