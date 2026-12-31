package org.yearup.repository;

import org.junit.jupiter.api.Test;
import org.yearup.models.Product;
import org.yearup.repository.ProductRepository;
import org.yearup.service.ProductService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceTest {
    private final ProductRepository repository = mock(ProductRepository.class);
    private final ProductService service = new ProductService(repository);

    //Test that non-featured products are returned.
    @Test
    void noFiltersIncludesNonFeaturedProducts() {
        Product normal = new Product();
        normal.setProductId(1);
        normal.setFeatured(false);

        Product featured = new Product();
        featured.setProductId(2);
        featured.setFeatured(true);

        when(repository.findAll()).thenReturn(List.of(normal,featured));

        List<Product>results = service.search(null,null,null,null);
        assertEquals(2,results.size());
    }
    //Test that stock updates are saved.
    @Test
    void stockUpdateShouldBeSaved(){
        Product existing =new Product();
        existing.setProductId(1);
        existing.setStock(10);

        Product updated = new Product();
        updated.setName("Laptop");
        updated.setPrice(new BigDecimal("899.99"));
        updated.setStock(50);

        when(repository.findById(1)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Product result = service.update(1,updated);
        assertEquals(50,result.getStock());
        verify(repository).save(existing);
    }

}
