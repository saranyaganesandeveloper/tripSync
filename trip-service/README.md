# TripSync · Day 1

Build a draft itinerary and check its dates, budget and passengers. Previewing saves nothing. Use fictional traveler data.

## 1. Run the checks

Open Terminal in this folder. On the original Mac, ./day1 selects the workspace JDK and Gradle cache. Elsewhere, install Java 21 and use ./gradlew in place of ./day1.

    ./day1 --version
    ./day1 test

The wrapper downloads Gradle on its first run. Look for BUILD SUCCESSFUL. The HTML report is in build/reports/tests/test/index.html.

## 2. Start the API

    ./day1 bootRun

Leave this terminal open. In a second terminal in the same folder, try

    curl http://127.0.0.1:8080/actuator/health
    curl -i -H 'Content-Type: application/json' --data @src/test/resources/trip.json http://127.0.0.1:8080/api/trips/preview

Expect UP, then a DRAFT with 5 nights and 3 travelers. Press Control-C in the server terminal to stop it.

## 3. Trace one request

Open src/main/java/com/tripsync. Start with TripServiceApplication.java, which starts Spring and scans its package for components. Follow the POST route in TripController.java. Spring maps the JSON to Request and validates each nested Traveler. Trip.java enforces rules that must hold for every draft. TripStatus.java defines the allowed status names. The controller chooses DRAFT and returns a summary without birth dates.

## 4. Experiment

Predict the result before changing the end date. This command leaves the test fixture untouched.

    sed 's/2027-05-15/2027-05-10/' src/test/resources/trip.json | curl -i -H 'Content-Type: application/json' --data-binary @- http://127.0.0.1:8080/api/trips/preview

Expect HTTP 400. Find the condition responsible in Trip.java. Then open src/test/java/com/tripsync/TripTests.java and add a case for an end date before departure. Run ./day1 test again.
