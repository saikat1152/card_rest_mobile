# Bangla QR - Build Instructions

This project uses Maven profiles to dynamically name the output `.war` file depending on the target environment (development/test vs production/live).

## 1. Development Build (Default)
To build the application for development or testing, simply run:
```bash
mvn clean package
```
* **Output:** `target/banglaqr.test.war`
* **Profile Used:** `dev` (active by default)

## 2. Production Build
To build the application for production deployment, run:
```bash
mvn clean package -Pprod
```
* **Output:** `target/banglaqr.live.war`
* **Profile Used:** `prod`

## Skipping Tests
If you want to skip running unit tests during the build process, you can append the `-DskipTests` flag to either command. 
For example:
```bash
mvn clean package -Pprod -DskipTests
```
