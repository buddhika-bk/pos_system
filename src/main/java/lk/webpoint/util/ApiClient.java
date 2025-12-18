package lk.webpoint.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import lk.webpoint.dto.shopDTO;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public class ApiClient {
    private static final String BASE_URL = "http://173.214.164.88:3000/api/v1/shop";
    private static final HttpClient httpClient = HttpClient.newHttpClient();
    private static final ObjectMapper objectMapper = new ObjectMapper();

    static {
        // Register the custom deserializer
        objectMapper.registerModule(new com.fasterxml.jackson.databind.module.SimpleModule()
                .addDeserializer(shopDTO.class, new ShopDTODeserializer()));
    }

    public static List<shopDTO> getAllShops() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/get"))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return objectMapper.readValue(response.body(),
                    objectMapper.getTypeFactory().constructCollectionType(List.class, shopDTO.class));
        } else if (response.statusCode() == 404) {
            return List.of();
        }

        throw new RuntimeException("Failed to fetch shops: " + response.statusCode());
    }

    public static shopDTO getShopById(String id) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/" + id))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return objectMapper.readValue(response.body(), shopDTO.class);
        } else if (response.statusCode() == 404) {
            return null;
        }

        throw new RuntimeException("Failed to fetch shop: " + response.statusCode() + " - " + response.body());
    }
}