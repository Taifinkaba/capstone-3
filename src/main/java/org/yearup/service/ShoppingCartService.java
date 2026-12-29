package org.yearup.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;

import java.util.ArrayList;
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
        Product p = this.productService.getById(productId);

        if(p == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);

        CartItem item = this.shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        if(item == null){
            // create item
            item = new CartItem();

            // assign ID
            item.setUserId(userId);
            item.setProductId(productId);

            // set quantity
            item.setQuantity(1);
        } else {
            // increase quantity if it exist
            item.setQuantity(item.getQuantity()+1);
        }

        // save item to db
        this.shoppingCartRepository.save(item);

        // return updated cart
        return this.getByUserId(userId);
    }

    // put
    public ShoppingCart updateQuantity(int userId, int productId, int quantity){
        CartItem item = this.shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        // validation check
        if(quantity <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        if(item == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);

        // update quantity
        item.setQuantity(quantity);

        // save item
        this.shoppingCartRepository.save(item);

        // return updated cart
        return this.getByUserId(userId);
    }

    // delete
    public ShoppingCart clearCart(int userId){
        // get items from that ID
        ArrayList<CartItem> cartItemList = new ArrayList<>(this.shoppingCartRepository.findByUserId(userId));

        // delete item from that list from db
        this.shoppingCartRepository.deleteAll(cartItemList);

        // return empty cart with ID
        return this.getByUserId(userId);
    }
}
