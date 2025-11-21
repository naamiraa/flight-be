package apap.ti._5.flight_2306165931_be.restcontroller;

import apap.ti._5.flight_2306165931_be.restdto.response.BaseResponseDTO;
import apap.ti._5.flight_2306165931_be.restdto.response.HomeResponseDTO;
import apap.ti._5.flight_2306165931_be.restservice.home.HomeRestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import org.springframework.security.access.prepost.PreAuthorize; 

import java.util.Date;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class HomeController {
    
    private final HomeRestService homeService;
    
    @PreAuthorize("hasAnyAuthority('Superadmin', 'FlightAirline')")
    @GetMapping
    public ResponseEntity<BaseResponseDTO<HomeResponseDTO>> getHome() {
        HomeResponseDTO data = homeService.getDashboardData();
        return ResponseEntity.ok(new BaseResponseDTO<>(
                HttpStatus.OK.value(),
                "Success",
                new Date(),
                data
        ));
    }
}