package Ecommercewebsitebackend.Ecommercewebsitebackend.service.impl;

// Import necessary entity, request/response DTOs, repositories and services
import Ecommercewebsitebackend.Ecommercewebsitebackend.entity.CategoryEntity;
import Ecommercewebsitebackend.Ecommercewebsitebackend.entity.ItemEntity;
import Ecommercewebsitebackend.Ecommercewebsitebackend.io.ItemRequest;
import Ecommercewebsitebackend.Ecommercewebsitebackend.io.ItemResponse;
import Ecommercewebsitebackend.Ecommercewebsitebackend.repository.CategoryRepository;
import Ecommercewebsitebackend.Ecommercewebsitebackend.repository.ItemRepository;
import Ecommercewebsitebackend.Ecommercewebsitebackend.service.FileUploadService;
import Ecommercewebsitebackend.Ecommercewebsitebackend.service.ItemService;

// Spring and Java utility classes
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service // Marks this class as a Spring-managed service
@RequiredArgsConstructor // Generates constructor for final fields
public class ItemServiceImpl implements ItemService {

    // Injected dependencies
    private final FileUploadService fileUploadService;
    private final CategoryRepository categoryRepository;
    private final ItemRepository itemRepository;

    // ==================== ADD ITEM ====================
    @Override
    public ItemResponse add(ItemRequest request, MultipartFile file) throws IOException {
        // -- FILE UPLOAD --
        // Generate a unique file name with extension
        String fileName = UUID.randomUUID().toString() + "." +
                StringUtils.getFilenameExtension(file.getOriginalFilename());

        // Create uploads directory if not exists
        Path uploadPath = Paths.get("uploads").toAbsolutePath().normalize();
        Files.createDirectories(uploadPath);

        // Define the target location for the uploaded file
        Path targetLocation = uploadPath.resolve(fileName);

        // Save the file to the server
        Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

        // Construct the image URL (assumes static resource mapping for `/uploads/**`)
        String imgUrl = "http://localhost:8080/api/v1.0/uploads/" + fileName;

        // Convert request DTO to ItemEntity
        ItemEntity newItem = convertToEntity(request);

        // Fetch associated category using business categoryId
        CategoryEntity existingCategory = categoryRepository.findByCategoryId(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found: " + request.getCategoryId()));

        // Associate category and image URL with the item
        newItem.setCategory(existingCategory);
        newItem.setImgUrl(imgUrl);

        // Save item to the database
        newItem = itemRepository.save(newItem);

        // Convert entity to response DTO and return
        return convertToResponse(newItem);
    }

    // ============= CONVERT ENTITY TO RESPONSE DTO =============
    private ItemResponse convertToResponse(ItemEntity newItem) {
        return ItemResponse.builder()
                .itemId(newItem.getItemId())
                .name(newItem.getName())
                .description(newItem.getDescription())
                .price(newItem.getPrice())
                .imgUrl(newItem.getImgUrl())
                .categoryName(newItem.getCategory().getName())
                .categoryId(newItem.getCategory().getCategoryId())
                .createdAt(newItem.getCreatedAt())
                .updatedAt(newItem.getUpdatedAt())
                .build();
    }

    // ============= CONVERT REQUEST DTO TO ENTITY =============
    private ItemEntity convertToEntity(ItemRequest request) {
        return ItemEntity.builder()
                .itemId(UUID.randomUUID().toString()) // Generate a business ID
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .build();
    }

    // ==================== FETCH ALL ITEMS ====================
    @Override
    public List<ItemResponse> fetchItems() {
        return itemRepository.findAll() // Fetch all item entities
                .stream()
                .map(this::convertToResponse) // Convert each to response
                .collect(Collectors.toList());
    }

    // ==================== DELETE ITEM ====================
    @Override
    public void deleteItem(String itemId) {
        // Look up item by business ID
        ItemEntity existingItem = itemRepository.findByItemId(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found: " + itemId));

        // -- DELETE FILE FROM DISK --
        // Get image URL from item
        String imgUrl = existingItem.getImgUrl();

        // Extract the file name from the URL
        String fileName = imgUrl.substring(imgUrl.lastIndexOf("/") + 1);

        // Resolve the path to the file
        Path uploadPath = Paths.get("uploads").toAbsolutePath().normalize();
        Path filePath = uploadPath.resolve(fileName);

        try {
            // Delete the image file
            Files.deleteIfExists(filePath);

            // Delete the item from DB
            itemRepository.delete(existingItem);

        } catch (IOException e) {
            // Log the error and throw HTTP 500
            e.printStackTrace();
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to delete the image");
        }
    }
}
