# Kumbara-Kala

Android App Development using GenAI - **Kumbara-Kala (State Pride)**.

Kumbara-Kala is a Kotlin Android Studio project for potters who want to turn traditional clay products into shareable digital branding cards. The app lets an artisan select a product, generate a health/eco story card with their name and phone number, and share the image through WhatsApp or any installed share app.

## Features

- Gallery-style clay product catalog.
- Immersive textured gallery home with product detail studios.
- Local GenAI-style story generator for health, eco, heritage, premium, festival, museum, and minimal benefit copy.
- Sales-language options for English, Hindi, Kannada, Telugu, Tamil, Malayalam, Bengali, Punjabi, and Marathi.
- Artisan profile inputs for name, village, and phone number.
- Android Canvas card generation with multiple visual templates, textured backgrounds, highlighted benefits, and readable overlay text.
- WhatsApp Status-oriented sharing using Android share intents and FileProvider.
- Offline demo-friendly implementation with no API key required.

## How To Run

1. Open this folder in Android Studio.
2. Let Gradle sync.
3. Run the `app` configuration on an emulator or Android phone.

## Project Structure

- `app/src/main/java/com/mindmatrix/kumbarakala/MainActivity.kt` - textured gallery UI, product detail pages, language choices, card filters, animations, and Canvas card generator.
- `app/src/main/res/drawable/` - traditional clay product vector artwork.
- `app/src/main/res/xml/file_paths.xml` - secure image sharing path.

## Submission Notes

This project demonstrates the requested technical points: bitmap generation, Canvas text overlay, product catalog, product detail pages, artisan bio, multilingual sales copy, multiple card styles, highlighted benefits, and WhatsApp Status sharing. The local story generator is intentionally offline so the project can be presented reliably without network/API setup.
