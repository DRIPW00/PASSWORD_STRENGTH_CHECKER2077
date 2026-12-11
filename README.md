# Password Strength Checker

A Java Swing app that rates a password as you type, based on length, numbers, special characters and uppercase letters.

## Run

    javac -d bin src/*.java
    java -cp bin PasswordCheckerApp

## Test

    javac -d bin src/*.java test/*.java
    java -cp bin PasswordEvaluatorTest

## Scoring

One point each for 8+ characters, an uppercase letter, a number and a special character, plus one for 12+ characters.
Weak: 2 or less, or shorter than 8. Medium: 3. Strong: 4. Very Strong: 5.
