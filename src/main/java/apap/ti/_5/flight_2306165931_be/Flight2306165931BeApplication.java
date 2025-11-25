// package apap.ti._5.flight_2306165931_be;

// import org.springframework.boot.SpringApplication;
// import org.springframework.boot.autoconfigure.SpringBootApplication;
// import org.springframework.context.annotation.Bean;
// import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
// import org.springframework.boot.CommandLineRunner;

// import com.github.javafaker.Faker;
// import java.util.Locale;

// import apap.ti._5.flight_2306165931_be.model.Airline;
// import apap.ti._5.flight_2306165931_be.repository.AirlineRepository;

// @SpringBootApplication
// @EnableJpaAuditing
// public class Flight2306165931BeApplication {

//     public static void main(String[] args) {
//         SpringApplication.run(Flight2306165931BeApplication.class, args);
//     }

//     @Bean
//     public CommandLineRunner createDummyData(AirlineRepository airlineRepository) {
//         return args -> {
//             System.out.println("Generating dummy airlines...");
//             Faker faker = new Faker(Locale.ENGLISH);

//             // seed 10 airlines dummy
//             for (int i = 0; i < 2; i++) {
//                 String code = faker.aviation().airport() 
//                         .replaceAll("[^A-Z]", "")
//                         .substring(0, 2)
//                         .toUpperCase();

//                 Airline airline = Airline.builder()
//                         .id(code + i) 
//                         .name(faker.company().name() + " Airlines")
//                         .country(faker.country().name())
//                         .build();

//                 airlineRepository.save(airline);
//             }

//             System.out.println("Dummy airline generation complete.");
//         };
//     }
// }


package apap.ti._5.flight_2306165931_be;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.boot.CommandLineRunner;

import com.github.javafaker.Faker;

import java.time.ZoneId;
import java.util.Locale;

import apap.ti._5.flight_2306165931_be.model.Airline;
import apap.ti._5.flight_2306165931_be.model.Passenger;
import apap.ti._5.flight_2306165931_be.repository.AirlineRepository;
import apap.ti._5.flight_2306165931_be.repository.PassengerRepository;

@SpringBootApplication
@EnableJpaAuditing
public class Flight2306165931BeApplication {

    public static void main(String[] args) {
        SpringApplication.run(Flight2306165931BeApplication.class, args);
    }

    @Bean
    public CommandLineRunner createDummyData(AirlineRepository airlineRepository, PassengerRepository passengerRepository) {
        return args -> {
            System.out.println("Generating dummy airlines...");
            Faker faker = new Faker(Locale.ENGLISH);

            for (int i = 0; i < 2; i++) {
                String code = faker.aviation().airport()
                        .replaceAll("[^A-Z]", "")
                        .substring(0, 2)
                        .toUpperCase();

                // Pastikan ID unik
                String airlineId = (code + i).length() > 3 ? (code + i).substring(0, 3) : (code + i);
                if (airlineRepository.existsById(airlineId)) {
                    airlineId = faker.letterify("??").toUpperCase() + i;
                }

                Airline airline = Airline.builder()
                        .id(airlineId)
                        .name(faker.company().name() + " Airlines")
                        .country(faker.country().name())
                        .isDeleted(false)
                        .build();

                airlineRepository.save(airline);
            }

            System.out.println("Dummy airline generation complete.");

            // -------------------------------------------------
            // Generate dummy passengers
            // -------------------------------------------------
            System.out.println("Generating dummy passengers...");

            for (int i = 0; i < 2; i++) {
                // Konversi java.util.Date (dari Faker) ke java.time.LocalDate
                java.util.Date bdayUtil = faker.date().birthday(18, 65);
                java.time.LocalDate bdayLocalDate = bdayUtil.toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate();

                Passenger passenger = Passenger.builder()
                        .fullName(faker.name().fullName())
                        .birthDate(bdayLocalDate)
                        .gender(faker.number().numberBetween(1, 4)) // 1–3
                        .idPassport(faker.idNumber().valid().replaceAll("-", ""))
                        .build();

                // ID, createdAt, updatedAt otomatis dihandle JPA
                passengerRepository.save(passenger);
            }

            System.out.println("Dummy passenger generation complete.");
        };
    }
}
