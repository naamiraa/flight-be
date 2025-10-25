package apap.ti._5.flight_2306165931_be;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.boot.CommandLineRunner;

import com.github.javafaker.Faker;
import java.util.Locale;

import apap.ti._5.flight_2306165931_be.model.Airline;
import apap.ti._5.flight_2306165931_be.repository.AirlineRepository;

@SpringBootApplication
@EnableJpaAuditing
public class Flight2306165931BeApplication {

    public static void main(String[] args) {
        SpringApplication.run(Flight2306165931BeApplication.class, args);
    }

    @Bean
    public CommandLineRunner createDummyData(AirlineRepository airlineRepository) {
        return args -> {
            System.out.println("✈ Generating dummy airlines...");
            Faker faker = new Faker(Locale.ENGLISH);

            // seed 10 airlines dummy
            for (int i = 0; i < 10; i++) {
                String code = faker.aviation().airport() 
                        .replaceAll("[^A-Z]", "")
                        .substring(0, 2)
                        .toUpperCase();

                Airline airline = Airline.builder()
                        .id(code + i) // biar unik
                        .name(faker.company().name() + " Airlines")
                        .country(faker.country().name())
                        .build();

                airlineRepository.save(airline);
            }

            System.out.println("✅ Dummy airline generation complete.");
        };
    }
}