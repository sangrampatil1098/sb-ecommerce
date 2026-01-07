package com.ecommerce.project.service;

import com.ecommerce.project.dto.CartDTO;
import com.ecommerce.project.dto.ProductDTO;
import com.ecommerce.project.dto.ProductResponseDTO;
import com.ecommerce.project.exception.CustomExceptions.APIException;
import com.ecommerce.project.exception.CustomExceptions.ResourceNotFoundException;
import com.ecommerce.project.model.Cart;
import com.ecommerce.project.model.Category;
import com.ecommerce.project.model.Product;
import com.ecommerce.project.repository.CartRepository;
import com.ecommerce.project.repository.CategoryRepository;
import com.ecommerce.project.repository.ProductRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService{


    @Autowired
    CategoryRepository categoryRepository;

    @Autowired
    ProductRepository productRepository;

    @Autowired
    ModelMapper modelMapper;

    @Autowired
    FileService fileService;

    @Autowired
    CartRepository cartRepository;

    @Autowired
    CartService cartService;

    @Value("${project.image}")
    String path;

    @Value("${image.base.url}")
    String imageBaseUrl;

    @Autowired
    CloudinaryService cloudinaryService;

    @Override
    public ProductDTO addProduct(ProductDTO productDTO, Long categoryId) {
        Category category = categoryRepository.findById(categoryId).orElseThrow(()->new ResourceNotFoundException("Category","categoryId", categoryId));

        List<Product> products = category.getProducts();
        boolean isProductExist = false;
        for(Product product:products){
            if(product.getProductName().equals(productDTO.getProductName())){
                isProductExist = true;
            }
        }
        if(!isProductExist){
            Product product = modelMapper.map(productDTO, Product.class);
            product.setCategory(category);
            product.setImage("default.png");
            double specialPrice = product.getPrice() - ((product.getDiscount()/100) * product.getPrice());
            product.setSpecialPrice(specialPrice);
            Product savedProduct = productRepository.save(product);
            return modelMapper.map(savedProduct, ProductDTO.class);
        }else{
            throw  new APIException("Product already exists!!!");
        }
    }

    @Override
    public ProductResponseDTO getProucts(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder, String keyword, String category) {

        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageDetails = PageRequest.of(pageNumber, pageSize,sortByAndOrder);
        Specification<Product> spec = Specification.where(null);

        if(keyword != null && !keyword.isEmpty()){
            spec = spec.and((root, query, criteriaBuilder) -> criteriaBuilder.like(criteriaBuilder.lower(root.get("productName")), "%" + keyword.toLowerCase() + "%"));
        }

        if (category != null && !category.isEmpty()) {
            spec = spec.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("category").get("categoryName")), "%" + category.toLowerCase() + "%")
            );
        }

        Page<Product> productsPage = productRepository.findAll(spec, pageDetails);
        List<Product> products = productsPage.getContent();
        List<ProductDTO> productDTOS = products.stream().map(product -> {
            ProductDTO productDTO = modelMapper.map(product, ProductDTO.class);
//            productDTO.setImage(constructImageUrl(product.getImage()));
            return  productDTO;
        }).collect(Collectors.toList());
        ProductResponseDTO productResponseDTO = new ProductResponseDTO();
        productResponseDTO.setContent(productDTOS);
        productResponseDTO.setPageNumber(productsPage.getNumber());
        productResponseDTO.setPageSize(productsPage.getSize());
        productResponseDTO.setTotalElements(productsPage.getTotalElements());
        productResponseDTO.setTotalPages(productsPage.getTotalPages());
        productResponseDTO.setLastPage(productsPage.isLast());

        return  productResponseDTO;
    }

    @Override
    public ProductResponseDTO getProductsByCategory(Long categoryId, Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {

        Category category = categoryRepository.findById(categoryId).orElseThrow(()-> new ResourceNotFoundException("Category" , "categoryId", categoryId));

        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageDetails = PageRequest.of(pageNumber, pageSize,sortByAndOrder);

        Page<Product> productsPage = productRepository.findByCategoryOrderByPriceAsc(category,pageDetails);
        List<Product> products = productsPage.getContent();

        List<ProductDTO> productDTOS = products.stream().map(product -> modelMapper.map(product, ProductDTO.class)).collect(Collectors.toList());
        ProductResponseDTO productResponseDTO = new ProductResponseDTO();
        productResponseDTO.setContent(productDTOS);
        productResponseDTO.setPageNumber(productsPage.getNumber());
        productResponseDTO.setPageSize(productsPage.getSize());
        productResponseDTO.setTotalElements(productsPage.getTotalElements());
        productResponseDTO.setTotalPages(productsPage.getTotalPages());
        productResponseDTO.setLastPage(productsPage.isLast());
        return productResponseDTO;
    }

    @Override
    public ProductResponseDTO searchProductByKeyword(String keyword, Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {

        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageDetails = PageRequest.of(pageNumber, pageSize,sortByAndOrder);

        Page<Product> productsPage = productRepository.findByProductNameLikeIgnoreCase("%" + keyword + "%",pageDetails);
        List<Product> products = productsPage.getContent();

        List<ProductDTO> productDTOS = products.stream().map(product -> modelMapper.map(product, ProductDTO.class)).toList();
        ProductResponseDTO productResponseDTO = new ProductResponseDTO();
        productResponseDTO.setContent(productDTOS);
        productResponseDTO.setPageNumber(productsPage.getNumber());
        productResponseDTO.setPageSize(productsPage.getSize());
        productResponseDTO.setTotalElements(productsPage.getTotalElements());
        productResponseDTO.setTotalPages(productsPage.getTotalPages());
        productResponseDTO.setLastPage(productsPage.isLast());

        return productResponseDTO;
    }

    @Override
    public ProductDTO updateProduct(ProductDTO productDTO, Long productId) {
        Product productFromDB = productRepository.findById(productId).orElseThrow(() -> new ResourceNotFoundException("Product", "productId",productId));

        Product product = modelMapper.map(productDTO,Product.class);

        productFromDB.setProductName(product.getProductName());
        productFromDB.setPrice(product.getPrice());
        productFromDB.setQuantity(product.getQuantity());
        productFromDB.setDiscount(product.getDiscount());
        productFromDB.setDescription(product.getDescription());
        double specialPrice = product.getPrice() - ((product.getDiscount()/100) * product.getPrice());
        productFromDB.setSpecialPrice(specialPrice);
        productRepository.save(productFromDB);

        List<Cart> carts = cartRepository.findCartByProductId(productId);

        List<CartDTO> cartDTOS = carts.stream().map(cart ->{
            CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);
            List<ProductDTO> productDTOS =cart.getCartItems().stream().map(cartItem -> modelMapper.map(cartItem.getProduct(), ProductDTO.class)).collect(Collectors.toList());
            cartDTO.setProductDTOS(productDTOS);
            return  cartDTO;
        }).collect(Collectors.toList());

        carts.forEach(cart -> cartService.updateProduct(cart.getCardId(), productId));

        return modelMapper.map(productFromDB, ProductDTO.class);

    }

    @Override
    public ProductDTO deleteProduct(Long productId) {
        Product product = productRepository.findById(productId).orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));

        List<Cart> carts = cartRepository.findCartByProductId(productId);
        carts.forEach(cart -> cartService.deleteProductFromCart(cart.getCardId(), productId));

        productRepository.delete(product);

        ProductDTO productDTO = modelMapper.map(product, ProductDTO.class);
        return productDTO;
    }

    @Override
    public ProductDTO updateImage(Long productId, MultipartFile file) throws IOException {
        Product productFromDB = productRepository.findById(productId).orElseThrow(()-> new ResourceNotFoundException("Product", "productId", productId));

        String fileName = cloudinaryService.uploadImage(file);

        productFromDB.setImage(fileName);

        productRepository.save(productFromDB);

        return  modelMapper.map(productFromDB, ProductDTO.class);
    }

    public String constructImageUrl(String imageName){
        return  imageBaseUrl.endsWith("/") ? imageBaseUrl + imageName : imageBaseUrl + "/" + imageName;
    }
}
