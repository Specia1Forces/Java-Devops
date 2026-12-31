package testtask.shift.shopapi.repository;

import testtask.shift.shopapi.model.Product;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

abstract class InMemoryProductRepository<T extends Product> {
    private final ConcurrentMap<Long, T> products = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong();

    public List<T> findAll() {
        return List.copyOf(products.values());
    }

    public Optional<T> findById(long id) {
        return Optional.ofNullable(products.get(id));
    }

    public T save(T product) {
        if (product.getId() == null) {
            product.setId(nextId.incrementAndGet());
        }
        products.put(product.getId(), product);
        return product;
    }
}
