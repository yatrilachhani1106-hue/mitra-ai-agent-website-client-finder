package com.nextleval.mitra;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Mitra — AI website-client finder, on your phone.
 * Add a business -> Mitra scores it -> one tap opens WhatsApp with a
 * ready draft. You always press Send yourself. Fully offline.
 */
public class MainActivity extends Activity {

    private static final int NAVY = Color.parseColor("#0B1226");
    private static final int CARD = Color.parseColor("#16203F");
    private static final int GOLD = Color.parseColor("#D4AF37");
    private static final int WHITE = Color.parseColor("#F5F1E6");
    private static final int MUTED = Color.parseColor("#9AA6C7");
    private static final int GREEN = Color.parseColor("#25D366");

    private LeadStore store;
    private List<Lead> leads = new ArrayList<>();
    private LinearLayout listBox;
    private TextView statsView;
    private EditText searchView;
    private String filter = "all";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        store = new LeadStore(this);
        leads = store.load();
        buildUi();
        render();
    }

    // ---------- UI scaffolding ----------

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable bg(int color, int radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radiusDp));
        return d;
    }

    private TextView text(String s, float size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private Button button(String label, int bgColor, int fgColor) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(fgColor);
        b.setAllCaps(false);
        b.setBackground(bg(bgColor, 12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dp(44));
        lp.setMargins(dp(4), dp(4), dp(4), dp(4));
        b.setLayoutParams(lp);
        b.setPadding(dp(14), 0, dp(14), 0);
        return b;
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(NAVY);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(20), dp(16), dp(32));
        scroll.addView(root);

        root.addView(text("🤖 Mitra", 30, GOLD, true));
        root.addView(text("AI Website-Client Finder • Next Leval Design Studio", 13, MUTED, false));

        statsView = text("", 15, WHITE, true);
        statsView.setPadding(0, dp(14), 0, dp(6));
        root.addView(statsView);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        Button add = button("＋ Lead Add Karo", GOLD, NAVY);
        add.setOnClickListener(v -> showAddDialog());
        Button sample = button("Sample Leads", CARD, WHITE);
        sample.setOnClickListener(v -> addSamples());
        actions.addView(add);
        actions.addView(sample);
        root.addView(actions);

        searchView = new EditText(this);
        searchView.setHint("Search business / city…");
        searchView.setHintTextColor(MUTED);
        searchView.setTextColor(WHITE);
        searchView.setBackground(bg(CARD, 12));
        searchView.setPadding(dp(14), dp(10), dp(14), dp(10));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        slp.setMargins(0, dp(10), 0, dp(6));
        searchView.setLayoutParams(slp);
        searchView.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) { render(); }
            public void afterTextChanged(android.text.Editable s) { }
        });
        root.addView(searchView);

        LinearLayout filters = new LinearLayout(this);
        filters.setOrientation(LinearLayout.HORIZONTAL);
        String[][] fs = {{"all", "Sab"}, {"new", "New"}, {"sent", "Sent"},
                {"replied", "Replied"}, {"client", "Client"}};
        for (String[] f : fs) {
            Button fb = button(f[1], CARD, WHITE);
            fb.setOnClickListener(v -> { filter = f[0]; render(); });
            filters.addView(fb);
        }
        ScrollView fscroll = new ScrollView(this);
        // horizontal filter row inside its own scroll container is overkill;
        // the row fits most phones, so add it directly.
        root.addView(filters);

        listBox = new LinearLayout(this);
        listBox.setOrientation(LinearLayout.VERTICAL);
        root.addView(listBox);

        TextView foot = text("\nMitra kabhi khud message nahi bhejta — draft ready karta hai, "
                + "Send tum dabate ho. Data sirf is phone par rehta hai.", 12, MUTED, false);
        root.addView(foot);

        setContentView(scroll);
    }

    // ---------- rendering ----------

    private void render() {
        Collections.sort(leads, (a, b) -> Integer.compare(b.score(), a.score()));
        int hot = 0, sent = 0, replied = 0, clients = 0;
        for (Lead l : leads) {
            if (l.score() >= 85) hot++;
            if ("sent".equals(l.status)) sent++;
            if ("replied".equals(l.status)) replied++;
            if ("client".equals(l.status)) clients++;
        }
        statsView.setText("Leads: " + leads.size() + "   🔥 Hot: " + hot
                + "   Sent: " + sent + "   Replied: " + replied + "   Client: " + clients);

        listBox.removeAllViews();
        String q = searchView == null ? "" : searchView.getText().toString().trim().toLowerCase(Locale.ROOT);
        int shown = 0;
        for (Lead l : leads) {
            if (!"all".equals(filter) && !filter.equals(l.status)) continue;
            if (!q.isEmpty() && !(l.business + " " + l.city + " " + l.category)
                    .toLowerCase(Locale.ROOT).contains(q)) continue;
            listBox.addView(leadCard(l));
            shown++;
        }
        if (shown == 0) {
            TextView empty = text("\nAbhi koi lead nahi hai.\n"
                    + "Google Maps par bina-website wale business dhundho aur "
                    + "“Lead Add Karo” dabao — ya Sample Leads se try karo.",
                    15, MUTED, false);
            listBox.addView(empty);
        }
    }

    private View leadCard(Lead l) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(bg(CARD, 16));
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(6), 0, dp(6));
        card.setLayoutParams(lp);

        int score = l.score();
        card.addView(text(l.business + "   " + Scoring.label(score) + " " + score, 17, WHITE, true));
        StringBuilder sub = new StringBuilder();
        if (!l.category.isEmpty()) sub.append(l.category);
        if (!l.city.isEmpty()) sub.append(sub.length() > 0 ? " • " : "").append(l.city);
        sub.append(" • Website: ").append(websiteLabel(l.websiteStatus));
        if (l.rating > 0) sub.append(" • ★ ").append(l.rating);
        if (l.recentlyOpened) sub.append(" • 🆕 New opening");
        card.addView(text(sub.toString(), 13, MUTED, false));
        card.addView(text("Status: " + statusLabel(l.status)
                + (l.followUpAt > 0 ? " • Follow-up: " + date(l.followUpAt) : ""), 13, GOLD, false));

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        Button wa = button("WhatsApp Draft", GREEN, Color.BLACK);
        wa.setOnClickListener(v -> openWhatsApp(l, Messages.whatsappDraft(l)));
        Button demo = button("Demo-First", GOLD, NAVY);
        demo.setOnClickListener(v -> openWhatsApp(l, Messages.demoFirstDraft(l)));
        Button more = button("⋯", NAVY, WHITE);
        more.setOnClickListener(v -> showLeadActions(l));
        row.addView(wa);
        row.addView(demo);
        row.addView(more);
        card.addView(row);
        card.setOnClickListener(v -> showLeadActions(l));
        return card;
    }

    private String websiteLabel(String s) {
        switch (s) {
            case "none": return "nahi hai";
            case "social": return "sirf Instagram";
            case "broken": return "broken";
            default: return "hai";
        }
    }

    private String statusLabel(String s) {
        switch (s) {
            case "new": return "New";
            case "sent": return "Sent";
            case "replied": return "Replied";
            case "client": return "Client 🎉";
            case "not_interested": return "Not interested";
            default: return s;
        }
    }

    private String date(long ms) {
        return new SimpleDateFormat("d MMM", Locale.ENGLISH).format(new Date(ms));
    }

    // ---------- actions ----------

    private void persist() {
        store.save(leads);
        render();
    }

    private void openWhatsApp(Lead l, String draft) {
        String num = Scoring.whatsappNumber(l.phone);
        if (num.length() < 10) {
            Toast.makeText(this, "Is lead ka phone number nahi hai", Toast.LENGTH_LONG).show();
            return;
        }
        String url = "https://wa.me/" + num + "?text=" + Uri.encode(draft);
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            if ("new".equals(l.status)) {
                l.status = "sent";
                l.followUpAt = System.currentTimeMillis() + 2L * 24 * 60 * 60 * 1000;
                persist();
            }
        } catch (Exception e) {
            Toast.makeText(this, "WhatsApp nahi khula", Toast.LENGTH_LONG).show();
        }
    }

    private void showLeadActions(Lead l) {
        String[] items = {
                "Instagram DM draft copy karo",
                "Instagram profile kholo",
                "Status: Replied",
                "Status: Client 🎉",
                "Status: Not interested",
                "Status: New (reset)",
                "Lead delete karo"
        };
        new AlertDialog.Builder(this)
                .setTitle(l.business)
                .setItems(items, (d, which) -> {
                    switch (which) {
                        case 0:
                            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                            cm.setPrimaryClip(ClipData.newPlainText("mitra", Messages.instagramDraft(l)));
                            Toast.makeText(this, "DM draft copy ho gaya", Toast.LENGTH_SHORT).show();
                            break;
                        case 1:
                            if (l.instagram.trim().isEmpty()) {
                                Toast.makeText(this, "Instagram handle nahi hai", Toast.LENGTH_SHORT).show();
                            } else {
                                startActivity(new Intent(Intent.ACTION_VIEW,
                                        Uri.parse("https://instagram.com/" + l.instagram.trim())));
                            }
                            break;
                        case 2: l.status = "replied"; persist(); break;
                        case 3: l.status = "client"; persist(); break;
                        case 4: l.status = "not_interested"; persist(); break;
                        case 5: l.status = "new"; l.followUpAt = 0; persist(); break;
                        case 6:
                            leads.remove(l);
                            persist();
                            Toast.makeText(this, "Lead delete ho gaya", Toast.LENGTH_SHORT).show();
                            break;
                    }
                })
                .show();
    }

    private EditText field(LinearLayout parent, String hint, int inputType) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setInputType(inputType);
        parent.addView(e);
        return e;
    }

    private void showAddDialog() {
        ScrollView sv = new ScrollView(this);
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(8), dp(20), dp(8));
        sv.addView(form);

        EditText business = field(form, "Business name *", InputType.TYPE_CLASS_TEXT);
        EditText category = field(form, "Category (Salon, Boutique, Cafe…)", InputType.TYPE_CLASS_TEXT);
        EditText city = field(form, "City", InputType.TYPE_CLASS_TEXT);
        EditText phone = field(form, "WhatsApp number", InputType.TYPE_CLASS_PHONE);
        EditText insta = field(form, "Instagram handle (bina @)", InputType.TYPE_CLASS_TEXT);
        EditText rating = field(form, "Google rating (jaise 4.8)", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);

        form.addView(text("Website status", 13, MUTED, false));
        Spinner website = new Spinner(this);
        String[] opts = {"Website nahi hai", "Sirf Instagram/social", "Website broken hai", "Website hai"};
        website.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, opts));
        form.addView(website);

        CheckBox recent = new CheckBox(this);
        recent.setText("Recently opened / coming soon");
        form.addView(recent);

        new AlertDialog.Builder(this)
                .setTitle("Lead Add Karo")
                .setView(sv)
                .setPositiveButton("Add + Score", (d, w) -> {
                    String name = business.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(this, "Business name zaroori hai", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Lead l = new Lead();
                    l.id = System.currentTimeMillis();
                    l.business = name;
                    l.category = category.getText().toString().trim();
                    l.city = city.getText().toString().trim();
                    l.phone = phone.getText().toString().trim();
                    l.instagram = insta.getText().toString().trim().replace("@", "");
                    try {
                        l.rating = Double.parseDouble(rating.getText().toString().trim());
                    } catch (Exception ignored) {
                        l.rating = 0;
                    }
                    String[] codes = {"none", "social", "broken", "live"};
                    l.websiteStatus = codes[website.getSelectedItemPosition()];
                    l.recentlyOpened = recent.isChecked();
                    leads.add(l);
                    persist();
                    Toast.makeText(this, name + " • Score " + l.score() + " " + Scoring.label(l.score()),
                            Toast.LENGTH_LONG).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void addSamples() {
        String[][] samples = {
                {"Sample Salon & Spa", "Salon", "Ahmedabad", "9876543210", "samplesalon", "none", "4.8", "yes"},
                {"Sample Boutique", "Boutique", "Surat", "9876543211", "sampleboutique", "social", "4.6", ""},
                {"Sample Cafe", "Cafe", "Gandhinagar", "9876543212", "", "live", "4.2", ""},
        };
        for (String[] s : samples) {
            Lead l = new Lead();
            l.id = System.currentTimeMillis() + leads.size();
            l.business = s[0];
            l.category = s[1];
            l.city = s[2];
            l.phone = s[3];
            l.instagram = s[4];
            l.websiteStatus = s[5];
            l.rating = Double.parseDouble(s[6]);
            l.recentlyOpened = "yes".equals(s[7]);
            leads.add(l);
        }
        persist();
        Toast.makeText(this, "3 sample leads add ho gaye (delete kar sakte ho)", Toast.LENGTH_LONG).show();
    }
}
