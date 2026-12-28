package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;
import org.yearup.models.Product;
import org.yearup.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    @Mock
    private ProductRepository repository;

    @InjectMocks
    private ProductService service;

    @Test
    void searchNotFeatured(){
        // arrange
        Product product1 = new Product(1, "GTA VI", BigDecimal.valueOf(99.99), 1, "action-adventure video game", "Action", 67, false, null);
        Product product2 = new Product(2, "Red Dead Redemption 2", BigDecimal.valueOf(59.99), 1, "Western action-adventure game", "Adventure", 26, true, null);
        Product product3 = new Product(3, "Cyberpunk 2077", BigDecimal.valueOf(17.99), 1, "single-player, first-person open-world action RPG", "RPG", 69, false, null);

        // store to list
        List<Product> products = new ArrayList<>();

        // add to list
        products.add(product1);
        products.add(product2);
        products.add(product3);

        // return check
        when(this.repository.findAll()).thenReturn(products);

        // act
        List<Product> result = this.service.search(null,null,null,null);

        // assert
        int expected = 3;
        int actual = result.size();

        // check to see if they match
        assertEquals(expected, actual);
    }

    @Test
    void updateStock(){
        // arrange original
        Product exist = new Product(1, "GTA VI", BigDecimal.valueOf(99.99), 1, "action-adventure video game", "Action", 67, false, null);

        // arrange updated
        Product update = new Product(1, "GTA VI", BigDecimal.valueOf(79.99), 1, "action-adventure video game", "Action", 1_000_000, false, null);

        // find original
        when(this.repository.findById(1)).thenReturn(Optional.of(exist));

        // fing updated
        when(this.repository.save(exist)).thenReturn(exist);

        // act
        Product result = this.service.update(1, update);

        // assert
        int expected = 1_000_000;
        int actual = result.getStock();

        // check to see if they match
        assertEquals(expected, actual);
    }

    @Test
    void search() {


    }

    @Test
    void listByCategoryId() {
    }

    @Test
    void getById() {
    }

    @Test
    void create() {
    }

    @Test
    void update() {
    }

    @Test
    void delete() {
    }
}