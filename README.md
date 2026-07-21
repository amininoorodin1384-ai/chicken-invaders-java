# Chicken Invaders - Java Swing Project

## Student Name
Full Name: `Noorodin Amini`

## Run Guide
This project is implemented in Java using the Swing library. To run it, Java 11 or a newer version is required. It is recommended to open the project in IntelliJ IDEA or another suitable Java IDE. The project depends on two external libraries: `sqlite-jdbc-3.46.1.3.jar` for connecting to the SQLite database and `jlayer-1.0.1.jar` for MP3 audio playback. These files must be added to the project dependencies before execution. After opening the project and making sure the required libraries and asset files are correctly included, the program can be started by running the main class `com.chickeninvaders.GameMain`. If the project is compiled and executed from the terminal, the classpath must include the required `.jar` files.

## Game Controls
During the game, the player can move left by pressing `A` or the `Left Arrow`, move right by pressing `D` or the `Right Arrow`, move up by pressing `W` or the `Up Arrow`, and move down by pressing `S` or the `Down Arrow`. The `Space` key is used for shooting, the `P` key pauses or resumes the game, the `Esc` key returns to the main menu, and the `M` key opens the settings menu during gameplay.

## Database Description
The project uses SQLite as its database system, and the database file is stored at `data/game.db`. The database contains two main tables. The `users` table stores user-related information such as username, password, highest score, last reached level, saved sound settings, and selected plane. The `game_sessions` table stores information about each completed game session, including the username, final score, last reached level, date and time of the game, and the sound settings that were active during that session.