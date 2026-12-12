# Room Booking System demo

## Before the presentation

- Use Java 27 and a separate Neon demo database or branch. Start Spring Boot from `backend/roombookingsystem` with `DB_URL`, `DB_USERNAME` and `DB_PASSWORD` set in the current session.
- Run `.\mvnw.cmd spring-boot:run` on Windows or `bash ./mvnw spring-boot:run` on macOS/Linux. Open [the room booking page](http://localhost:8080/) and [Swagger UI](http://localhost:8080/swagger-ui.html).
- Open Neon Tables and select the demo branch. Keep credentials off the shared screen.
- Check that the seed rooms appear, `Lab 2` is available to add, and the chosen date is still in the future. Clear any previous demo bookings and room through the UI if needed.
- Have a terminal ready at the Maven module root and open the [GitHub pull requests](https://github.com/hvs3yn/Room-Booking-System/pulls) and [branches](https://github.com/hvs3yn/Room-Booking-System/branches). Run the tests once beforehand so dependencies are ready.

## Five-minute run

| Time | Speaker | Show and say |
| --- | --- | --- |
| 0:00–0:30 | Mehdi | Open **Rooms** and show the seed rooms. Add **Lab 2** with capacity **25**. Point out where the new room appears. Introduce the four sections. |
| 0:30–1:05 | Mehdi | Open **Book a Room**. Select **Lab 2**, enter **Mehdi** as the name, **Study group** as the purpose, and submit **2030-12-01**, **10:00–11:30**. Show the success message and the record in **Bookings**. |
| 1:05–2:00 | Huseyn | Try booking **Lab 2** on the same date from **11:00–12:00**. Read the conflict message and explain how the service checks for overlap. Book **11:30–12:30** on the same date and explain why a shared boundary is allowed. |
| 2:00–2:55 | Mehdi | Search **Free Rooms** on **2030-12-01** for **10:30–11:00** with minimum capacity blank. All other seeded rooms should appear. In **Bookings**, cancel the **10:00–11:30** reservation and confirm. Return to **Free Rooms** and verify **Lab 2** appears for that same slot. |
| 2:55–3:30 | Aydan | Open Swagger UI and run `GET /api/rooms`. Show the JSON response and explain how the controller maps service errors to HTTP statuses. |
| 3:30–4:05 | Onur | Open the Neon `rooms` and `bookings` tables. Show **Lab 2** and its remaining **11:30–12:30** reservation. Explain how `room_id` links the records. |
| 4:05–4:35 | Huseyn | Run `.\mvnw.cmd test` or `bash ./mvnw test`. Show the result when it finishes and point out the overlap and back-to-back test cases. |
| 4:35–5:00 | Onur | Open the GitHub branch and PR views. Each speaker names their own contribution. |

If the test run takes longer, show the result from the rehearsal while the current run continues. After the presentation, cancel the remaining demo booking and delete **Lab 2** if the demo database should be reset.

## Rehearsal evidence

- UI: [Rooms](screenshots/rooms.png), [Book a Room](screenshots/book.png), [Free Rooms](screenshots/free-rooms.png) and [Bookings](screenshots/bookings.png).
- API: [Overlap rejection in the frontend](screenshots/conflict-error.png) and [Swagger UI](screenshots/swagger.png).
- [Requirements PDF](REQUIREMENTS.pdf) for the presentation handout.

The screenshots use demo data from the integrated Spring Boot app backed by a local PostgreSQL database. For the presentation, run the same sequence against the team's isolated Neon demo branch.
