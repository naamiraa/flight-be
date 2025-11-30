package apap.ti._5.flight_2306165931_be.restservice.bill;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import apap.ti._5.flight_2306165931_be.model.Bill;
import apap.ti._5.flight_2306165931_be.repository.BillRepository;
import apap.ti._5.flight_2306165931_be.restdto.request.Bill.CreateBillRequestDTO;
import apap.ti._5.flight_2306165931_be.restdto.request.Bill.PayBillRequestDTO;
import apap.ti._5.flight_2306165931_be.restdto.response.BillResponseDTO;
import apap.ti._5.flight_2306165931_be.restdto.external.ProfileResponseDTO;
import apap.ti._5.flight_2306165931_be.restdto.external.loyalty.UseCouponResponseDTO;
import apap.ti._5.flight_2306165931_be.restservice.external.LoyaltyExternalService;
import apap.ti._5.flight_2306165931_be.restservice.external.ProfileExternalService;
import jakarta.transaction.Transactional;
import org.springframework.http.MediaType;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BillServiceImpl implements BillService {

    private final BillRepository billRepository;
    private final RestTemplate restTemplate;
    private final LoyaltyExternalService loyaltyExternalService;
    
    private final ProfileExternalService profileExternalService; 

    private static final int STATUS_UNPAID = 0;
    private static final int STATUS_PAID = 1;

    @Value("${flight.url}") private String flightBaseUrl;
    @Value("${flight.key-out.vehicle}") private String vehicleApiKey;
    @Value("${external.vehicle-url}") private String vehicleBaseUrl;

    @Value("${flight.key-out.accommodation}") private String accommodationApiKey;
    @Value("${external.accommodation-url}") private String accommodationBaseUrl;
    @Value("${external.tourpackage-url}") private String tourPackageBaseUrl;
    @Value("${flight.key-out.tourpackage}") private String tourPackageApiKey;

    @Value("${flight.key-out.insurance}") private String insuranceApiKey; // 🆕 Kunci untuk Insurance
    @Value("${external.insurance-url}") private String insuranceBaseUrl;

    // Tambahkan ini di kelas BillServiceImpl, di atas metode @Value atau constructor.
    private static final List<String> VALID_SERVICES = List.of(
        "FLIGHT", 
        "VEHICLE_RENTAL", 
        "ACCOMMODATION", 
        "TOURPACKAGE", 
        "INSURANCE"
    );

    @Override
    public BillResponseDTO createBill(CreateBillRequestDTO request) {
        Bill bill = new Bill();
        
        // customerId: String di DTO ke String di Model (OK)
        bill.setCustomerId(request.getCustomerId()); 

        String incomingServiceName = request.getServiceName().toUpperCase(); // Konversi ke UPPERCASE
    
        if (!VALID_SERVICES.contains(incomingServiceName)) {
            // Jika serviceName tidak ada dalam daftar yang valid
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, 
                "Service Name '" + request.getServiceName() + "' is not a recognized service name."
            );
        }
        
        // serviceName: String ke String (OK)
        bill.setServiceName(request.getServiceName()); 
        bill.setServiceReferenceId(request.getServiceReferenceId());
        
        bill.setDescription(request.getDescription());
        bill.setAmount(request.getAmount());
        
        // Status: Set ke nilai Integer (0 = UNPAID)
        bill.setStatus(STATUS_UNPAID); 
        bill.setPaymentTimestamp(null);
        
        Bill savedBill = billRepository.save(bill);
        return BillResponseDTO.fromEntity(savedBill);
    }

    @Override
    public BillResponseDTO getBillById(String billId) {
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new RuntimeException("Bill not found with ID: " + billId));
        return BillResponseDTO.fromEntity(bill);
    }

    @Override
    public List<BillResponseDTO> getAllBills(String customerId, String serviceName, Integer status) {
        
        List<Bill> allBills = billRepository.findAll();

        List<Bill> filteredBills = allBills.stream()
                
                // Filter by customerId (jika ada)
                .filter(bill -> customerId == null || customerId.isEmpty() ||
                        (bill.getCustomerId() != null && 
                         bill.getCustomerId().toString().toLowerCase().contains(customerId.toLowerCase())))
                
                // Filter by serviceName (jika ada)
                .filter(bill -> serviceName == null || serviceName.isEmpty() ||
                        (bill.getServiceName() != null && bill.getServiceName().equalsIgnoreCase(serviceName)))
                
                // Filter by status (jika ada)
                .filter(bill -> status == null ||
                        (bill.getStatus() != null && bill.getStatus().equals(status)))
                
                .collect(Collectors.toList());

        return filteredBills.stream()
                .map(BillResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<BillResponseDTO> getBillsByCustomer(String customerId, Integer status, String sort) {
        List<Bill> bills = billRepository.findByCustomerId(customerId);

        List<Bill> filteredBills = bills.stream()
                // Filter by status (jika ada)
                .filter(bill -> status == null ||
                        (bill.getStatus() != null && bill.getStatus().equals(status)))
                .collect(Collectors.toList());

        if (sort != null && !sort.isEmpty()) {
            try {
                String[] sortParams = sort.split(",");
                String field = sortParams[0];
                String direction = sortParams.length > 1 ? sortParams[1] : "asc";

                Comparator<Bill> comparator = null;
                
                if (field.equalsIgnoreCase("createdAt")) {
                    comparator = Comparator.comparing(Bill::getCreatedAt);
                } else if (field.equalsIgnoreCase("serviceName")) {
                    comparator = Comparator.comparing(Bill::getServiceName);
                } 

                if (comparator != null) {
                    if (direction.equalsIgnoreCase("desc")) {
                        comparator = comparator.reversed();
                    }
                    filteredBills.sort(comparator);
                }
            } catch (Exception e) {
                System.err.println("Invalid sort parameter: " + sort);
            }
        }

        return filteredBills.stream()
                .map(BillResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    // UBAH: Tipe input serviceName menjadi String dan status menjadi Integer
    public List<BillResponseDTO> getBillsByService(String serviceName, Integer status, String customerId) {
        
        // PENTING: findByServiceName di Repository sekarang menerima String (OK)
        List<Bill> bills = billRepository.findByServiceName(serviceName);

        List<Bill> filteredBills = bills.stream()
                // Filter by status: Sekarang Integer ke Integer
                .filter(bill -> status == null || (bill.getStatus() != null && bill.getStatus().equals(status)))
                
                // Filter by customerId: String ke String (OK)
                .filter(bill -> customerId == null || customerId.isEmpty() ||
                        (bill.getCustomerId() != null && 
                         bill.getCustomerId().toLowerCase().contains(customerId.toLowerCase())))
                
                .collect(Collectors.toList());

        return filteredBills.stream()
                .map(BillResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public BillResponseDTO payBill(String billId, PayBillRequestDTO request, String token) {
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new RuntimeException("Bill not found with ID: " + billId));
        
        // UBAH: Status.PAID menjadi nilai Integer
        if (bill.getStatus() != 0) { 
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bill is not in unpaid status.");
        }
        if (bill.getStatus() == STATUS_PAID) { 
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bill is already paid.");
        }

        ProfileResponseDTO userProfile = profileExternalService.getUserProfile(token);
        
        if (userProfile == null) {
            throw new RuntimeException("Failed to retrieve user profile information.");
        }

        if (!bill.getCustomerId().equals(userProfile.getId())) {
             throw new RuntimeException("Unauthorized: You can only pay your own bills.");
        }

        // Validasi Kupon
        long amountToPay = bill.getAmount();
        if (request != null && request.getCouponCode() != null && !request.getCouponCode().isEmpty()) {
            
            UseCouponResponseDTO couponResult = loyaltyExternalService.redeemCoupon(
                userProfile.getId(), 
                request.getCouponCode()
            );

            // Cek apakah valid
            if (Boolean.TRUE.equals(couponResult.getIsValid())) {
                double discountPercent = couponResult.getPercentOff();
                amountToPay = (long) (bill.getAmount() * (100.0 - discountPercent) / 100.0);
                System.out.println("Coupon Applied! Discount: " + discountPercent + "%");

                bill.setAmount(amountToPay);
            } else {
                throw new RuntimeException("Coupon failed: " + couponResult.getMessage());
            }
        }

        // Cek Saldo
        long userBalance = userProfile.getSaldo();
        
        if (userBalance < amountToPay) {
            throw new RuntimeException("User balance insufficient, please Top Up balance.");
        }

        // POTONG SALDO
        long newBalance = userBalance - amountToPay;
        profileExternalService.updateUserBalance(token, userProfile.getId(), newBalance, userProfile);

        // Update Status Bill
        bill.setAmount(amountToPay);
        bill.setStatus(STATUS_PAID); 
        bill.setPaymentTimestamp(LocalDateTime.now());
        Bill paidBill = billRepository.save(bill);

        // Callback
        sendCallbackToService(bill.getServiceName(), bill.getServiceReferenceId());


        loyaltyExternalService.addLoyaltyPoints(userProfile.getId(), amountToPay);

        return BillResponseDTO.fromEntity(paidBill);
    }




    private void sendCallbackToService(String serviceName, String referenceId) {
        String callbackUrl = "";
        String apiKey = "";

        Object requestBody = null;
        HttpMethod httpMethod = HttpMethod.PUT;
        
        String service = serviceName.toUpperCase();
        
        try { 
            System.out.println("DEBUG: Processing service name: " + service);

            switch (service) { 
                case "FLIGHT":
                    callbackUrl = flightBaseUrl + referenceId + "/payment-success";
                    restTemplate.put(callbackUrl, null);
                    System.out.println("[CALLBACK] Sukses mengirim update ke Flight Booking ID: " + referenceId + " (Internal)");
                    return; 
                    
                case "VEHICLE_RENTAL": 
                    callbackUrl = vehicleBaseUrl + "/bookings/" + referenceId + "/update-status-paid"; 
                    apiKey = vehicleApiKey; 
                    break;
                
                case "ACCOMMODATION": 
                    callbackUrl = accommodationBaseUrl + "/api/bookings/status/pay";
                    apiKey = accommodationApiKey;
                    
                    httpMethod = HttpMethod.POST; 
                    
                    Map<String, String> bodyMap = new HashMap<>();
                    bodyMap.put("bookingID", referenceId);
                    requestBody = bodyMap;
                    break;
                    
                case "TOURPACKAGE": 
                    callbackUrl = tourPackageBaseUrl + "/api/package/payment/update"; 
                    apiKey = tourPackageApiKey;
                    
                    // Method POST
                    httpMethod = HttpMethod.POST;
                    
                    // Tour butuh packageId (String) dan status (Integer 1)
                    Map<String, Object> tourBody = new HashMap<>();
                    tourBody.put("packageId", referenceId);
                    tourBody.put("status", 1); // 1 = PAID
                    requestBody = tourBody;
                    break;

                case "INSURANCE": 
                    callbackUrl = insuranceBaseUrl + "/policies/" + referenceId + "/payment-confirmed"; 
                    apiKey = insuranceApiKey;
                    break;
                    
                default:
                    System.out.println("[CALLBACK] ERROR: Unknown Service Name encountered: " + serviceName);
                    return; 
            }

            if (!apiKey.isEmpty()) {
                 HttpHeaders headers = new HttpHeaders();
                 headers.set("API-KEY", apiKey); 
                 
                 if (requestBody != null) {
                     headers.setContentType(MediaType.APPLICATION_JSON);
                 }
                 
                 HttpEntity<Object> entity = new HttpEntity<>(requestBody, headers); 
                 
                 restTemplate.exchange(callbackUrl, httpMethod, entity, Object.class);
                 
                 System.out.println("[CALLBACK] Sukses mengirim update ke " + serviceName + " ID: " + referenceId);
             }

        } catch (Exception e) {
            System.err.println("[CALLBACK] ERROR: Gagal mengirim callback ke " + serviceName + " (" + callbackUrl + "). " + e.getMessage());
        }
    }
    


    @Override
    public void updateBillAmount(String serviceName, String serviceReferenceId, Long newAmount) { 
        Bill bill = billRepository.findByServiceNameAndServiceReferenceId(serviceName, serviceReferenceId)
                .orElse(null);

        if (bill != null) {
            if (bill.getStatus() == STATUS_UNPAID) { 
                bill.setAmount(newAmount);
                billRepository.save(bill);
                System.out.println("LOG: Bill amount updated for " + serviceName + " ID: " + serviceReferenceId);
            } else {
                System.out.println("LOG: Cannot update Bill. Status is already " + bill.getStatus());
            }
        } else {
            System.err.println("LOG: Bill not found for " + serviceName + " ID: " + serviceReferenceId);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Bill not found for the given reference ID"); 
        }
    }
}

// buat redeploy