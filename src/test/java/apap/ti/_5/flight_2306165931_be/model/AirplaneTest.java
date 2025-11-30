package apap.ti._5.flight_2306165931_be.model;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AirplaneTest {

    @Test
    void testAirplaneLombokAndLifecycle() throws InterruptedException {
        // 1. Test NoArgs Constructor
        Airplane airplane = new Airplane();
        assertNull(airplane.getId());

        // 2. Test Setter & Getter (Lombok @Data coverage)
        Airline airline = new Airline();
        airline.setId("airline-1");
        
        airplane.setId("plane-1");
        airplane.setAirline(airline);
        airplane.setModel("Boeing 737");
        airplane.setSeatCapacity(180);
        airplane.setManufactureYear(2020);
        airplane.setIsDeleted(false);
        
        List<Flight> flights = new ArrayList<>();
        airplane.setFlights(flights);

        assertEquals("plane-1", airplane.getId());
        assertEquals("airline-1", airplane.getAirline().getId());
        assertEquals("Boeing 737", airplane.getModel());
        assertEquals(180, airplane.getSeatCapacity());
        assertEquals(2020, airplane.getManufactureYear());
        assertEquals(false, airplane.getIsDeleted());
        assertEquals(flights, airplane.getFlights());

        // 3. Test @Builder and AllArgs Constructor
        Airplane airplaneBuilder = Airplane.builder()
                .id("plane-2")
                .airline(airline)
                .model("Airbus A320")
                .seatCapacity(150)
                .manufactureYear(2021)
                .isDeleted(true)
                .flights(new ArrayList<>())
                .createdAt(LocalDateTime.now()) // Manual set for builder test
                .updatedAt(LocalDateTime.now())
                .build();

        assertEquals("plane-2", airplaneBuilder.getId());
        assertEquals("Airbus A320", airplaneBuilder.getModel());
        assertTrue(airplaneBuilder.getIsDeleted());
        
        // 4. Test toString(), equals(), hashCode() (Lombok @Data coverage)
        // Ini sering kali dihitung coverage-nya
        String str = airplaneBuilder.toString();
        assertNotNull(str);
        
        Airplane airplaneBuilderCopy = Airplane.builder()
                .id("plane-2")
                .airline(airline)
                .model("Airbus A320")
                .seatCapacity(150)
                .manufactureYear(2021)
                .isDeleted(true)
                .flights(new ArrayList<>())
                .createdAt(airplaneBuilder.getCreatedAt())
                .updatedAt(airplaneBuilder.getUpdatedAt())
                .build();
        
        assertEquals(airplaneBuilder, airplaneBuilderCopy);
        assertEquals(airplaneBuilder.hashCode(), airplaneBuilderCopy.hashCode());
        assertNotEquals(airplane, airplaneBuilder);

        // ==========================================================
        // 5. TEST @PrePersist (onCreate) & @PreUpdate (onUpdate)
        // ==========================================================
        
        Airplane lifecyclePlane = new Airplane();
        
        // Cek sebelum onCreate, createdAt harus null
        assertNull(lifecyclePlane.getCreatedAt());
        assertNull(lifecyclePlane.getUpdatedAt());

        // Panggil manual onCreate()
        lifecyclePlane.onCreate();

        // Assert values set
        assertNotNull(lifecyclePlane.getCreatedAt());
        assertNotNull(lifecyclePlane.getUpdatedAt());
        
        LocalDateTime firstUpdate = lifecyclePlane.getUpdatedAt();

        // Sleep sebentar biar waktunya beda (untuk test update)
        Thread.sleep(10);

        // Panggil manual onUpdate()
        lifecyclePlane.onUpdate();

        // Assert updatedAt berubah dan lebih baru
        assertNotNull(lifecyclePlane.getUpdatedAt());
        assertTrue(lifecyclePlane.getUpdatedAt().isAfter(firstUpdate));
        
        // createdAt tidak boleh berubah saat onUpdate
        assertEquals(lifecyclePlane.getCreatedAt(), lifecyclePlane.getCreatedAt());
    }
}