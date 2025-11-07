package apap.ti._5.flight_2306165931_be.restcontroller; 

import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import apap.ti._5.flight_2306165931_be.restdto.request.Airplane.AirplaneCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.request.Airplane.AirplaneUpdateRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.AirplaneResponse;
import apap.ti._5.flight_2306165931_be.restdto.response.BaseResponseDTO;
import apap.ti._5.flight_2306165931_be.restservice.airplane.AirplaneRestService;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/airplanes")
@RequiredArgsConstructor
public class AirplaneController {
    
    private final AirplaneRestService airplaneService;
   
    @GetMapping("/all")
    public ResponseEntity<BaseResponseDTO<List<AirplaneResponse>>> getAllAirplanes(
            @RequestParam(required = false) String airlineId,
            @RequestParam(required = false) String model,
            @RequestParam(required = false) Integer manufactureYear,
            @RequestParam(required = false) Boolean isDeleted) {
        
        List<AirplaneResponse> data = airplaneService.getAllAirplanes(
        airlineId, model, manufactureYear, isDeleted);

        
        return ResponseEntity.ok(new BaseResponseDTO<>(
                HttpStatus.OK.value(),
                data.isEmpty() ? "No Airplane Found" : "Success",
                new Date(),
                data
        ));
    }
    

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponseDTO<AirplaneResponse>> getAirplaneById(@PathVariable String id) {
        try {
            AirplaneResponse data = airplaneService.getAirplaneById(id);
            return ResponseEntity.ok(new BaseResponseDTO<>(
                    HttpStatus.OK.value(),
                    "Success",
                    new Date(),
                    data
            ));
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new BaseResponseDTO<>(
                    HttpStatus.NOT_FOUND.value(),
                    ex.getMessage(),
                    new Date(),
                    null
            ));
        }
    }
    
    
    @PostMapping("/create")
    public ResponseEntity<BaseResponseDTO<?>> createAirplane(
            @Valid @RequestBody AirplaneCreateRequest dto,
            BindingResult bindingResult 
    ) {
        
        if (bindingResult.hasFieldErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            List<FieldError> errors = bindingResult.getFieldErrors();
            for (FieldError error : errors) {
                errorMessages.append(error.getDefaultMessage()).append("; ");
            }
            String message = errorMessages.substring(0, errorMessages.length() - 2);

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new BaseResponseDTO<>(
                    HttpStatus.BAD_REQUEST.value(),
                    message, 
                    new Date(),
                    null
            ));
        }

        try {
            AirplaneResponse data = airplaneService.createAirplane(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(new BaseResponseDTO<>(
                    HttpStatus.CREATED.value(),
                    "Airplane registered successfully!",
                    new Date(),
                    data
            ));
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new BaseResponseDTO<>(
                    HttpStatus.INTERNAL_SERVER_ERROR.value(),
                    ex.getMessage(),
                    new Date(),
                    null
            ));
        }
    }
    

    @PutMapping("/{id}/update")
    public ResponseEntity<BaseResponseDTO<?>> updateAirplane( 
            @PathVariable String id,
            @Valid @RequestBody AirplaneUpdateRequest dto,
            BindingResult bindingResult 
    ) {

        if (bindingResult.hasFieldErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            List<FieldError> errors = bindingResult.getFieldErrors();
            for (FieldError error : errors) {
                errorMessages.append(error.getDefaultMessage()).append("; ");
            }
            String message = errorMessages.substring(0, errorMessages.length() - 2);

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new BaseResponseDTO<>(
                    HttpStatus.BAD_REQUEST.value(),
                    message, 
                    new Date(),
                    null
            ));
        }

        try {
            dto.setId(id);
            AirplaneResponse data = airplaneService.updateAirplane(dto);
            return ResponseEntity.ok(new BaseResponseDTO<>(
                    HttpStatus.OK.value(),
                    "Airplane updated successfully!",
                    new Date(),
                    data
            ));
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new BaseResponseDTO<>(
                    HttpStatus.NOT_FOUND.value(),
                    ex.getMessage(),
                    new Date(),
                    null
            ));
        }
    }
    

    
    @PostMapping("/{id}/delete")
    public ResponseEntity<BaseResponseDTO<Void>> deleteAirplane(@PathVariable String id) {
        try {
            airplaneService.deleteAirplane(id);
            return ResponseEntity.ok(new BaseResponseDTO<>(
                    HttpStatus.OK.value(),
                    "Airplane deactivated successfully!",
                    new Date(),
                    null
            ));
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new BaseResponseDTO<>(
                    HttpStatus.BAD_REQUEST.value(),
                    ex.getMessage(),
                    new Date(),
                    null
            ));
        }
    }

    

    @PostMapping("/{id}/activate")
    public ResponseEntity<BaseResponseDTO<Void>> activateAirplane(@PathVariable String id) {
        try {
            airplaneService.activateAirplane(id);
            return ResponseEntity.ok(new BaseResponseDTO<>(
                    HttpStatus.OK.value(),
                    "Airplane activated successfully!",
                    new Date(),
                    null
            ));
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new BaseResponseDTO<>(
                    HttpStatus.BAD_REQUEST.value(),
                    ex.getMessage(),
                    new Date(),
                    null
            ));
        }
    }
}