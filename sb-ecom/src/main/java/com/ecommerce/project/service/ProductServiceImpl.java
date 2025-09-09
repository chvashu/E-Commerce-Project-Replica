package com.ecommerce.project.service;

import com.ecommerce.project.exceptions.APIException;
import com.ecommerce.project.exceptions.ResourceNotFoundException;
import com.ecommerce.project.model.Category;
import com.ecommerce.project.model.Product;
import com.ecommerce.project.payload.ProductDTO;
import com.ecommerce.project.payload.ProductResponse;
import com.ecommerce.project.repositories.CategoryRepository;
import com.ecommerce.project.repositories.ProductRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class ProductServiceImpl implements ProductService{
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private FileService fileService;

    @Value("${project.image}")  // this is the way to access the value from application.properties file.
    private String path;  // we have defined project.image in application.properties and that value will be accessed by path here.


    @Override
    public ProductDTO addProduct(Long categoryId, ProductDTO productDTO) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "categotyId", categoryId));

        boolean isProductNotPresent = true;
       // validation check if product is already present or not.
        List<Product> products = category.getProducts();

        for (Product value : products) {
            if (value.getProductName().equalsIgnoreCase(productDTO.getProductName())) {

                isProductNotPresent = false;
                break;
            }
        }

        if(isProductNotPresent) {

            Product product = modelMapper.map(productDTO, Product.class);

            product.setImage("default.png");
            product.setCategory(category);
            double specialPrice = product.getPrice() - (product.getDiscount() * 0.01 * product.getPrice());   // SP = (discount%/100) * actualprice
            product.setSpecialPrice(specialPrice);
            Product savedProduct = productRepository.save(product);

            return modelMapper.map(savedProduct, ProductDTO.class);
        }
        else {
            throw new APIException("Product already exist!!!");
        }
    }

    @Override
    public ProductResponse getAllProducts(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {

        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc") // Sorting
                ? Sort.by(sortBy).ascending()
                :Sort.by(sortBy).descending();

        Pageable pageDetails = PageRequest.of(pageNumber,pageSize,sortByAndOrder); // accessing products in pages
        Page<Product> pageProducts = productRepository.findAll(pageDetails);

        List<Product> products =pageProducts.getContent();
        List<ProductDTO> productDTOS = products.stream()
                .map(product -> modelMapper.map(product, ProductDTO.class))
                .toList();   // we are creating the stream of product and mapping each product to product Dto by model mapper.

        // we have done this to transform list of product to list of product dto first and then finally changing it to product response which is return type.

        if(products.isEmpty()){
            throw new APIException("No Products Exist");
        }

        ProductResponse productResponse = new ProductResponse();
        productResponse.setContent(productDTOS);  // setting the list of product in reponse
        //setting pagination properties in response
        productResponse.setPageNumber(pageProducts.getNumber());
        productResponse.setPageSize(pageProducts.getSize());
        productResponse.setTotalElements(pageProducts.getTotalElements());
        productResponse.setTotalPages(pageProducts.getTotalPages());
        productResponse.setLastPage(pageProducts.isLast());

        return productResponse;
    }

    @Override
    public ProductResponse searchByCategory(Long categoryId, Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "categotyId", categoryId));

        //there is no inbuilt function like findByCategoryOrderByPriceAsc in JPA but we are using it. So we just only need to define it
        // in ProductRepository interface and from there JPA will pick it up going to its name. Same way we are doing for category repository for one of the method.
   //     List<Product> products =  productRepository.findByCategoryOrderByPriceAsc(category);

        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc") // Sorting
                ? Sort.by(sortBy).ascending()
                :Sort.by(sortBy).descending();

        Pageable pageDetails = PageRequest.of(pageNumber,pageSize,sortByAndOrder); // accessing products in pages
        Page<Product> pageProducts =  productRepository.findByCategoryOrderByPriceAsc(category, pageDetails);

        List<Product> products =pageProducts.getContent();

        List<ProductDTO> productDTOS = products.stream()
                .map(product -> modelMapper.map(product, ProductDTO.class))
                .toList();

        if(products.isEmpty()){
            throw new APIException("No products exist with this categoryId: " + categoryId);
        }

        ProductResponse productResponse = new ProductResponse();
        productResponse.setContent(productDTOS);
        //setting pagination properties in response
        productResponse.setPageNumber(pageProducts.getNumber());
        productResponse.setPageSize(pageProducts.getSize());
        productResponse.setTotalElements(pageProducts.getTotalElements());
        productResponse.setTotalPages(pageProducts.getTotalPages());
        productResponse.setLastPage(pageProducts.isLast());

        return productResponse;
    }

    @Override
    public ProductResponse searchProductByKeyword(String keyword, Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {

        //there is no inbuilt function like findByProductNameLikeIgnoreCase in JPA but we are using it. So we just only need to define it
        // in ProductRepository interface and from there JPA will pick it up going to its name.
        //Important thing is we can only provide the element which are define in product in newly created function
    //    List<Product> products =  productRepository.findByProductNameLikeIgnoreCase("%" + keyword + "%");

        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc") // Sorting
                ? Sort.by(sortBy).ascending()
                :Sort.by(sortBy).descending();

        Pageable pageDetails = PageRequest.of(pageNumber,pageSize,sortByAndOrder); // accessing products in pages
        Page<Product> pageProducts = (Page<Product>) productRepository.findByProductNameLikeIgnoreCase("%" + keyword + "%", pageDetails);

        List<Product> products =pageProducts.getContent();

        List<ProductDTO> productDTOS = products.stream()
                .map(product -> modelMapper.map(product, ProductDTO.class))
                .toList();

        if(products.isEmpty()){
            throw new APIException("Products not found with keyword: " + keyword);
        }


        ProductResponse productResponse = new ProductResponse();
        productResponse.setContent(productDTOS);
        //setting pagination properties in response
        productResponse.setPageNumber(pageProducts.getNumber());
        productResponse.setPageSize(pageProducts.getSize());
        productResponse.setTotalElements(pageProducts.getTotalElements());
        productResponse.setTotalPages(pageProducts.getTotalPages());
        productResponse.setLastPage(pageProducts.isLast());

        return productResponse;
    }

    @Override
    public ProductDTO updateProduct(Long productId, ProductDTO productDTO) {
        // get the product from DB
        Product productFromDB = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "productId",productId));

        Product product = modelMapper.map(productDTO, Product.class);

        //Update the product info with the one in request body
        productFromDB.setProductName(product.getProductName());
        productFromDB.setDescription(product.getDescription());
        productFromDB.setQuantity(product.getQuantity());
        productFromDB.setDiscount(product.getDiscount());
        productFromDB.setPrice(product.getPrice());
        productFromDB.setSpecialPrice(product.getSpecialPrice());

        //Save to database
        Product savedProduct = productRepository.save(productFromDB);

        return  modelMapper.map(savedProduct, ProductDTO.class);




    }

    @Override
    public ProductDTO deleteProduct(Long productId) {
        Product deletedProduct = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("product", "productId", productId));

        productRepository.delete(deletedProduct);


        return modelMapper.map(deletedProduct, ProductDTO.class);
    }

    @Override
    public ProductDTO updateProductImage(Long productId, MultipartFile image) throws IOException {
        //Get the  product from DB
        Product productFromDB = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "product", productId));
        //Upload image to server
        // Get the file name of uploaded image
        String fileName = fileService.uploadImage(path, image);

        //Updating the new file name to the product
        productFromDB.setImage(fileName);

        //Save updated Product
        Product updatedProduct = productRepository.save(productFromDB);

        // Return Dto after mapping product to Dto.
        return modelMapper.map(updatedProduct, ProductDTO.class);
    }


}
