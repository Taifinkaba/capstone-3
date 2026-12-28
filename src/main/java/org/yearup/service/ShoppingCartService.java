package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;

import java.util.List;

@Service
public class ShoppingCartService
{
    // a shopping cart is built from cart rows plus a product lookup for each row
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;

    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository, ProductService productService)
    {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
    }

    public ShoppingCart getByUserId(int userId)
    {
        // load the user's cart rows, look up each product, and build the ShoppingCart - done

        // create new cart, retrieve all cart records
        ShoppingCart cart = new ShoppingCart();
        List<CartItem> cartItemList = this.shoppingCartRepository.findByUserId(userId);

        // check each cart record
        for(CartItem c : cartItemList){
            // get the product detail with the id and create a cart item
            Product p = this.productService.getById(c.getProductId());
            ShoppingCartItem item = new ShoppingCartItem();

            // assign the quantity and add item
            item.setProduct(p);
            item.setQuantity(c.getQuantity());

            cart.add(item);
        }

        // return cart
        return cart;
    }

    // add additional methods here
    // post
    public ShoppingCart addProduct(int userId, int productId){
        return null;
    }

    // put
    public ShoppingCart updateQuantity(int userId, int productId, int quantity){
        return null;
    }

    // delete
    public ShoppingCart clearCart(int userId){
        this.shoppingCartRepository.deleteByUserId(userId);
        return this.getByUserId(userId);
    }
}
