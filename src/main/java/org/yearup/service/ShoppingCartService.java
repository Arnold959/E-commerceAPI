package org.yearup.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;
import org.yearup.repository.UserRepository;

@Service
public class ShoppingCartService
{
    // a shopping cart is built from cart rows plus a product lookup for each row
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;
    private final UserRepository userRepository;

    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository,
                               ProductService productService, UserRepository userRepository)
    {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
        this.userRepository = userRepository;
    }

    public ShoppingCart getByUserId(int userId)
    {
        // load the user's cart rows, look up each product, and build the ShoppingCart
        ShoppingCart shoppingCart = new ShoppingCart();
        for (CartItem row : shoppingCartRepository.findByUserId(userId)){
            ShoppingCartItem item = new ShoppingCartItem();
            item.setProduct(requireProduct(row.getProductId()));
            item.setQuantity(row.getQuantity());
            shoppingCart.add(item);
        }
        return shoppingCart;
    }

    // add additional methods here
    //Add a product or increase and existing quantity.
    @Transactional
    public ShoppingCart addProduct(int userId, int productId)
    {
       lockUser(userId);
       Product product = requireProduct(productId);
       CartItem row = shoppingCartRepository.findByUserIdAndProductId(userId, productId);
       if (row == null){
           row = new CartItem();
           row.setUserId(userId);
           row.setProductId(productId);
           return saveQuantity(row,1,product);
       }
       //Increase quantity if the product already exists
        return saveQuantity(
                row,
                row.getQuantity()+1,
                product);
    }
    //Update the quantity of an existing cart item.
    @Transactional
    public ShoppingCart updateQuantity(int userId, int productId,int quantity)
    {
        lockUser(userId);
        CartItem row = shoppingCartRepository.findByUserIdAndProductId(userId, productId);
        if (row == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        }
        return saveQuantity(
                row,
                quantity,
                requireProduct(productId)
        );
    }
    //Shared method for adding and updating quantities.
    private ShoppingCart saveQuantity(CartItem row, int quantity, Product product)
    {
        if(quantity < 1){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be positive");
        }
        if (quantity > product.getStock()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Not enough stock");
        }
        row.setQuantity(quantity);
        shoppingCartRepository.save(row);
        return getByUserId(row.getUserId());
    }
    //Reusable method for checking whether a product exists
    private Product requireProduct(int productId)
    {
        Product product = productService.getById(productId);
        if (product == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        }
        return product;
    }
    private void lockUser(int userId)
    {
        userRepository.findForCheckout(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }
    //Remove all products from the customer's cart.
    @Transactional
    public ShoppingCart removeProduct(int userId, int productId)
    {
        lockUser(userId);
        shoppingCartRepository.deleteByUserId(userId);
        return new ShoppingCart();
    }
}
