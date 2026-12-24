package com.zuanda.client.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.zuanda.common.dto.*;

import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

public class ApiClient {

    private final String baseUrl;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public ApiClient(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    // --- 1. Звания ---
    public List<RankDto> getRanks() throws ApiException {
        return getList("/api/ranks", new TypeReference<>() {});
    }

    public RankDto createRank(RankDto dto) throws ApiException {
        return post("/api/ranks", dto, RankDto.class);
    }

    public RankDto updateRank(Long id, RankDto dto) throws ApiException {
        return put("/api/ranks/" + id, dto, RankDto.class);
    }

    public void deleteRank(Long id) throws ApiException {
        delete("/api/ranks/" + id);
    }

    // --- 2. Воинские части ---
    public List<MilitaryUnitDto> getUnits() throws ApiException {
        return getList("/api/units", new TypeReference<>() {});
    }

    public MilitaryUnitDto createUnit(MilitaryUnitDto dto) throws ApiException {
        return post("/api/units", dto, MilitaryUnitDto.class);
    }

    public MilitaryUnitDto updateUnit(Long id, MilitaryUnitDto dto) throws ApiException {
        return put("/api/units/" + id, dto, MilitaryUnitDto.class);
    }

    public void deleteUnit(Long id) throws ApiException {
        delete("/api/units/" + id);
    }

    // --- 3. Военнослужащие ---
    public List<ServicemanDto> getServicemen() throws ApiException {
        return getList("/api/servicemen", new TypeReference<>() {});
    }

    public ServicemanDto createServiceman(ServicemanDto dto) throws ApiException {
        return post("/api/servicemen", dto, ServicemanDto.class);
    }

    public ServicemanDto updateServiceman(Long id, ServicemanDto dto) throws ApiException {
        return put("/api/servicemen/" + id, dto, ServicemanDto.class);
    }

    public void deleteServiceman(Long id) throws ApiException {
        delete("/api/servicemen/" + id);
    }

    // --- 4. Снаряжение ---
    public List<EquipmentDto> getEquipment() throws ApiException {
        return getList("/api/equipment", new TypeReference<>() {});
    }

    public EquipmentDto createEquipment(EquipmentDto dto) throws ApiException {
        return post("/api/equipment", dto, EquipmentDto.class);
    }

    public EquipmentDto updateEquipment(Long id, EquipmentDto dto) throws ApiException {
        return put("/api/equipment/" + id, dto, EquipmentDto.class);
    }

    public void deleteEquipment(Long id) throws ApiException {
        delete("/api/equipment/" + id);
    }

    // --- 5. Приказы ---
    public List<ServiceRecordDto> getRecords() throws ApiException {
        return getList("/api/records", new TypeReference<>() {});
    }

    public ServiceRecordDto createRecord(ServiceRecordDto dto) throws ApiException {
        return post("/api/records", dto, ServiceRecordDto.class);
    }

    public ServiceRecordDto updateRecord(Long id, ServiceRecordDto dto) throws ApiException {
        return put("/api/records/" + id, dto, ServiceRecordDto.class);
    }

    public void deleteRecord(Long id) throws ApiException {
        delete("/api/records/" + id);
    }

    // --- Внутренние методы HTTP ---
    private <T> List<T> getList(String path, TypeReference<List<T>> typeRef) throws ApiException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();
        String body = send(request);
        try {
            return objectMapper.readValue(body, typeRef);
        } catch (IOException e) {
            throw new ApiException("Ошибка чтения ответа сервера: " + e.getMessage(), e);
        }
    }

    private <T> T post(String path, Object payload, Class<T> responseClass) throws ApiException {
        String json = toJson(payload);
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        String body = send(request);
        return fromJson(body, responseClass);
    }

    private <T> T put(String path, Object payload, Class<T> responseClass) throws ApiException {
        String json = toJson(payload);
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json; charset=UTF-8")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();
        String body = send(request);
        return fromJson(body, responseClass);
    }

    private void delete(String path) throws ApiException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(10))
                .DELETE()
                .build();
        send(request);
    }

    private String send(HttpRequest request) throws ApiException {
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                throw new ApiException(extractErrorMessage(response.statusCode(), response.body()));
            }
            return response.body();
        } catch (ConnectException e) {
            throw new ApiException(
                    "Нет связи с сервером (" + baseUrl + ").\nУбедитесь, что сервер zuanda-server запущен.", e
            );
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException("Запрос к серверу был прерван.", e);
        } catch (IOException e) {
            throw new ApiException("Сетевая ошибка при обращении к серверу: " + e.getMessage(), e);
        }
    }

    private String extractErrorMessage(int statusCode, String body) {
        if (body != null && !body.isBlank()) {
            try {
                ApiErrorDto error = objectMapper.readValue(body, ApiErrorDto.class);
                if (error.getMessage() != null && !error.getMessage().isBlank()) {
                    return error.getMessage();
                }
            } catch (IOException ignored) {
                // Если пришёл не JSON, вернём сырой текст ниже
            }
            return "Ошибка сервера (" + statusCode + "): " + body;
        }
        return "Сервер вернул ошибку с кодом " + statusCode + ".";
    }

    private String toJson(Object obj) throws ApiException {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (IOException e) {
            throw new ApiException("Не удалось подготовить данные для отправки: " + e.getMessage(), e);
        }
    }

    private <T> T fromJson(String json, Class<T> clazz) throws ApiException {
        try {
            return objectMapper.readValue(json, clazz);
        } catch (IOException e) {
            throw new ApiException("Не удалось разобрать ответ сервера: " + e.getMessage(), e);
        }
    }
}
