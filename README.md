# Mind Match – Android Application

**An Android application for exploring human visual preferences through interactive image selection.**

## Project Overview

Mind Match is an AI-driven image preference application designed to explore how people make subjective visual choices.

The application presents users with pairs of images and allows them to select the image they prefer. These selections are communicated to a FastAPI backend, where user preferences are recorded and analyzed.

The Android frontend provides the interactive experience, while the backend handles image-pair delivery, preference logging, and result generation.

## Key Features

- **Interactive Image Selection:** Users choose their preferred image from a pair of displayed images.
- **Backend Integration:** Communicates with a FastAPI backend to retrieve image pairs and submit user selections.
- **Session Management:** Generates a unique session ID for each game session.
- **Multiple Image Upload:** Allows users to select and upload multiple images.
- **Result Visualization:** Displays the agreement between the user's choices and the model's predictions.
- **Preference Distribution:** Retrieves and displays a preference distribution plot from the backend.
- **Loading Animations:** Uses Lottie animations and image placeholders to improve the user experience.

## Application Workflow

1. The application launches through a splash screen.
2. The welcome screen provides options to start the game or upload images.
3. When the game starts, the application requests an image pair from the backend.
4. The user selects one of the two images.
5. The selected preference is submitted to the backend along with session information.
6. The process continues for up to 10 image pairs.
7. At the end of the session, the application retrieves the final result and preference distribution.
8. The result screen displays the agreement score and visualization.

## Application Architecture

The application consists of two major components:

### Android Frontend

Developed using Kotlin and Android Studio.

Main activities:

| Activity | Responsibility |
|---|---|
| SplashActivity | Displays the initial splash screen |
| WelcomeActivity | Provides game and image-upload options |
| MainActivity | Handles image-pair presentation and user selections |
| UploadImagesActivity | Handles multiple image selection and uploading |
| ResultActivity | Displays final scores and preference distribution |

### FastAPI Backend

The Android application communicates with a separately maintained FastAPI backend.

**Backend Repository:**  
https://github.com/Ruthvik-Korukonda/image-preference-backend

The frontend communicates with the following API routes:

| Endpoint | Purpose |
|---|---|
| `GET /get-image-pair/{sessionId}` | Retrieves the next pair of images |
| `POST /log-choice` | Submits the user's image preference |
| `POST /upload-images` | Uploads multiple images |
| `GET /get-result/{sessionId}` | Retrieves the final agreement score |
| `GET /preference-distribution/{sessionId}` | Retrieves the preference distribution plot |

## Technologies Used

**Programming Language**
- Kotlin

**Android Development**
- Android Studio
- Android SDK
- AndroidX
- View Binding
- Material Components
- ConstraintLayout

**Networking and API Integration**
- OkHttp
- REST API communication
- JSON processing
- Multipart image uploads

**Image and Animation Libraries**
- Glide
- Lottie

**Build System**
- Gradle
- Kotlin DSL

## Project Structure

```text
mind-match-android/
│
├── app/
│   ├── src/
│   │   ├── androidTest/
│   │   ├── main/
│   │   │   ├── java/com/example/mindmatch/
│   │   │   │   ├── MainActivity.kt
│   │   │   │   ├── SplashActivity.kt
│   │   │   │   ├── WelcomeActivity.kt
│   │   │   │   ├── UploadImagesActivity.kt
│   │   │   │   ├── ResultActivity.kt
│   │   │   │   └── LottieDrawable.kt
│   │   │   │
│   │   │   ├── res/
│   │   │   └── AndroidManifest.xml
│   │   │
│   │   └── test/
│   │
│   ├── build.gradle.kts
│   └── proguard-rules.pro
│
├── gradle/
├── build.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
└── settings.gradle.kts
```

## Running the Application

### Prerequisites

- Android Studio
- Android SDK
- JDK compatible with the project's Gradle configuration
- Internet connection
- Access to the Mind Match FastAPI backend

### Setup Instructions

1. Clone the repository:

```bash
git clone https://github.com/Ruthvik-Korukonda/mind-match-android.git
```

2. Open the project in Android Studio.

3. Allow Gradle to synchronize and download the required dependencies.

4. Ensure the FastAPI backend is available.

5. Run the application on an Android emulator or compatible physical device.

## Related Repository

**Mind Match – FastAPI Backend**

https://github.com/Ruthvik-Korukonda/image-preference-backend

## Contributors

This project was developed collaboratively by:

- Ruthvik Korukonda
- Sai Ram Boddu
- Bheemavarapu Bhavya
- Hemanth Yedla
- Charan

## Future Improvements

- Improve the user interface and interaction experience.
- Enhance network error handling and retry mechanisms.
- Expand session-based preference analysis.
- Improve integration with the backend machine learning pipeline.
- Add additional visualizations and personalized preference insights.

## Project Context

Mind Match explores the application of Artificial Intelligence and Machine Learning to human behavioral modeling through sequential image selection.

The complete system combines Android application development, backend API integration, computer vision, and preference prediction.

