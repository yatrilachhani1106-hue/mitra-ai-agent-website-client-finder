package com.nextleval.mitra;

/**
 * Outreach drafts — same warm Roman-Hinglish templates as the Mitra agent.
 * Mitra NEVER sends by itself: the user reads, approves, then taps Send
 * inside their own WhatsApp / Instagram.
 */
public final class Messages {
    private Messages() {
    }

    public static final String STUDIO = "Next Leval Design Studio";
    public static final String INSTAGRAM = "nextleval_designstudio";
    public static final String WEBSITE = "nextlevaldesignstudio.club";
    public static final String BOOKING =
            "https://muse.ai/s/service-booking-form-xcn6wxl757xrxexa/iZlYiBVNUdPFEwOIhMT-COo8DdR-5AaxP7RGpxTMZGc";

    public static String whatsappDraft(Lead l) {
        StringBuilder b = new StringBuilder();
        b.append("Namaste ").append(l.business).append(" team 🙏\n\n");
        b.append("Main Yaatri, ").append(STUDIO).append(" se. ");
        if ("none".equals(l.websiteStatus)) {
            b.append("Dekha aapke business ki abhi apni website nahi hai — ");
        } else if ("social".equals(l.websiteStatus)) {
            b.append("Dekha aap sirf Instagram par hain, apni website nahi hai — ");
        } else {
            b.append("Aapki online presence dekhi — ");
        }
        b.append("hum ").append(l.category.isEmpty() ? "local businesses" : l.category)
                .append(" ke liye premium website banate hain jisse customer seedha ")
                .append("WhatsApp par order/booking kar sake.\n\n");
        b.append("Chahein to pehle ek FREE demo homepage bana kar dikha dun? ")
                .append("Pasand aaye tabhi aage badhenge.\n\n");
        b.append("Hamara kaam: instagram.com/").append(INSTAGRAM).append("\n");
        b.append("Website: ").append(WEBSITE).append("\n");
        b.append("Book a Service: ").append(BOOKING);
        return b.toString();
    }

    /** Short demo-first follow-up for leads who did not reply. */
    public static String demoFirstDraft(Lead l) {
        return "Namaste " + l.business + " team 🙏\n\n"
                + "Maine aapke liye ek FREE demo homepage design banaya hai — "
                + "photo bhej dun? Pasand aaye to website bana denge, "
                + "nahi to koi baat nahi.\n\n"
                + "— Yaatri, " + STUDIO + "\n"
                + "instagram.com/" + INSTAGRAM;
    }

    public static String instagramDraft(Lead l) {
        return "Hi " + l.business + " team! Aapka page bahut achha laga. "
                + "Hum " + STUDIO + " se premium websites banate hain — "
                + "chahein to aapke liye ek free demo homepage bana kar dikhaun? "
                + "— Yaatri (@" + INSTAGRAM + ")";
    }
}
