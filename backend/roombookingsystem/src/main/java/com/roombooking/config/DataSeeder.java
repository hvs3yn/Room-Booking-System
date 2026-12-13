package com.roombooking.config;

import static java.util.Map.entry;

import com.roombooking.model.Room;
import com.roombooking.repository.RoomRepository;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Adds 100 demo rooms when the application starts, so the app is not empty during the demo.
 * Runs only when {@code app.seed.enabled=true}; rooms that already exist are skipped.
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DataSeeder implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DataSeeder.class);

    /** 100 demo rooms: room name to capacity. */
    private static final Map<String, Integer> DEMO_ROOMS = Map.ofEntries(
            // Named demo rooms used in docs/DEMO.md (Lab 2 is left out: the demo adds it live)
            entry("A-101", 30), entry("A-102", 20), entry("B-201", 60),
            entry("Lab 1", 25), entry("Conference Hall", 150),
            // Classrooms: <building>-<floor><number>
            entry("A-103", 30), entry("A-104", 40), entry("A-105", 60),
            entry("A-201", 20), entry("A-202", 25), entry("A-203", 30), entry("A-204", 40), entry("A-205", 60),
            entry("A-301", 20), entry("A-302", 25), entry("A-303", 30), entry("A-304", 40), entry("A-305", 60),
            entry("A-401", 20), entry("A-402", 25), entry("A-403", 30), entry("A-404", 40), entry("A-405", 60),
            entry("A-501", 20), entry("A-502", 25), entry("A-503", 30), entry("A-504", 40), entry("A-505", 60),
            entry("B-101", 20), entry("B-102", 25), entry("B-103", 30), entry("B-104", 40), entry("B-105", 60),
            entry("B-202", 25), entry("B-203", 30), entry("B-204", 40), entry("B-205", 60),
            entry("B-301", 20), entry("B-302", 25), entry("B-303", 30), entry("B-304", 40), entry("B-305", 60),
            entry("B-401", 20), entry("B-402", 25), entry("B-403", 30), entry("B-404", 40), entry("B-405", 60),
            entry("B-501", 20), entry("B-502", 25), entry("B-503", 30), entry("B-504", 40), entry("B-505", 60),
            entry("C-101", 20), entry("C-102", 25), entry("C-103", 30), entry("C-104", 40), entry("C-105", 60),
            entry("C-201", 20), entry("C-202", 25), entry("C-203", 30), entry("C-204", 40), entry("C-205", 60),
            entry("C-301", 20), entry("C-302", 25), entry("C-303", 30), entry("C-304", 40), entry("C-305", 60),
            entry("C-401", 20), entry("C-402", 25), entry("C-403", 30), entry("C-404", 40), entry("C-405", 60),
            entry("C-501", 20), entry("C-502", 25), entry("C-503", 30), entry("C-504", 40), entry("C-505", 60),
            entry("D-101", 20), entry("D-102", 25), entry("D-103", 30), entry("D-104", 40), entry("D-105", 60),
            entry("D-201", 20), entry("D-202", 25), entry("D-203", 30), entry("D-204", 40), entry("D-205", 60),
            entry("D-301", 20), entry("D-302", 25), entry("D-303", 30), entry("D-304", 40), entry("D-305", 60),
            entry("D-401", 20), entry("D-402", 25), entry("D-403", 30), entry("D-404", 40), entry("D-405", 60),
            entry("D-501", 20), entry("D-502", 25), entry("D-503", 30));

    private final RoomRepository roomRepository;

    /** Creates the seeder with the room repository. */
    public DataSeeder(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    /** Saves every demo room whose name is not in the database yet. */
    @Override
    public void run(String... args) {
        int added = 0;
        for (Map.Entry<String, Integer> room : DEMO_ROOMS.entrySet()) {
            if (!roomRepository.existsByNameIgnoreCase(room.getKey())) {
                roomRepository.save(new Room(room.getKey(), room.getValue()));
                added++;
            }
        }
        LOG.info("Seeded {} demo rooms.", added);
    }
}
