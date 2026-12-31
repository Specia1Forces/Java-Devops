package testtask.shift.shopapi.service;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import testtask.shift.shopapi.model.laptop.Laptop;
import testtask.shift.shopapi.repository.LaptopRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LaptopServiceUnitTest {
    private final LaptopService service = new LaptopServiceImpl(new LaptopRepository());

    @Test
    void assignsDistinctIdsAndFindsSavedLaptops() {
        Laptop first = service.save(new Laptop());
        Laptop second = service.save(new Laptop());

        assertThat(first.getId()).isNotNull().isNotEqualTo(second.getId());
        assertThat(second.getId()).isNotNull();
        assertThat(service.getLaptop(first.getId())).isSameAs(first);
        assertThat(service.getAllLaptops()).containsExactlyInAnyOrder(first, second);
    }

    @Test
    void savesUpdatedLaptopUnderItsExistingId() {
        Laptop original = service.save(new Laptop());
        Laptop replacement = new Laptop();
        replacement.setId(original.getId());
        replacement.setProducer("Updated");

        service.save(replacement);

        assertThat(service.getLaptop(original.getId()).getProducer()).isEqualTo("Updated");
        assertThat(service.getAllLaptops()).containsExactly(replacement);
    }

    @Test
    void reportsNotFoundForUnknownId() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.getLaptop(1L));

        assertThat(error.getStatus()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
