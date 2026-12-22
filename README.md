# Posts

Android app with a cached login, an offline-capable list of posts, and per-account favorites.

## Run

Open the folder in Android Studio, let Gradle sync, and run the `app` configuration
(min SDK 24). Use JDK 17 or 21 as the Gradle JDK.

- Build: `./gradlew assembleDebug`
- Unit tests: `./gradlew testDebugUnitTest`

## Stack

Kotlin, MVVM, Hilt, Retrofit with Gson, Room, coroutines/Flow, LiveData, View Binding, Material 3.

## Structure

```
data/           Post model and PostsRepository
  local/        Room database: posts and favorites tables
  remote/       Retrofit API
  session/      Cached login
di/             Hilt modules
ui/login/       Screen 1
ui/home/        Screen 2: Posts and Favorites tabs
```

## Design decisions

- **Room is the single source of truth.** The UI only observes the database, and the network
  only writes into it, so posts remain available offline after the first successful load.
- **Favorites have their own table**, so refreshing posts cannot overwrite them. They are keyed
  by email, so each account keeps its own list after logging out and back in.
- **Only the email is cached** for the login. The password is never stored.
- **Swiping between tabs is disabled** because it conflicts with swipe-to-delete.
- **Glide/Picasso is not included** because the posts API returns no images.
- **The comments endpoint is not used** because no functional requirement refers to it.
