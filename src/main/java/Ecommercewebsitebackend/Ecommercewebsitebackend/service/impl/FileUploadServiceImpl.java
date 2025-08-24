package Ecommercewebsitebackend.Ecommercewebsitebackend.service.impl;

// Import your custom service interface
import Ecommercewebsitebackend.Ecommercewebsitebackend.service.FileUploadService;

// Lombok annotation to create constructor for final fields
import lombok.RequiredArgsConstructor;

// Spring annotations and tools
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

// AWS SDK for S3 operations
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;

import java.io.IOException;
import java.util.UUID;

@Service // Marks this class as a Spring service bean
@RequiredArgsConstructor // Automatically injects final fields via constructor
public class FileUploadServiceImpl implements FileUploadService {

    // Inject bucket name from application.properties
    @Value("${aws.bucket.name}")
    private String bucketName;

    // AWS S3 client for making S3 API calls
    private final S3Client s3Client;

    // ====================== Upload File ===========================
    @Override
    public String uploadFile(MultipartFile file) {
        // Extract file extension (e.g., "jpg", "png", etc.)
        String filenameExtension = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf(".") + 1);

        // Generate unique file name using UUID + extension
        String key = UUID.randomUUID().toString() + "." + filenameExtension;

        try {
            // Build the PUT request to upload the file to S3
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)             // S3 bucket name
                    .key(key)                       // Unique key (file name in S3)
                    .acl("public-read")             // Make the file publicly readable
                    .contentType(file.getContentType()) // Set correct MIME type
                    .build();

            // Upload the file using S3Client
            PutObjectResponse response = s3Client.putObject(
                    putObjectRequest,
                    RequestBody.fromBytes(file.getBytes()) // Convert MultipartFile to byte[]
            );

            // Check if upload succeeded and return public S3 URL
            if (response.sdkHttpResponse().isSuccessful()) {
                return "https://" + bucketName + ".s3.amazonaws.com/" + key;
            } else {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "An error occurred while uploading the image");
            }

        } catch (IOException e) {
            // Handle file read error
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "An error occurred while uploading the file");
        }
    }

    // ====================== Delete File ===========================
    @Override
    public boolean deleteFile(String imgUrl) {
        // Extract file name (key) from the full image URL
        String filename = imgUrl.substring(imgUrl.lastIndexOf("/") + 1);

        // Build DELETE request for the S3 object
        DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                .bucket(bucketName)
                .key(filename)
                .build();

        // Execute the delete request
        s3Client.deleteObject(deleteObjectRequest);

        // Always returns true — you could enhance it to check status if needed
        return true;
    }
}
