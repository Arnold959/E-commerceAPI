package org.yearup.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.yearup.models.CartItem;

import java.util.List;

@Repository
public interface ShoppingCartRepository extends JpaRepository<CartItem, Integer>
{
    //Find all items belonging to a customer
    List<CartItem> findByUserId(int userId);

    //Retrieve cart items in a consistent order for checkout
    List<CartItem> findByUserIdOrderByProductId(int userId);
    //  Find a specific product in a customer's cart
    CartItem findByUserIdAndProductId(int userId, int productId);

    void deleteByUserId(int userId);
}
