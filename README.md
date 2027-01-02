# 🤖 Mitra — AI Agent Website Client Finder

**Mitra** (मित्र, "friend") is an AI agent built for **Next Leval Design Studio** that finds businesses which need a website, scores how good a client they would be, and drafts personalised outreach — so a designer spends time designing, not hunting for leads.

![Python](https://img.shields.io/badge/Python-3776AB?style=flat&logo=python&logoColor=white) ![OpenAI](https://img.shields.io/badge/OpenAI_API-412991?style=flat&logo=openai&logoColor=white) ![HTML5](https://img.shields.io/badge/HTML5-E34F26?style=flat&logo=html5&logoColor=white) ![CSS3](https://img.shields.io/badge/CSS3-1572B6?style=flat&logo=css3&logoColor=white) ![JavaScript](https://img.shields.io/badge/JavaScript-F7DF1E?style=flat&logo=javascript&logoColor=black)

## ✨ What Mitra does

1. **Find** — collects local businesses (name, category, city, phone, website status) from a CSV or list you provide.
2. **Score** — rates each lead 0–100: no website, outdated website, active on Instagram/WhatsApp, reviews, and likely budget.
3. **Draft** — uses the OpenAI API to write a short, personalised WhatsApp/email pitch for each hot lead.
4. **Track** — saves scored leads and drafts to `leads.csv` so follow-ups never get lost.

> ⚠️ Mitra only drafts outreach. A human reviews and sends every message — no spam, no scraping behind logins, and contact details should come from public listings or your own network.

## 📁 Project files

| File | Purpose |
| --- | --- |
| `index.html` | Landing page / website for Mitra (open it in a browser) |
| `mitra_agent.py` | The AI agent: lead scoring + OpenAI outreach drafts |
| `sample_leads.csv` | Example input so you can try it instantly |
| `requirements.txt` | Python dependencies |
| `.env.example` | Template for your API key (never commit a real key) |
| `android/` | Mitra Android app — offline lead scoring + WhatsApp drafts (see `android/README.md`) |

## 🚀 Quick start

```bash
pip install -r requirements.txt
cp .env.example .env   # then paste your OPENAI_API_KEY into .env
python mitra_agent.py sample_leads.csv
```

Without an API key Mitra still scores leads and uses a friendly built-in template for outreach drafts.

## 🌐 Website

The Mitra landing page is live on **GitHub Pages**: https://yatrilachhani1106-hue.github.io/mitra-ai-agent-website-client-finder/ (source: `index.html`, deployed from `main`).

## 👩‍💻 Built by

**Yatri Lachhanee** — Founder & Director, Next Leval Design Studio 🇮🇳

- GitHub: [@yatrilachhani1106-hue](https://github.com/yatrilachhani1106-hue)
- Email: [nextleval26@gmail.com](mailto:nextleval26@gmail.com)
- Instagram: [@nextleval_designstudio](https://www.instagram.com/nextleval_designstudio/)

⭐ *Star this repo if you are building AI agents for small businesses too!*
