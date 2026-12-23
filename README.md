# Java Low-Level Design

Low-level design (LLD) interview problems in Java, with one-page interactive walkthroughs.

**Browse all walkthroughs:** https://harikrishna8121999.github.io/java-low-level-design/

Each walkthrough has requirements, core entities, class and flow diagrams, working code, a code explorer with a recorded run, design patterns, similar problems and a revision cheat sheet.

## Problems

| # | Problem | Difficulty | Code | Walkthrough | Video |
|---|---------|------------|------|-------|-------|
| 1 | Snakes and Ladders | Easy | [code](src/main/java/org/nailyourinterview/lld/snakes_and_ladder) | [walkthrough](https://harikrishna8121999.github.io/java-low-level-design/walkthroughs/snake-and-ladder.html) | [watch](https://youtu.be/L7hvkK188Ek) |
| 2 | Parking Lot | Medium | [code](src/main/java/org/nailyourinterview/lld/parking_lot) | [walkthrough](https://harikrishna8121999.github.io/java-low-level-design/walkthroughs/parking-lot.html) | [watch](https://youtu.be/kzfrbkDcYjA) |
| 3 | Logger | Medium | [code](src/main/java/org/nailyourinterview/lld/logger) | [walkthrough](https://harikrishna8121999.github.io/java-low-level-design/walkthroughs/logging-system.html) | [watch](https://youtu.be/hOzH7ecc8vg) |
| 4 | Car Rental System | Medium | [code](src/main/java/org/nailyourinterview/lld/car_rental) | [walkthrough](https://harikrishna8121999.github.io/java-low-level-design/walkthroughs/car-rental.html) | [watch](https://youtu.be/H68JE5U7Qvw) |
| 5 | ATM | Medium | [code](src/main/java/org/nailyourinterview/lld/atm) | [walkthrough](https://harikrishna8121999.github.io/java-low-level-design/walkthroughs/atm.html) | [watch](https://youtu.be/GSuaqBR0Wpc) |
| 6 | Vending Machine | Medium | [code](src/main/java/org/nailyourinterview/lld/vending_machine) | [walkthrough](https://harikrishna8121999.github.io/java-low-level-design/walkthroughs/vending-machine.html) | |
| 7 | Elevator System | Medium | [code](src/main/java/org/nailyourinterview/lld/elevator) | [walkthrough](https://harikrishna8121999.github.io/java-low-level-design/walkthroughs/elevator-system.html) | |
| 8 | Inventory Management System | Medium | [code](src/main/java/org/nailyourinterview/lld/inventory_management) | [walkthrough](https://harikrishna8121999.github.io/java-low-level-design/walkthroughs/inventory-management.html) | |
| 9 | File System | Medium | [code](src/main/java/org/nailyourinterview/lld/file_system) | [walkthrough](https://harikrishna8121999.github.io/java-low-level-design/walkthroughs/file-system.html) | |
| 10 | Cache (LRU / LFU) | Medium | [code](src/main/java/org/nailyourinterview/lld/cache) | [walkthrough](https://harikrishna8121999.github.io/java-low-level-design/walkthroughs/cache.html) | |
| 11 | Rate Limiter | Medium | [code](src/main/java/org/nailyourinterview/lld/rate_limiter) | [walkthrough](https://harikrishna8121999.github.io/java-low-level-design/walkthroughs/rate-limiter.html) | [watch](https://youtu.be/7y0KWxaUn-E) |
| 12 | Pub-Sub (Message Queue) | Medium–Hard | [code](src/main/java/org/nailyourinterview/lld/pub_sub) | [walkthrough](https://harikrishna8121999.github.io/java-low-level-design/walkthroughs/pub-sub.html) | [watch](https://youtu.be/4BEzgPlLKTo) |
| 13 | Chess | Medium–Hard | [code](src/main/java/org/nailyourinterview/lld/chess) | [walkthrough](https://harikrishna8121999.github.io/java-low-level-design/walkthroughs/chess.html) | |
| 14 | Splitwise | Hard | [code](src/main/java/org/nailyourinterview/lld/splitwise) | [walkthrough](https://harikrishna8121999.github.io/java-low-level-design/walkthroughs/splitwise.html) | [watch](https://youtu.be/2QvlBrhLLHc) |
| 15 | Doctor's Appointment | Medium | [code](src/main/java/org/nailyourinterview/lld/doctors_appointment) | | [watch](https://youtu.be/eh4e1VJ05Gc) |
| 16 | Customer Issue Resolution | Medium | [code](src/main/java/org/nailyourinterview/lld/customer_support) | | [watch](https://youtu.be/vHwOyuaEtIk) |
| 17 | HashMap | Medium | [code](src/main/java/org/nailyourinterview/lld/hashmap) | | |

To read a walkthrough offline, open the file in `walkthroughs/` in a browser.

## Run

Java 19+ and Maven. Each problem has its own `Main` class. Run it from your IDE, or:

```
mvn compile exec:java -Dexec.mainClass=org.nailyourinterview.lld.inventory_management.Main
```

## Credits

The first set of problems and the videos come from [shubhkpatel/Low-Level-Design](https://github.com/shubhkpatel/Low-Level-Design).

Pub-Sub starts from the solutions of [anomaly2104](https://github.com/anomaly2104/low-level-design-messaging-queue-pub-sub) (and their [video](https://youtu.be/4BEzgPlLKTo)) and [aryan-0077](https://github.com/aryan-0077/CWA-LowLevelDesignCode).
