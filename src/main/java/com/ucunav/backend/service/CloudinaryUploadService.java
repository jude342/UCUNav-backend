package com.ucunav.backend.service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class CloudinaryUploadService {
    private static final long MAX_BYTES = 5L * 1024 * 1024;
    private final JsonMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();

    public CloudinaryUploadService(JsonMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose an image to upload.");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Image must be 5 MB or smaller.");
        }
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Could not read the uploaded image.");
        }
        String contentType = imageType(bytes);
        if (contentType == null) {
            throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Only JPG, PNG, and WebP images are supported.");
        }

        String cloudinaryUrl = System.getProperty("CLOUDINARY_URL");
        if (cloudinaryUrl == null || cloudinaryUrl.isBlank()) cloudinaryUrl = System.getenv("CLOUDINARY_URL");
        if (cloudinaryUrl == null || cloudinaryUrl.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Image uploads are not configured. Paste an image URL instead.");
        }

        try {
            URI config = URI.create(cloudinaryUrl.trim());
            if (!"cloudinary".equalsIgnoreCase(config.getScheme()) || config.getHost() == null || config.getUserInfo() == null) {
                throw new IllegalArgumentException("Invalid Cloudinary URL format");
            }
            String[] credentials = config.getUserInfo().split(":", 2);
            if (credentials.length != 2 || credentials[0].isBlank() || credentials[1].isBlank()) {
                throw new IllegalArgumentException("Cloudinary API credentials are missing");
            }
            String cloudName = config.getHost();
            String apiKey = credentials[0];
            String apiSecret = credentials[1];
            String timestamp = Long.toString(Instant.now().getEpochSecond());
            String signature = sha1("timestamp=" + timestamp + apiSecret);
            String boundary = "UCUNav" + UUID.randomUUID().toString().replace("-", "");
            byte[] body = multipart(boundary, timestamp, apiKey, signature, contentType, bytes);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.cloudinary.com/v1_1/" + cloudName + "/image/upload"))
                    .timeout(Duration.ofSeconds(30))
                    .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                    .POST(HttpRequest.BodyPublishers.ofByteArray(body))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            JsonNode result = objectMapper.readTree(response.body());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Cloudinary rejected the image upload.");
            }
            String url = result.path("secure_url").asText("");
            if (url.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Cloudinary did not return an image URL.");
            return url;
        } catch (ResponseStatusException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Image upload failed. Check the Cloudinary configuration and try again.");
        }
    }

    private byte[] multipart(String boundary, String timestamp, String apiKey, String signature,
                              String contentType, byte[] fileBytes) throws Exception {
        ByteArrayOutputStream body = new ByteArrayOutputStream(fileBytes.length + 1024);
        writeField(body, boundary, "timestamp", timestamp);
        writeField(body, boundary, "api_key", apiKey);
        writeField(body, boundary, "signature", signature);
        String filename = contentType.equals("image/png") ? "upload.png" : contentType.equals("image/webp") ? "upload.webp" : "upload.jpg";
        body.write(("--" + boundary + "\r\nContent-Disposition: form-data; name=\"file\"; filename=\"" + filename + "\"\r\n" +
                "Content-Type: " + contentType + "\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        body.write(fileBytes);
        body.write(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
        return body.toByteArray();
    }

    private void writeField(ByteArrayOutputStream body, String boundary, String name, String value) throws Exception {
        body.write(("--" + boundary + "\r\nContent-Disposition: form-data; name=\"" + name + "\"\r\n\r\n" + value + "\r\n")
                .getBytes(StandardCharsets.UTF_8));
    }

    private String imageType(byte[] bytes) {
        if (bytes.length >= 8 && (bytes[0] & 0xff) == 0x89 && bytes[1] == 0x50 && bytes[2] == 0x4e && bytes[3] == 0x47) return "image/png";
        if (bytes.length >= 3 && (bytes[0] & 0xff) == 0xff && (bytes[1] & 0xff) == 0xd8 && (bytes[2] & 0xff) == 0xff) return "image/jpeg";
        if (bytes.length >= 12 && bytes[0] == 'R' && bytes[1] == 'I' && bytes[2] == 'F' && bytes[3] == 'F'
                && bytes[8] == 'W' && bytes[9] == 'E' && bytes[10] == 'B' && bytes[11] == 'P') return "image/webp";
        return null;
    }

    private String sha1(String value) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-1").digest(value.getBytes(StandardCharsets.UTF_8)));
    }
}
