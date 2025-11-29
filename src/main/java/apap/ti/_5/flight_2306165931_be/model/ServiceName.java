package apap.ti._5.flight_2306165931_be.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public enum ServiceName {
    FLIGHT,
    ACCOMMODATION,
    INSURANCE,
    VEHICLE_RENTAL,
    TOURPACKAGE;


    @JsonCreator
    public static ServiceName fromString(String value) {
        if (value == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Service Name cannot be null"); 
        }
        

        for (ServiceName service : ServiceName.values()) {
            if (service.name().equalsIgnoreCase(value)) {
                return service;
            }
        }
        
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, 
            "Invalid Service Name: " + value + ". Must be one of: FLIGHT, ACCOMMODATION, etc.");
    }
    
    // Spring return Enum ke JSON, nilainya ttp UPPERCASE
    @JsonValue
    public String toValue() {
        return this.name();
    }
}