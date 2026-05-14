# Kingdom Pinball: Lesotho Legends

## Project Report

## Abstract
This report presents the design and implementation of **Kingdom Pinball: Lesotho Legends**, a JavaFX-based desktop game developed in Java 17 and built with Maven. The system combines arcade pinball mechanics with a Lesotho-inspired campaign structure, where players progress through ten district-themed levels. The application includes scene-based navigation, a physics-driven gameplay engine, score and achievement tracking, persistent player progress, audio feedback, animated effects, and a map-based user interface. This report explains the architecture, data model, user interface design, persistence strategy, error handling approach, and areas for future improvement.

## Introduction
The purpose of this project is to create an interactive desktop pinball game that is visually distinct, culturally themed, and technically structured using modern JavaFX application patterns. Rather than delivering a single static table, the system introduces a progression model in which each district of Lesotho acts as a unique level with different score thresholds, color palettes, speed multipliers, and gameplay characteristics.

The application is launched from `MainApp`, which initializes an `AppContext` and loads the opening scene. From there, the player can move through a loading screen, menu, world map, settings page, and live gameplay scenes. The overall design focuses on playability, visual identity, and maintainable separation of concerns across the application.

## Body

### 1. System Overview
The project is a **desktop game application** rather than a web or database-heavy business system. Its major functional areas are:

- application startup and scene management
- level and campaign progression
- gameplay physics and collision handling
- score, stars, multiball, and achievement logic
- save/load persistence for player progress
- audio playback and feedback
- visual rendering and user interface overlays

The system is organized into packages such as:

- `app` for shared context and transitions
- `scene` for screen-level user interfaces
- `engine` for real-time gameplay control
- `physics` for table layout and collision processing
- `entity` for gameplay objects such as balls, bumpers, flippers, and targets
- `level` for campaign configuration
- `save` for persistence and settings
- `audio`, `fx`, `ui`, and `util` for supporting features

### 2. Core Architecture
The architecture follows a modular object-oriented design.

`MainApp` starts the JavaFX application and creates the shared `AppContext`. `AppContext` centralizes access to the `Stage`, `SaveSystem`, `LevelManager`, and `AudioManager`, which avoids repeated initialization and keeps scene transitions consistent.

`GameScene` is responsible for rendering a live level and forwarding player input to `GameEngine`. `GameEngine` acts as the central gameplay controller. It loads a level, builds the table through `TableFactory`, updates physics through `PhysicsEngine`, tracks score and state, and notifies the UI when the player wins or loses.

This separation improves maintainability because:

- rendering is mostly handled in the scene layer
- gameplay rules are handled in the engine layer
- persistence is isolated in the save layer
- level data is configured independently of the engine implementation

### 3. Gameplay Logic
The main gameplay loop is driven by `AnimationTimer` in `GameEngine`. On each frame:

- flippers, plunger, particles, and HUD visuals are updated
- ball physics and collisions are processed
- score events are converted into points and combo bonuses
- special conditions such as multiball and level completion are evaluated
- the game state snapshot is exposed to the renderer

The score system rewards successful bumper and target hits, while a combo multiplier encourages continuous active play. Star progression is based on level-specific thresholds:

- 1 star for meeting the minimum completion score
- 2 stars for stronger performance
- 3 stars for top-tier play

This creates replay value because players can return to completed districts and try to improve their rating or unlock additional achievements.

### 4. Layout of Report
This report is organized in a logical academic structure:

- abstract
- introduction
- body
- conclusion
- design and implementation analysis sections

Within the body, the discussion moves from broad system architecture to specific technical details such as data structure, persistence, interface quality, visualization, and fault tolerance. This layout supports both technical readers and assessors who need clear traceability from project goals to implementation decisions.

### 5. Schema Design
Although this project does not use a relational database, it still has a clear **data schema** through Java records, domain classes, and serialized JSON persistence.

The most important persistent structure is `PlayerProgress`, which stores:

- `unlockedLevelIndex`
- `highScores`
- `starRatings`
- `achievements`
- `settings`

`GameSettings` stores:

- `musicVolume`
- `sfxVolume`
- `fullscreen`

`Level` defines the configuration for each district, including:

- level identifier and display name
- order index
- background image path
- soundtrack key
- visual color palette
- speed multipliers
- one-star, two-star, and three-star score thresholds
- support flags such as multiball and secret zones
- themed feature tags

The save file is written to:

`%USERPROFILE%\.kingdom-pinball-lesotho-legends\progress.json`

Example logical save schema:

```json
{
  "unlockedLevelIndex": 4,
  "musicVolume": 0.65,
  "sfxVolume": 0.8,
  "fullscreen": false,
  "highScores": {
    "berea": 14500
  },
  "starRatings": {
    "berea": 2
  },
  "achievements": [
    "clear-berea",
    "secret-berea"
  ]
}
```

This schema is simple, readable, and appropriate for a single-user desktop game.

### 6. Data Security and Integrity
The project does not manage highly sensitive financial or personal data. However, it still demonstrates basic data integrity practices:

- save data is stored in a dedicated application folder under the user profile
- default progress is generated when the save file does not exist
- corrupted or unreadable save data falls back safely to default progress
- game settings and progress are grouped in a consistent serialized structure

From a security perspective, the application has a low attack surface because it is a local offline desktop game with no authentication, no remote API, and no network-based transactions.

Areas for improvement include:

- validating save file ranges more strictly
- using a proper JSON library instead of manual string parsing
- optionally adding checksum or signature verification to detect tampering
- logging save/load failures for troubleshooting

### 7. Risk Scoring and Fraud Detection Logic
This rubric item is more applicable to financial systems than to games. In this project, the closest equivalent is the **scoring, achievement, and fairness logic**.

The system includes:

- score calculation based on collision events
- combo multiplier control with time decay
- level completion only when score thresholds are met
- star assignment based on defined score bands
- achievement recording for hidden events and multiball milestones

Instead of fraud detection, the design emphasis is on gameplay integrity. The engine ensures that rewards are granted only when in-game events occur through the physics and collision pipeline. A stronger future implementation could separate raw gameplay telemetry from final score validation if competitive leaderboards were introduced.

### 8. Report Generation and Retrieval
The application itself does not generate business reports in PDF or printed form. Instead, it provides player-facing retrieval of progress information through:

- saved high scores
- star ratings per level
- unlocked districts on the map
- achievement tracking
- settings persistence between sessions

In practical terms, the save system acts as the retrieval mechanism for historical performance. When the game restarts, the player's prior progress is loaded and reflected in the interface. If formal report generation were required in the future, the existing `PlayerProgress` structure could be extended to export summary files such as JSON, CSV, or PDF.

### 9. Responsive and Intuitive UI Functionality
The user interface is one of the strongest parts of the project. The game uses scene-based interaction with a clear player journey:

- loading scene
- main menu
- map scene
- settings scene
- gameplay scene

Usability strengths include:

- keyboard controls that match common arcade expectations
- clear map navigation between districts
- visible score feedback through floating text and HUD updates
- replay, next-level, menu, and map options after each result
- audio and visual feedback for major events
- distinct level themes and color palettes

The `GameScene` also binds canvas size to the root container, which supports better resizing behavior. While the application is desktop-focused rather than fully responsive across device classes, it still demonstrates adaptive rendering within the windowed environment.

### 10. Data Visualization
The project uses real-time visual feedback instead of charts or dashboards. Its visualization strategy includes:

- animated playfield rendering
- district campaign map
- glowing bumpers and flashing targets
- particle bursts for impactful events
- charge meter for plunger strength
- star icons for progression display
- pause and result overlays for state communication

These visual elements help the player understand both immediate gameplay state and long-term campaign progress. In game design terms, this is an effective form of operational data visualization.

### 11. Error Handling
The project includes basic error handling, especially in persistence:

- missing save files are handled without crashing
- malformed save content triggers a safe default fallback
- file write failures are ignored to keep the game running

This prevents the application from failing during normal user use, but it also hides useful diagnostics. Current error handling is functional but minimal. The following improvements are recommended:

- replace silent catch blocks with logging
- report non-fatal save issues to a debug log
- validate parsed values before applying them
- add defensive handling for missing media assets

### 12. Project Documentation
The source code is reasonably organized and readable, which supports maintainability. The package structure communicates design intent clearly, and naming across classes such as `GameEngine`, `LevelManager`, `SaveSystem`, and `AudioManager` is straightforward.

To strengthen formal documentation further, the project would benefit from:

- a `README.md` with setup and run steps
- a control guide for players
- screenshots of major scenes
- a class diagram or package diagram
- known limitations and future enhancements

## Conclusion
**Kingdom Pinball: Lesotho Legends** is a well-structured JavaFX desktop game that combines real-time gameplay, scene-driven navigation, progression tracking, audio-visual feedback, and local persistence into a coherent application. Its design shows strong separation of concerns and a clear gameplay loop supported by a modular architecture.

Although some rubric categories such as fraud detection and enterprise report generation do not naturally belong to a pinball game, the project still maps well to broader software engineering criteria through its scoring logic, persistence model, and progress retrieval features. Overall, the system demonstrates creativity, functional completeness, and a solid technical foundation for future expansion.

## Recommendations
- add a `README.md` for installation, controls, and project overview
- replace manual JSON parsing with a library such as Jackson or Gson
- introduce structured logging for save/load and asset failures
- add unit tests for score thresholds, level progression, and save parsing
- consider exportable progress summaries if formal reporting is required
