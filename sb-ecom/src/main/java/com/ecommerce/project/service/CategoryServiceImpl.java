package com.ecommerce.project.service;

import com.ecommerce.project.exceptions.APIException;
import com.ecommerce.project.exceptions.ResourceNotFoundException;
import com.ecommerce.project.model.Category;
import com.ecommerce.project.payload.CategoryDTO;
import com.ecommerce.project.payload.CategoryResponse;
import com.ecommerce.project.repositories.CategoryRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.Banner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

// This is the class where we have all the logic for implementation.
@Service
public class CategoryServiceImpl  implements CategoryService{ // @Service annotation will tell that at runtime SB has to create the objct of this class. It is a bean.

  //  private List<Category> categories = new ArrayList<>();
  //  private Long nextId = 1L;  // id generating for categories as we dont want to that user provide us the Id everytime.

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public CategoryResponse getAllCategories(Integer pageNumber, Integer pageSize , String sortBy, String sortOrder) {

        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc")? Sort.by(sortBy).ascending(): Sort.by(sortBy).descending();

        Pageable pageDetails = PageRequest.of(pageNumber,pageSize,sortByAndOrder);
        Page<Category> categoryPage = categoryRepository.findAll(pageDetails);
        List<Category> categories = categoryPage.getContent();
        if(categories.isEmpty()){
            throw new APIException("No caategory created till now");
        }

        List<CategoryDTO> categoryDTOS = categories.stream()
                .map(category -> modelMapper.map(category, CategoryDTO.class))
                .toList();

        CategoryResponse categoryResponse = new CategoryResponse();
        categoryResponse.setContent(categoryDTOS);
        categoryResponse.setPageNumber(categoryPage.getNumber());
        categoryResponse.setPageSize(categoryPage.getSize());
        categoryResponse.setTotalElements(categoryPage.getTotalElements());
        categoryResponse.setTotalPages(categoryPage.getTotalPages());
        categoryResponse.setLastPage(categoryPage.isLast());

        return categoryResponse;
    }

    @Override
    public CategoryDTO createCategory(CategoryDTO categoryDTO) {
        Category category = modelMapper.map(categoryDTO, Category.class);

        // there is no inbuilt function like findByCategoryName in JPA but we are using it. So we just only need to define it
        // in CategoryRepository interface and from there JPA will pick it up going to its name.
        Category categoryFromDB = categoryRepository.findByCategoryName(category.getCategoryName());

        if(categoryFromDB != null){
            throw new APIException("Category with the name " + category.getCategoryName() + " already exists");
        }
        Category savedCategory = categoryRepository.save(category);

        return modelMapper.map(savedCategory, CategoryDTO.class);

    }

    @Override
    public CategoryDTO deleteCategory(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "category" , categoryId));

        categoryRepository.delete(category);

        return modelMapper.map(category, CategoryDTO.class);
       // return "Category with categoryId: " + categoryId + "  deleted successfully !!";




   ///////////////////////////////////////////////////////////////////////////////////////// Old implemenation
//        List<Category> categories = categoryRepository.findAll();
//
//        Category category = categories.stream()       // categories list converted to stream
//               .filter(c -> c.getCategoryId().equals(categoryId))  // filter applied --> for every category checking the category id
//               .findFirst()        // if it matches then taking the first match.
//               .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Resource not found")); // if not found then directly throw exception
//
//        categoryRepository.delete(category);
//        return "Category with categoryId: " + categoryId + "  deleted successfully !!";
    }

    @Override
    public CategoryDTO updateCategory(CategoryDTO categoryDTO, Long categoryId) {
        Category category = modelMapper.map(categoryDTO, Category.class);

        Category savedCategory = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "category" , categoryId));

        category.setCategoryId(categoryId);
        savedCategory = categoryRepository.save(category);
        return modelMapper.map(savedCategory,CategoryDTO.class);



        ///////////////////////////////////////////////////////////////////////////////////////////////////
//        List<Category> categories = categoryRepository.findAll();
//
//       Optional<Category>  optionalCategory = categories.stream()    // optional will contain the category.....google about Optional
//                .filter(c -> c.getCategoryId().equals(categoryId))
//                .findFirst();
//       if(optionalCategory.isPresent()){
//           Category existingCategory = optionalCategory.get();
//           existingCategory.setCategoryName(category.getCategoryName());
//           Category savedCategory = categoryRepository.save(existingCategory);
//           return savedCategory;

//       }// we can also implement this similarly like delete, but new way to learn(using optional)
//       else {
//           throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found");
//       }

    }

}
