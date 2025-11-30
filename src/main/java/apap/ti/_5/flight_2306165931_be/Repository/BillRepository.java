package apap.ti._5.flight_2306165931_be.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import apap.ti._5.flight_2306165931_be.model.Bill;

public interface BillRepository extends JpaRepository<Bill, String> {
    // Untuk PBI-BE-B3: Get Customer Bill
    List<Bill> findByCustomerId(String customerId);

    //Untuk PBI-BE-B4: Get Service Bill
    List<Bill> findByServiceName(String serviceName);

    


    // Optional<Bill> findByServiceNameAndServiceReferenceId(ServiceName serviceName, String serviceReferenceId);
    

    // Perbaikan Error findByServiceNameAndServiceReferenceId: UBAH ServiceName ke String
    Optional<Bill> findByServiceNameAndServiceReferenceId(String serviceName, String serviceReferenceId);
}
