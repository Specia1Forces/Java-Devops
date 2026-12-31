package testtask.shift.shopapi.repository;

import org.springframework.stereotype.Repository;
import testtask.shift.shopapi.model.laptop.Laptop;

@Repository
public class LaptopRepository extends InMemoryProductRepository<Laptop> {
}
