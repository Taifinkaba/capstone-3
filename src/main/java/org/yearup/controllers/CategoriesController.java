package org.yearup.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Category;
import org.yearup.models.Product;
import org.yearup.service.CategoryService;
import org.yearup.service.ProductService;

import java.util.List;

// add the annotations to make this a REST controller - done
// add the annotation to make this controller the endpoint for the following url - done
    // http://localhost:8080/categories
// add annotation to allow cross site origin requests - done
@RestController
@RequestMapping("/categories")
@CrossOrigin

public class CategoriesController
{
    private CategoryService categoryService;
    private ProductService productService;

    // create an Autowired constructor to inject the categoryService and productService - done
    @Autowired
    public CategoriesController(CategoryService categoryService, ProductService productService){
        this.categoryService = categoryService;
        this.productService = productService;
    }

    // add the appropriate annotation for a get action - done
    @GetMapping
    public List<Category> getAll()
    {
        // find and return all categories - done
        return categoryService.getAllCategories();
    }

    // add the appropriate annotation for a get action - done
    @GetMapping("/{id}")
    public Category getById(@PathVariable int id)
    {
        // get the category by id - done
        Category get = this.categoryService.getById(id);

        // incase it doesnt exist
        if(get == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);

        return get;
    }

    // the url to return all products in category 1 would look like this - done
    // https://localhost:8080/categories/1/products
    @GetMapping("{categoryId}/products")
    public List<Product> getProductsById(@PathVariable int categoryId)
    {
        // get a list of product by categoryId - done
        return productService.listByCategoryId(categoryId);
    }

    // add annotation to call this method for a POST action - done
    // add annotation to ensure that only an ADMIN can call this function - done
    @PostMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Category> addCategory(@RequestBody Category category)
    {
        // insert the category and return it with status 201 Created
        Category post = this.categoryService.create(category);
        return ResponseEntity.status(HttpStatus.CREATED).body(post);
    }

    // add annotation to call this method for a PUT (update) action - the url path must include the categoryId - done
    // add annotation to ensure that only an ADMIN can call this function - done
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public Category updateCategory(@PathVariable int id, @RequestBody Category category)
    {
        // update the category by id and return the updated category (200 OK) - done
        Category put = this.categoryService.update(id, category);

        // incase there is nothing to update
        if(put == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return put;
    }


    // add annotation to call this method for a DELETE action - the url path must include the categoryId - done
    // add annotation to ensure that only an ADMIN can call this function - done
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteCategory(@PathVariable int id)
    {
        // delete the category by id and return status 204 No Content
        Category del = this.categoryService.getById(id);
        // incase it doesnt exist
        if(del == null) return ResponseEntity.notFound().build();
        this.categoryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
