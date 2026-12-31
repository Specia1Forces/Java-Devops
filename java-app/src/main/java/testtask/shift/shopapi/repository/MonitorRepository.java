package testtask.shift.shopapi.repository;

import org.springframework.stereotype.Repository;
import testtask.shift.shopapi.model.monitor.Monitor;

@Repository
public class MonitorRepository extends InMemoryProductRepository<Monitor> {
}
