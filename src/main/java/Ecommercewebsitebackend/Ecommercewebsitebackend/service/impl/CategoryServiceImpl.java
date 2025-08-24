package Ecommercewebsitebackend.Ecommercewebsitebackend.service.impl;

// Entity representing the Category table
import Ecommercewebsitebackend.Ecommercewebsitebackend.entity.CategoryEntity;

// DTOs for handling category input and output
import Ecommercewebsitebackend.Ecommercewebsitebackend.io.CategoryRequest;
import Ecommercewebsitebackend.Ecommercewebsitebackend.io.CategoryResponse;

// Repositories to interact with database
import Ecommercewebsitebackend.Ecommercewebsitebackend.repository.CategoryRepository;
import Ecommercewebsitebackend.Ecommercewebsitebackend.repository.ItemRepository;

// Service interface for Category
import Ecommercewebsitebackend.Ecommercewebsitebackend.service.CategoryService;

// Lombok annotation to generate constructor for final fields
import lombok.RequiredArgsConstructor;

// Marks this as a Spring-managed service
import org.springframework.stereotype.Service;

// For extracting file name extensions
import org.springframework.util.StringUtils;

// For handling uploaded files
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*; // For file system operations
import java.util.*;     // For UUID and List
import java.util.stream.Collectors; // For converting entities to responses

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    // Inject the category and item repositories
    private final CategoryRepository categoryRepository;
    private final ItemRepository itemRepository;

    // Method to add a new category with an uploaded image
    public CategoryResponse add(CategoryRequest request, MultipartFile file) throws IOException {
        // Generate a unique filename using UUID and preserve the original extension
        String fileName = UUID.randomUUID().toString() + "." + StringUtils.getFilenameExtension(file.getOriginalFilename());

        // Define the folder where files will be saved: /uploads
        Path uploadPath = Paths.get("uploads").toAbsolutePath().normalize();

        // Create the uploads folder if it doesn't exist
        Files.createDirectories(uploadPath);

        // Resolve the full path for the new file
        Path targetLocation = uploadPath.resolve(fileName);

        // Save the uploaded file to disk
        Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

        // Create a public URL (you must configure this mapping in Spring WebConfig)
        String imgUrl = "http://localhost:8080/uploads/" + fileName;

        // Convert request DTO to entity
        CategoryEntity newCategory = convertToEntity(request);
        newCategory.setImgUrl(imgUrl); // Set the uploaded image URL

        // Save the new category to the database
        newCategory = categoryRepository.save(newCategory);

        // Convert and return response DTO
        return convertToResponse(newCategory);
    }

    // Method to read all categories from DB and return them as response DTOs
    @Override
    public List<CategoryResponse> read() {
        return categoryRepository.findAll() // Get all CategoryEntity objects
                .stream()
                .map(this::convertToResponse) // Convert each to CategoryResponse
                .collect(Collectors.toList());
    }

    // Method to delete a category by its categoryId
    @Override
    public void delete(String categoryId) {
        // Look up the category by business ID (not DB id)
        CategoryEntity existingCategory = categoryRepository.findByCategoryId(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found: " + categoryId));

        // Extract file name from image URL
        String imgUrl = existingCategory.getImgUrl();
        String fileName = imgUrl.substring(imgUrl.lastIndexOf("/") + 1);

        // Define the path to the uploads folder
        Path uploadPath = Paths.get("uploads").toAbsolutePath().normalize();
        Path filePath = uploadPath.resolve(fileName);

        // Attempt to delete the file from disk
        try {
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            e.printStackTrace(); // Log error if file deletion fails
        }

        // Delete the category from the database
        categoryRepository.delete(existingCategory);
    }

    // Convert CategoryEntity to CategoryResponse DTO
    private CategoryResponse convertToResponse(CategoryEntity newCategory) {
        // Count items under this category
        Integer itemsCount = itemRepository.countByCategoryId(newCategory.getId());

        // Build and return the response object
        return CategoryResponse.builder()
                .categoryId(newCategory.getCategoryId())
                .name(newCategory.getName())
                .description(newCategory.getDescription())
                .bgColor(newCategory.getBgColor())
                .imgUrl(newCategory.getImgUrl())
                .createdAt(newCategory.getCreatedAt())
                .updatedAt(newCategory.getUpdatedAt())
                .items(itemsCount)
                .build();
    }

    // Convert CategoryRequest DTO to CategoryEntity (for saving to DB)
    private CategoryEntity convertToEntity(CategoryRequest request) {
        return CategoryEntity.builder()
                .categoryId(UUID.randomUUID().toString()) // Business ID
                .name(request.getName())
                .description(request.getDescription())
                .bgColor(request.getBgColor())
                .build();
    }
}
