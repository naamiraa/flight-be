package apap.ti._5.flight_2306165931_be.restservice;

import apap.ti._5.flight_2306165931_be.model.Airline;
import apap.ti._5.flight_2306165931_be.model.Airplane;
import apap.ti._5.flight_2306165931_be.model.Flight;
import apap.ti._5.flight_2306165931_be.repository.AirlineRepository;
import apap.ti._5.flight_2306165931_be.repository.AirplaneRepository;
import apap.ti._5.flight_2306165931_be.repository.FlightRepository;
import apap.ti._5.flight_2306165931_be.restdto.request.Airplane.AirplaneCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.request.Airplane.AirplaneUpdateRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.AirplaneResponse;
import apap.ti._5.flight_2306165931_be.restservice.airplane.AirplaneRestServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AirplaneServiceImplTest {

    @Mock
    private AirplaneRepository airplaneRepository;
    @Mock
    private AirlineRepository airlineRepository;
    @Mock
    private FlightRepository flightRepository;

    @InjectMocks
    private AirplaneRestServiceImpl airplaneService;

    private Airline airlineGA;
    private Airline airlineSQ;
    private Airplane plane1_GA_Active;
    private Airplane plane2_GA_Inactive;
    private Airplane plane3_SQ_Active;
    private List<Airplane> allPlanes;

    @BeforeEach
    void setUp() {
        airlineGA = new Airline();
        airlineGA.setId("GA");
        airlineGA.setName("Garuda");

        airlineSQ = new Airline();
        airlineSQ.setId("SQ");
        airlineSQ.setName("Singapore");

        LocalDateTime now = LocalDateTime.now();
        
        plane1_GA_Active = new Airplane();
        plane1_GA_Active.setId("GA-ABC");
        plane1_GA_Active.setAirline(airlineGA); 
        plane1_GA_Active.setModel("A330");
        plane1_GA_Active.setManufactureYear(2010);
        plane1_GA_Active.setIsDeleted(false);
        plane1_GA_Active.setSeatCapacity(300);
        plane1_GA_Active.setCreatedAt(now);
        plane1_GA_Active.setUpdatedAt(now);

        plane2_GA_Inactive = new Airplane();
        plane2_GA_Inactive.setId("GA-DEF");
        plane2_GA_Inactive.setAirline(airlineGA);
        plane2_GA_Inactive.setModel("B737");
        plane2_GA_Inactive.setManufactureYear(2015);
        plane2_GA_Inactive.setIsDeleted(true);
        plane2_GA_Inactive.setSeatCapacity(180);
        plane2_GA_Inactive.setCreatedAt(now);
        plane2_GA_Inactive.setUpdatedAt(now);

        plane3_SQ_Active = new Airplane();
        plane3_SQ_Active.setId("SQ-XYZ");
        plane3_SQ_Active.setAirline(airlineSQ);
        plane3_SQ_Active.setModel("A380");
        plane3_SQ_Active.setManufactureYear(2010);
        plane3_SQ_Active.setIsDeleted(false);
        plane3_SQ_Active.setSeatCapacity(500);
        plane3_SQ_Active.setCreatedAt(now);
        plane3_SQ_Active.setUpdatedAt(now);

        allPlanes = List.of(plane1_GA_Active, plane2_GA_Inactive, plane3_SQ_Active);
        
    }

    // --- Tes getAllAirplanes ---
    
    @Test
    void testGetAllAirplanes_NoFilters() {
        when(airplaneRepository.findAll()).thenReturn(allPlanes);
        
        List<AirplaneResponse> result = airplaneService.getAllAirplanes(null, null, null, null);
        
        assertEquals(3, result.size());
        verify(airplaneRepository, times(1)).findAll();
    }

    @Test
    void testGetAllAirplanes_FilterByAirlineId() {
        when(airplaneRepository.findAll()).thenReturn(allPlanes);
        
        List<AirplaneResponse> result = airplaneService.getAllAirplanes("GA", null, null, null);
        
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(a -> a.getAirlineId().equals("GA")));
    }

    @Test
    void testGetAllAirplanes_FilterByModel() {
        when(airplaneRepository.findAll()).thenReturn(allPlanes);
        
        List<AirplaneResponse> result = airplaneService.getAllAirplanes(null, "a3", null, null); // Case-insensitive "a3"
        
        assertEquals(2, result.size()); 
    }

    @Test
    void testGetAllAirplanes_FilterByYear() {
        when(airplaneRepository.findAll()).thenReturn(allPlanes);
        
        List<AirplaneResponse> result = airplaneService.getAllAirplanes(null, null, 2010, null);
        
        assertEquals(2, result.size()); 
    }

    @Test
    void testGetAllAirplanes_FilterByIsDeletedTrue() {
        when(airplaneRepository.findAll()).thenReturn(allPlanes);
        
        List<AirplaneResponse> result = airplaneService.getAllAirplanes(null, null, null, true);
        
        assertEquals(1, result.size()); 
        assertEquals("GA-DEF", result.get(0).getId());
    }

    @Test
    void testGetAllAirplanes_FilterByIsDeletedFalse() {
        when(airplaneRepository.findAll()).thenReturn(allPlanes);
        
        List<AirplaneResponse> result = airplaneService.getAllAirplanes(null, null, null, false);
        
        assertEquals(2, result.size()); 
    }

    @Test
    void testGetAllAirplanes_CombinedFilters() {
        when(airplaneRepository.findAll()).thenReturn(allPlanes);
        
        List<AirplaneResponse> result = airplaneService.getAllAirplanes("GA", "A330", 2010, false);
        
        assertEquals(1, result.size());
        assertEquals("GA-ABC", result.get(0).getId());
    }

    @Test
    void testGetAllAirplanes_EmptyRepository() {
        when(airplaneRepository.findAll()).thenReturn(Collections.emptyList());
        
        List<AirplaneResponse> result = airplaneService.getAllAirplanes(null, null, null, null);
        
        assertEquals(0, result.size());
    }

    // --- Tes getAirplaneById ---

    @Test
    void testGetAirplaneById_Success() {
        when(airplaneRepository.findById("GA-ABC")).thenReturn(Optional.of(plane1_GA_Active));
        
        AirplaneResponse result = airplaneService.getAirplaneById("GA-ABC");
        
        assertNotNull(result);
        assertEquals("GA-ABC", result.getId());
        assertEquals("Garuda", result.getAirlineName());
        assertEquals("Active", result.getStatus());
    }

    @Test
    void testGetAirplaneById_NotFound() {
        when(airplaneRepository.findById("NOT-FOUND")).thenReturn(Optional.empty());

        Exception exception = assertThrows(RuntimeException.class, () -> {
            airplaneService.getAirplaneById("NOT-FOUND");
        });

        assertEquals("Airplane not found with id: NOT-FOUND", exception.getMessage());
    }

    // --- Tes createAirplane ---

    @Test
    void testCreateAirplane_Success() {
        AirplaneCreateRequest request = new AirplaneCreateRequest();
        request.setAirlineId("GA");
        request.setModel("A350");
        request.setManufactureYear(2020);
        request.setSeatCapacity(300);

        when(airlineRepository.findById("GA")).thenReturn(Optional.of(airlineGA));
        
        ArgumentCaptor<Airplane> airplaneCaptor = ArgumentCaptor.forClass(Airplane.class);
        when(airplaneRepository.save(airplaneCaptor.capture())).thenAnswer(invocation -> invocation.getArgument(0));

        AirplaneResponse result = airplaneService.createAirplane(request);
        
        Airplane savedAirplane = airplaneCaptor.getValue(); 

        assertNotNull(result);
        assertEquals("A350", result.getModel());
        assertEquals("Garuda", result.getAirlineName());
        assertTrue(result.getId().startsWith("GA-")); 
        assertEquals(3, result.getId().substring(3).length());
        assertFalse(result.getIsDeleted());

        assertEquals("A350", savedAirplane.getModel());
        assertEquals(airlineGA, savedAirplane.getAirline());
    }

    @Test
    void testCreateAirplane_AirlineNotFound() {
        AirplaneCreateRequest request = new AirplaneCreateRequest();
        request.setAirlineId("NOT-FOUND");
        
        when(airlineRepository.findById("NOT-FOUND")).thenReturn(Optional.empty());

        Exception exception = assertThrows(RuntimeException.class, () -> {
            airplaneService.createAirplane(request);
        });

        assertEquals("Airline not found with id: NOT-FOUND", exception.getMessage());
        verify(airplaneRepository, times(0)).save(any());
    }

    // --- Tes updateAirplane ---

    @Test
    void testUpdateAirplane_Success() {
        AirplaneUpdateRequest request = new AirplaneUpdateRequest();
        request.setId("GA-ABC");
        request.setModel("A330-Neo");
        request.setManufactureYear(2019);
        request.setAirlineId("SQ"); 

        when(airplaneRepository.findById("GA-ABC")).thenReturn(Optional.of(plane1_GA_Active));
        when(airlineRepository.findById("SQ")).thenReturn(Optional.of(airlineSQ));
        when(airplaneRepository.save(any(Airplane.class))).thenAnswer(inv -> inv.getArgument(0));

        assertEquals("Garuda", plane1_GA_Active.getAirline().getName());
        assertEquals("A330", plane1_GA_Active.getModel());

        AirplaneResponse result = airplaneService.updateAirplane(request);

        // --- ASSERT ---
        assertEquals("A330-Neo", plane1_GA_Active.getModel());
        assertEquals(2019, plane1_GA_Active.getManufactureYear());
        assertEquals(airlineSQ, plane1_GA_Active.getAirline()); 

        assertEquals("GA-ABC", result.getId());
        assertEquals("Singapore", result.getAirlineName());
        assertEquals("A330-Neo", result.getModel()); 
        assertEquals(2019, result.getManufactureYear()); 

        verify(airplaneRepository, times(1)).findById("GA-ABC");
        verify(airlineRepository, times(1)).findById("SQ");
        verify(airplaneRepository, times(1)).save(plane1_GA_Active);
    }

    @Test
    void testUpdateAirplane_AirplaneNotFound() {
        AirplaneUpdateRequest request = new AirplaneUpdateRequest();
        request.setId("NOT-FOUND");

        when(airplaneRepository.findById("NOT-FOUND")).thenReturn(Optional.empty());

        Exception exception = assertThrows(RuntimeException.class, () -> {
            airplaneService.updateAirplane(request);
        });

        assertEquals("Airplane not found with id: NOT-FOUND", exception.getMessage());
        verify(airlineRepository, times(0)).findById(anyString()); 
        verify(airplaneRepository, times(0)).save(any());
    }

    @Test
    void testUpdateAirplane_AirlineNotFound() {
        AirplaneUpdateRequest request = new AirplaneUpdateRequest();
        request.setId("GA-ABC");
        request.setAirlineId("NOT-FOUND");

        when(airplaneRepository.findById("GA-ABC")).thenReturn(Optional.of(plane1_GA_Active));
        when(airlineRepository.findById("NOT-FOUND")).thenReturn(Optional.empty());

        Exception exception = assertThrows(RuntimeException.class, () -> {
            airplaneService.updateAirplane(request);
        });

        assertEquals("Airline not found with id: NOT-FOUND", exception.getMessage());
        verify(airplaneRepository, times(0)).save(any());
    }

    // --- Tes deleteAirplane ---

    @Test
    void testDeleteAirplane_Success_NoActiveFlights() {
        when(airplaneRepository.findById("GA-ABC")).thenReturn(Optional.of(plane1_GA_Active));
        when(flightRepository.findActiveFlightsByAirplane(plane1_GA_Active)).thenReturn(Collections.emptyList());

        assertFalse(plane1_GA_Active.getIsDeleted()); 

        airplaneService.deleteAirplane("GA-ABC");

        assertTrue(plane1_GA_Active.getIsDeleted());
        verify(airplaneRepository, times(1)).save(plane1_GA_Active);
    }

    @Test
    void testDeleteAirplane_AirplaneNotFound() {
        when(airplaneRepository.findById("NOT-FOUND")).thenReturn(Optional.empty());

        Exception exception = assertThrows(RuntimeException.class, () -> {
            airplaneService.deleteAirplane("NOT-FOUND");
        });
        
        assertEquals("Airplane not found with id: NOT-FOUND", exception.getMessage());
    }

    @Test
    void testDeleteAirplane_Failure_HasActiveFlights() {
        when(airplaneRepository.findById("GA-ABC")).thenReturn(Optional.of(plane1_GA_Active));
        when(flightRepository.findActiveFlightsByAirplane(plane1_GA_Active)).thenReturn(List.of(new Flight())); // Ada flight aktif

        Exception exception = assertThrows(RuntimeException.class, () -> {
            airplaneService.deleteAirplane("GA-ABC");
        });

        assertEquals("Cannot deactivate airplane. It is still in use by active flights.", exception.getMessage());
        assertFalse(plane1_GA_Active.getIsDeleted()); 
        verify(airplaneRepository, times(0)).save(any()); 
    }

    // --- Tes activateAirplane ---

    @Test
    void testActivateAirplane_Success() {
        when(airplaneRepository.findById("GA-DEF")).thenReturn(Optional.of(plane2_GA_Inactive));
        
        assertTrue(plane2_GA_Inactive.getIsDeleted()); 

        airplaneService.activateAirplane("GA-DEF");

        assertFalse(plane2_GA_Inactive.getIsDeleted()); 
        verify(airplaneRepository, times(1)).save(plane2_GA_Inactive);
    }

    @Test
    void testActivateAirplane_AirplaneNotFound() {
        when(airplaneRepository.findById("NOT-FOUND")).thenReturn(Optional.empty());

        Exception exception = assertThrows(RuntimeException.class, () -> {
            airplaneService.activateAirplane("NOT-FOUND");
        });

        assertEquals("Airplane not found with id: NOT-FOUND", exception.getMessage());
    }

    @Test
    void testActivateAirplane_Failure_AlreadyActive() {
        when(airplaneRepository.findById("GA-ABC")).thenReturn(Optional.of(plane1_GA_Active));
        
        assertFalse(plane1_GA_Active.getIsDeleted());
        
        Exception exception = assertThrows(RuntimeException.class, () -> {
            airplaneService.activateAirplane("GA-ABC");
        });

        assertEquals("Airplane is already active.", exception.getMessage());
        verify(airplaneRepository, times(0)).save(any());
    }
}