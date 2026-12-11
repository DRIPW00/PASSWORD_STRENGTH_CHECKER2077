# Password Strength Checker

A Java Swing app that rates a password as you type, based on length, numbers, special characters and uppercase letters.

**Frontend:** Java Swing. **Backend:** Java. No external libraries.

| Gonk (common password) | Better | Generated, Preem |
|---|---|---|
| ![Common password caught](screenshots/6-risky.png) | ![Better password](screenshots/4-strong.png) | ![Generated password](screenshots/7-generated.png) |

## Submission contents

| Requirement | Where |
|---|---|
| Source code | [`src`](src), tests in [`test`](test) |
| Project documentation | [Project Report.docx](Project%20Report.docx) and this README |
| Application screenshots | [`screenshots`](screenshots) |
| Working demonstration | Follow **Run** below |

## Run

    javac -d bin src/*.java
    java -cp bin PasswordCheckerApp

## Test

    javac -d bin src/*.java test/*.java
    java -cp bin PasswordEvaluatorTest

## Scoring

One point for each of five checkboxes: 8+ characters, 12+ characters, an uppercase letter, a number and a special character.
Each point moves the rating up one step: 0-1 Gonk, 2 Avg, 3 Good, 4 Better, 5 Preem.

## Features

- **Generate Preem Password** creates a random 16-character password.
- **Time to crack** estimates how long guessing would take at 10 billion tries per second.

## Risky passwords

Common passwords (`Password123!`), repeated characters (`Aaaaaaaaaa1!`) and easy patterns (`Qwerty123!@#`) are rated Gonk. The app says why and advises changing them.

## Windows .exe

Build it with:

    javac -d bin src/*.java
    jar --create --file dist/input/app.jar --main-class PasswordCheckerApp -C bin .
    jpackage --type app-image --name PasswordStrengthChecker --input dist/input --main-jar app.jar --icon assets/icon.ico --dest dist

Then run `dist/PasswordStrengthChecker/PasswordStrengthChecker.exe`. Keep the whole folder together.
