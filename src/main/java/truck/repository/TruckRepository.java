package truck.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import truck.entity.Truck;

public interface TruckRepository extends JpaRepository<Truck, Integer> { // DB 접근 인터페이스
    Optional<Truck> findByOwner_id(Integer owner_id);
}
