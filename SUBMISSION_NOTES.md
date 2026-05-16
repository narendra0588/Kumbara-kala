# Kumbara-Kala Submission Notes

## Title

Android App Development using GenAI - Kumbara-Kala (State Pride)

## Problem Statement

Traditional potters are losing customers to plastic and steel products. Many buyers do not know the health, eco, and cultural value of clay products, and artisans often lack modern visual marketing tools.

## Proposed Solution

Kumbara-Kala is a legacy branding Android app that helps potters generate digital story cards for clay products. These cards explain benefits like natural cooling, plastic-free living, slow cooking, and handmade heritage. The artisan can add their name, village, and phone number, then share the generated card directly with customers.

## Main Modules

- **Gallery Catalog:** Clay products such as curd pot, diya, water matka, and cookware.
- **Product Detail Studio:** Each product opens into its own textured page with product information, buyer education points, card style selection, language selection, and sharing actions.
- **GenAI-Style Story Generator:** Generates benefit-focused marketing copy for selected products in museum, wellness, eco, heritage, premium, festival, and minimal styles.
- **Language Options:** Artisans can create sales copy in English, Hindi, Kannada, Telugu, Tamil, Malayalam, Bengali, Punjabi, and Marathi-style Romanized text for reliable demo rendering.
- **Artisan Bio:** Adds potter name, village heritage, and phone number.
- **Canvas Card Generator:** Uses Android `Canvas` and `Bitmap` to create readable image cards with textures, product art, highlighted benefits, and multiple professional templates.
- **WhatsApp Status Share:** Uses Android share intent and `FileProvider` to open WhatsApp with the generated card image.

## Technical Highlights

- Language: Kotlin
- IDE: Android Studio
- UI: Native Android views built programmatically with textured backgrounds and animated screen transitions
- Image Generation: Android `Bitmap` + `Canvas` with multiple premium templates
- Sharing: `Intent.ACTION_SEND` with WhatsApp Status-oriented sharing and fallback
- Storage: Temporary cache image shared securely through `FileProvider`

## Impact Goals

- Rebrands pottery for modern health-conscious buyers.
- Encourages eco-friendly alternatives to plastic.
- Helps rural artisans use digital visual marketing.
- Preserves handmade craft identity through story-based product branding.

## Demo Flow

1. Open the app.
2. Enter potter name, village, and phone number.
3. Select a clay product from the gallery to open its product page.
4. Choose a card look such as Museum, Wellness, Eco Impact, Heritage, Premium, Festival, or Minimal.
5. Choose a sales language.
6. Tap **Generate Fresh Card** to create a new non-repeating benefit card.
7. Tap **Share to WhatsApp Status** to share the generated image.
