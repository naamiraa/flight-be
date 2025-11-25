package apap.ti._5.flight_2306165931_be.restcontroller;

import apap.ti._5.flight_2306165931_be.model.ServiceName;
import apap.ti._5.flight_2306165931_be.model.Status;
import apap.ti._5.flight_2306165931_be.restdto.request.Bill.CreateBillRequestDTO;
import apap.ti._5.flight_2306165931_be.restdto.request.Bill.PayBillRequestDTO;
import apap.ti._5.flight_2306165931_be.restdto.request.Bill.UpdateBillRequestDTO;
import apap.ti._5.flight_2306165931_be.restdto.response.BillResponseDTO;
import apap.ti._5.flight_2306165931_be.restservice.bill.BillService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import apap.ti._5.flight_2306165931_be.restdto.response.BaseResponseDTO;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError; 

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/bill")
@RequiredArgsConstructor
public class BillController {

    private final BillService billService;


    @PostMapping("/create")
    public ResponseEntity<BaseResponseDTO<?>> createBill(
            @Valid @RequestBody CreateBillRequestDTO request,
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
            BillResponseDTO responseDTO = billService.createBill(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(new BaseResponseDTO<>(
                    HttpStatus.CREATED.value(),
                    "Bill created successfully",
                    new Date(),
                    responseDTO
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new BaseResponseDTO<>(
                    HttpStatus.BAD_REQUEST.value(),
                    e.getMessage(), 
                    new Date(),
                    null
            ));
        }
    }

    @GetMapping("/detail/{billId}")
    public ResponseEntity<BaseResponseDTO<?>> getBillById(@PathVariable String billId) {
        try {
            BillResponseDTO responseDTO = billService.getBillById(billId);
            return ResponseEntity.ok(new BaseResponseDTO<>(
                    HttpStatus.OK.value(),
                    "Success",
                    new Date(),
                    responseDTO
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new BaseResponseDTO<>(
                    HttpStatus.NOT_FOUND.value(),
                    e.getMessage(),
                    new Date(),
                    null
            ));
        }
    }

    @GetMapping
    public ResponseEntity<BaseResponseDTO<?>> getAllBills(
            @RequestParam(required = false) String customerId,
            @RequestParam(required = false) ServiceName serviceName,
            @RequestParam(required = false) Status status
    ) {
        try {
            List<BillResponseDTO> responseDTOs = billService.getAllBills(customerId, serviceName, status);
            String message = responseDTOs.isEmpty() ? "No bills found" : "Success";
            return ResponseEntity.ok(new BaseResponseDTO<>(
                    HttpStatus.OK.value(), message, new Date(), responseDTOs
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new BaseResponseDTO<>(
                    HttpStatus.INTERNAL_SERVER_ERROR.value(),
                    e.getMessage(),
                    new Date(),
                    null
            ));
        }
    }

    @GetMapping("/customer")
    public ResponseEntity<BaseResponseDTO<?>> getCustomerBills(
            @RequestParam("customerId") String customerId,
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) String sort
    ) {
        try {
            List<BillResponseDTO> responseDTOs = billService.getBillsByCustomer(customerId, status, sort);
            String message = responseDTOs.isEmpty() ? "No bills found for customer " + customerId : "Success";
            return ResponseEntity.ok(new BaseResponseDTO<>(
                    HttpStatus.OK.value(),
                    message,
                    new Date(),
                    responseDTOs
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new BaseResponseDTO<>(
                    HttpStatus.INTERNAL_SERVER_ERROR.value(),
                    e.getMessage(),
                    new Date(),
                    null
            ));
        }
    }

    @GetMapping("/service/{serviceName}")
    public ResponseEntity<BaseResponseDTO<?>> getServiceBills(
            @PathVariable ServiceName serviceName,
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) String customerId 
    ) {
        try {
            List<BillResponseDTO> responseDTOs = billService.getBillsByService(serviceName, status, customerId);
            String message = responseDTOs.isEmpty() ? "No bills found for service " + serviceName : "Success";
            return ResponseEntity.ok(new BaseResponseDTO<>(
                    HttpStatus.OK.value(),
                    message,
                    new Date(),
                    responseDTOs
            ));
        }catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new BaseResponseDTO<>(
                    HttpStatus.INTERNAL_SERVER_ERROR.value(),
                    e.getMessage(),
                    new Date(),
                    null
            ));
        }
    }

    @PostMapping("/{billId}/pay")
    public ResponseEntity<BaseResponseDTO<?>> payBill(
            @PathVariable String billId,
            @RequestBody(required = false) PayBillRequestDTO request,
            @RequestHeader("Authorization") String token // <--- Tangkap Token
    ) {
        try {
            String jwtToken = token.substring(7);
            
            BillResponseDTO responseDTO = billService.payBill(billId, request, jwtToken);
            
            return ResponseEntity.ok(new BaseResponseDTO<>(
                    HttpStatus.OK.value(),
                    "Payment successful",
                    new Date(),
                    responseDTO
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new BaseResponseDTO<>(
                    HttpStatus.BAD_REQUEST.value(),
                    e.getMessage(), 
                    new Date(),
                    null
            ));
        }
    }



    @PutMapping("/update-amount")
    public ResponseEntity<BaseResponseDTO<?>> updateBillAmount(
            @RequestBody UpdateBillRequestDTO request
    ) {
        try {
            billService.updateBillAmount(
                request.getServiceName(), 
                request.getServiceReferenceId(), 
                request.getAmount()
            );

            return ResponseEntity.ok(new BaseResponseDTO<>(
                    HttpStatus.OK.value(),
                    "Bill amount updated successfully",
                    new Date(),
                    null
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new BaseResponseDTO<>(
                    HttpStatus.BAD_REQUEST.value(),
                    e.getMessage(),
                    new Date(),
                    null
            ));
        }
    }
}