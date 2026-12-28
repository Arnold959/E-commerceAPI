package org.yearup.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Category;
import org.yearup.repository.CategoryRepository;
import org.yearup.repository.ProductRepository;

import java.util.List;

@Service
public class CategoryService
{
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository)
    {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    public List<Category> getAllCategories()
    {
        // get all categories
        return categoryRepository.findAll();
    }

    public Category getById(int categoryId)
    {
        // get category by id
        return categoryRepository.findById(categoryId)
                .orElseThrow(() ->new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Category not found"));

    }

    public Category create(Category category)
    {
        // create a new category
        //Allow MySQL to generate the category ID
        validateName(category);
        category.setCategoryId(0);
        return categoryRepository.save(category);
    }

    public Category update(int categoryId, Category category)
    {
        // update category and return the updated category
        Category existing = getById(categoryId);
        //Update its details
        existing.setName(category.getName());
        existing.setDescription(category.getDescription());
        //Save the updated category
        return categoryRepository.save(existing);
    }

    public void delete(int categoryId)
    {
        // delete category
        getById(categoryId);
        //Do not delete a category that has products
        if (productRepository.existsByCategoryId(categoryId)){
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Category contains products");
        }
        categoryRepository.deleteById(categoryId);
    }
    //Reusable Validation Method.
    private void validateName(Category category){
        if (category.getName() == null || category.getName().isBlank()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category name is required");
        }
    }
}
