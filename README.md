# Kisan Bazaar · کسان بازار

An Android app where Pakistani farmers sell crops directly to buyers, with daily mandi (market) rates and local weather advice.

**Download:** get the latest APK from [Releases](../../releases/latest) and install it on any Android 7.0+ phone.

## Try it

| Role | Phone | Password |
|---|---|---|
| Farmer | `03000000001` | `Kisan@2026` |
| Buyer | `03000000002` | `Kisan@2026` |

The backend runs on Render's free plan, which sleeps when nobody is using it, so the first screen can take up to a minute to load.

## What it does

**For farmers**
- List a crop with photo, quantity (in mond) and price per mond
- See offers from buyers and accept or reject them
- Update orders as dispatched or completed

**For buyers**
- Browse crops by category, search, and open the details
- Make an offer, or buy at the listed price
- Rate the farmer after the deal

**For everyone**
- Daily mandi rates with rising and falling trends, scraped from amis.pk
- A weather card with simple farming advice for your city
- English and Urdu labels throughout

## How it's built

```
Android app (Java)  →  REST API (Node.js, Express)  →  PostgreSQL (Neon)
  Retrofit, Glide        JWT auth, Cloudinary images      mandi rates scraper
```

- **App:** Java, Material 3, Retrofit + OkHttp, Glide, RecyclerView
- **Backend:** [farmers-marketplace-backend](https://github.com/Yaqoob-Samoon/farmers-marketplace-backend), live at `farmers-marketplace-api.onrender.com`
- **Database:** PostgreSQL on Neon
- **Images:** Cloudinary

## Run it yourself

1. Open the project in Android Studio
2. Let Gradle sync, then press Run

The API address is in `app/src/main/java/.../network/ApiClient.java`. To use your own backend, change `BASE_URL` there.

## Background

I built this for my Mobile App Development course at SMIU, Karachi. I later moved the backend from a temporary Codespace to Render so the app works on any phone, and redesigned the interface with a single green theme.

Made by [Yaqoob Samoon](https://github.com/Yaqoob-Samoon).
