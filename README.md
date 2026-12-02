# RoadSync

An Android fleet/trip tracking app: drivers run trips, the app records the
route, and an admin side watches trips and users in near real time.

> **Status:** personal project, not maintained. Published for the code, not as
> a product.

## Features

- Email auth — register, log in, forgot/reset password
- Trip lifecycle — start a trip, track it live, review it after
- Live route tracking on Google Maps with the trip's path drawn as it happens
- Trip history and per-trip detail
- User management — invite users, list them, view a user's trips
- Push notifications via Firebase Cloud Messaging
- Settings and profile

## Built with

Kotlin · MVVM · ViewBinding · Navigation Component with fragments ·
Google Maps SDK and Location Services · Firebase (Auth, FCM) · Retrofit

## Running it

This repo carries no keys. To build it you need your own:

1. Create a Firebase project, add an Android app with the package
   `com.roadsync`, and download `google-services.json` into `app/`.
   `app/google-services.json.example` shows the shape.
2. Enable the **Maps SDK for Android** in Google Cloud and create an API key.
   Restrict it to the package name plus your signing certificate's SHA-1.
3. Put the key in `local.properties` (gitignored):

   ```properties
   MAPS_API_KEY=your_key_here
   ```

Then build as usual. The key reaches the manifest and `BuildConfig` through
Gradle, so it never enters version control.

## Note on history

An earlier revision of this repo had a Maps API key hardcoded in the source.
It has been removed from the working tree and that key has been revoked — but
it is still reachable in the git history, as anything committed always is.
The current key is supplied through `local.properties` and is not in this
repository.

## Licence

MIT — see [LICENSE](LICENSE).
