package com.tuespotsolutions.util;

import com.amazonaws.HttpMethod;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.*;
import com.amazonaws.util.IOUtils;
import com.tuespotsolutions.customexception.InvalidFileFormatException;
import jakarta.xml.bind.DatatypeConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.*;
import java.net.URL;
import java.util.Date;

@Component
public class FileUploadS3 {

    @Autowired
    private AmazonS3 amazonS3;

    @Value("${application.bucket.name}")
    private String bucketName;

    public String uploadFileToS3(String file, String s3BucketName)
    {
        try{
            String[] strings = file.split(",");

            String base64Prefix = strings[0].split(";")[0];  // Get only the type before semicolon
            String extension = getFileExtension(base64Prefix);

            if (extension == null) {
                throw new InvalidFileFormatException("Invalid image format. Supported formats: jpeg, jpg, png.");
            }

            byte[] data = DatatypeConverter.parseBase64Binary(strings[1]);
            String modifyFile = "studentProfile" + System.currentTimeMillis() + "." + extension;
            InputStream inputStream = new ByteArrayInputStream(data);

            uploadToS3(inputStream, modifyFile, s3BucketName, extension);
            return modifyFile;
        }
        catch (Exception e)
        {
            e.printStackTrace();
            return null;
        }
    }

    public String uploadResumeToS3(String file, String s3BucketName) throws IOException {
            String[] strings = file.split(",");
     try{
            String base64Prefix = strings[0].split(";")[0];  // Get only the type before semicolon
            String extension = getFileExtensionForResume(base64Prefix);

            if (extension == null) {
                throw new InvalidFileFormatException("Invalid document format. Supported formats: pdf, docx.");
            }

            byte[] data = DatatypeConverter.parseBase64Binary(strings[1]);
            String modifyFile = "candidateResume" + System.currentTimeMillis() + "." + extension;
            InputStream inputStream = new ByteArrayInputStream(data);

            uploadToS3(inputStream, modifyFile, s3BucketName, extension);
            return modifyFile;
        }catch (Exception e)
        {
            e.printStackTrace();
            return null;
        }
    }

    // Helper method for uploading to S3
    private void uploadToS3(InputStream inputStream, String fileName, String bucketName, String extension) throws IOException {
        ObjectMetadata metadata = new ObjectMetadata();
        String contentType = getContentType(extension);
        metadata.setContentType(contentType);

        PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, fileName, inputStream, metadata);
        amazonS3.putObject(putObjectRequest);

        inputStream.close();
    }

    // Get content type based on file extension for both images and documents
    private String getContentType(String extension) {
        return switch (extension) {
            case "jpeg", "jpg" -> "image/jpeg";
            case "png" -> "image/png";
            case "pdf" -> "application/pdf";
            case "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            default -> "application/octet-stream";  // Default to generic type for unrecognized extensions
        };
    }

    // Get file extension for image files
    private String getFileExtension(String base64Prefix) {
        return switch (base64Prefix) {
            case "data:image/jpeg" -> "jpeg";
            case "data:image/png" -> "png";
            case "data:image/jpg" -> "jpg";
            default -> null;  // Invalid image type
        };
    }

    // Get file extension for document files
    private String getFileExtensionForResume(String base64Prefix) {
        return switch (base64Prefix) {
            case "data:application/pdf" -> "pdf";
            case "data:application/vnd.openxmlformats-officedocument.wordprocessingml.document" -> "docx";
            default -> null;  // Invalid document type
        };
    }

    public String downloadFileFromS3(String fileName) {
        try {
            // Set expiration time to 7 days
            Date expiration = new Date();
            long oneDayInMillis = 1L * 24L * 60L * 60L * 1000L;
            expiration.setTime(expiration.getTime() + oneDayInMillis);

            // Create a pre-signed URL request
            GeneratePresignedUrlRequest presignedUrlRequest = new GeneratePresignedUrlRequest(bucketName, fileName)
                    .withMethod(HttpMethod.GET)
                    .withExpiration(expiration);

            // Generate the pre-signed URL
            URL preSignedUrl = amazonS3.generatePresignedUrl(presignedUrlRequest);

            // Return the pre-signed URL as a string
            return preSignedUrl.toString();
        } catch (Exception e) {
            System.err.println("Error generating pre-signed URL: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
}
