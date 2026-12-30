"""Mitra - AI Agent Website Client Finder.

Reads a CSV of local businesses, scores each one as a potential website
client for Next Level Design Studio, and drafts personalised outreach.
A human reviews and sends every message - Mitra never sends anything itself.

Usage:
    python mitra_agent.py sample_leads.csv

Optional: set OPENAI_API_KEY in a .env file (see .env.example) to let the
OpenAI API write the outreach drafts. Without a key, a friendly built-in
template is used instead.
"""

import csv
import os
import sys


def score_lead(lead):
    """Score a business 0-100 as a potential website client."""
    score = 0
    website = (lead.get("website") or "").strip().lower()
    if not website or website in {"none", "no", "-"}:
        score += 40  # No website at all - biggest opportunity
    elif "facebook" in website or "instagram" in website:
        score += 30  # Only a social page, no real website
    else:
        score += 10  # Has a website - may still want a redesign
    if (lead.get("instagram") or "").strip():
        score += 15  # Active online, understands digital marketing
    if (lead.get("phone") or "").strip():
        score += 15  # Reachable on WhatsApp / phone
    try:
        reviews = int(lead.get("reviews") or 0)
    except ValueError:
        reviews = 0
    if reviews >= 50:
        score += 20
    elif reviews >= 10:
        score += 10
    elif reviews > 0:
        score += 5
    if (lead.get("category") or "").strip().lower() in {
        "restaurant", "cafe", "salon", "clinic", "gym", "boutique",
        "hotel", "real estate", "coaching", "jewellery",
    }:
        score += 10  # Categories that win customers with a good website
    return min(score, 100)


def template_pitch(lead):
    name = lead.get("business_name", "your business")
    city = lead.get("city", "your city")
    return (
        f"Hello {name} team, I am Yatri from Next Level Design Studio. "
        f"I noticed businesses like yours in {city} are getting customers "
        "online with a professional website. We design modern, mobile-friendly "
        "websites with WhatsApp enquiry buttons. Would you like a free demo "
        "design for your business?"
    )


def ai_pitch(lead):
    """Draft outreach with the OpenAI API; fall back to the template."""
    api_key = os.getenv("OPENAI_API_KEY")
    if not api_key:
        return template_pitch(lead)
    try:
        from openai import OpenAI

        client = OpenAI(api_key=api_key)
        prompt = (
            "Write a short, friendly WhatsApp pitch (under 70 words) from "
            "Yatri, Founder of Next Level Design Studio, offering a modern "
            f"website to {lead.get('business_name')} "
            f"({lead.get('category')}) in {lead.get('city')}. "
            "Mention a free demo design. No pressure, no spam tone."
        )
        response = client.chat.completions.create(
            model="gpt-4o-mini",
            messages=[{"role": "user", "content": prompt}],
        )
        return response.choices[0].message.content.strip()
    except Exception as error:  # Keep Mitra useful even if the API fails
        print(f"OpenAI draft failed ({error}); using template instead.")
        return template_pitch(lead)


def main():
    input_path = sys.argv[1] if len(sys.argv) > 1 else "sample_leads.csv"
    with open(input_path, newline="", encoding="utf-8") as handle:
        leads = list(csv.DictReader(handle))
    for lead in leads:
        lead["score"] = score_lead(lead)
        lead["outreach_draft"] = ai_pitch(lead) if lead["score"] >= 50 else ""
    leads.sort(key=lambda item: item["score"], reverse=True)
    fieldnames = list(leads[0].keys()) if leads else []
    with open("leads.csv", "w", newline="", encoding="utf-8") as handle:
        writer = csv.DictWriter(handle, fieldnames=fieldnames)
        writer.writeheader()
        writer.writerows(leads)
    print(f"Mitra scored {len(leads)} leads -> leads.csv")
    for lead in leads[:5]:
        print(f"  {lead['score']:>3}  {lead.get('business_name')}")


if __name__ == "__main__":
    main()
