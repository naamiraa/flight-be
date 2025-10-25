package apap.ti._5.flight_2306165931_be.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import apap.ti._5.flight_2306165931_be.model.Airplane;

import java.util.List;

@Repository
public interface AirplaneRepository extends JpaRepository<Airplane, String> {
    
    // Semua pesawat aktif
    List<Airplane> findByIsDeletedFalse();

    // Semua pesawat nonaktif
    List<Airplane> findByIsDeletedTrue();


}
