# WorkManagerApp (MVI & Jetpack Compose)

A comprehensive Android application demonstrating various **Jetpack WorkManager** capabilities using the **MVI (Model-View-Intent)** architectural pattern and **Jetpack Compose**.

## 🚀 Features

This project showcases several WorkManager implementations:
- **One-Time Work**: Simple, immediate background tasks.
- **Periodic Work**: Tasks scheduled to run at regular intervals (min 15 mins).
- **Delayed Work**: Tasks with an initial execution delay.
- **Constrained Work**: Tasks that only run when specific conditions are met (e.g., Charging, Connected to Network).
- **Chained Work**: Sequential task execution (Work A -> then Work B).
- **Unique Work**: Ensuring only one instance of a specific task runs at a time.
- **Cancellation**: Ability to cancel all tasks associated with a specific tag.

## 🛠️ Architecture & Tech Stack

- **UI**: Jetpack Compose (Declarative UI)
- **Architecture**: MVI (Model-View-Intent)
- **ViewModel**: standard `AndroidViewModel` for logic and state management.
- **State Management**: `MutableStateFlow` and `collectAsState`.
- **Background Processing**: Jetpack WorkManager.
- **Language**: Kotlin.

## 📂 Project Structure

### 1. `mvi` Package
- **`WorkContract.kt`**: Defines the `WorkViewState` (Model) and `WorkIntent` (Intent).
- **`WorkViewModel.kt`**: Handles the business logic, interacts with `WorkManager`, and updates the UI state.

### 2. `workers` Package
- **`SimpleWorker.kt`**: A standard `Worker` implementation that performs a simulated 3-second task, logs input, and returns output data.

### 3. `ui`
- **`MainActivity.kt`**: The entry point, containing the Composable UI (`WorkManagerScreen`) that displays work statuses and provides control buttons.

## ⚙️ How it Works

1.  **Intent**: When a user clicks a button (e.g., "OneTime"), a `WorkIntent` is sent to the `ViewModel`.
2.  **Action**: The `ViewModel` handles the intent by building a `WorkRequest` and enqueuing it via `WorkManager`.
3.  **Observation**: The `ViewModel` observes the `WorkInfo` (filtered by tag) using `LiveData` (converted to `Flow`) and updates the `WorkViewState`.
4.  **State**: The UI observes the `ViewState` and automatically re-renders to show the current status (ENQUEUED, RUNNING, SUCCEEDED, etc.) and any output data.

## 📝 Setup

- **Minimum SDK**: 24
- **Compile SDK**: 35
- **Gradle**: 8.7.2+
- **Kotlin**: 2.0.21

## 📄 License
This project is for educational purposes demonstrating the integration of WorkManager with modern Android development practices.
