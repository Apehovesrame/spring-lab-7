package ru.kafpin.javafxclient.dao;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import ru.kafpin.javafxclient.models.Address;
import ru.kafpin.javafxclient.models.Rank;
import ru.kafpin.javafxclient.models.Serviceman;
import ru.kafpin.javafxclient.models.ServicemanDTO;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Collection;
import java.util.List;

public class ServicemanApiDao implements Dao<Serviceman, Long> {

    private static final String HOST = "127.0.0.1:8080";
    private static final String BASE_URL = "http://" + HOST + "/api";

    private final HttpClient client;
    private final ObjectMapper mapper;

    public ServicemanApiDao() {
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule());
        this.mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Override
    public Serviceman findById(Long id) {
        try {
            HttpResponse<String> response = sendGet(URI.create(BASE_URL + "/servicemen/" + id));
            if (response.statusCode() == 404) {
                return null;
            }
            ensureSuccess(response);
            return mapper.readValue(response.body(), Serviceman.class);
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("Ошибка при получении военнослужащего по ID " + id + ": " + e.getMessage(), e);
        }
    }

    @Override
    public Collection<Serviceman> findAll() {
        try {
            HttpResponse<String> response = sendGet(URI.create(BASE_URL + "/servicemen"));
            ensureSuccess(response);
            return mapper.readValue(response.body(), new TypeReference<List<Serviceman>>() {});
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("Ошибка при получении списка военнослужащих: " + e.getMessage(), e);
        }
    }

    public List<Serviceman> findByRank(String rankPart) {
        try {
            URI uri = new URI(
                    "http",
                    HOST,
                    "/api/servicemen",
                    "rank=" + (rankPart != null ? rankPart : ""),
                    null
            );
            HttpResponse<String> response = sendGet(URI.create(uri.toASCIIString()));
            ensureSuccess(response);
            return mapper.readValue(response.body(), new TypeReference<List<Serviceman>>() {});
        } catch (URISyntaxException | IOException | InterruptedException e) {
            throw new RuntimeException("Ошибка при поиске по званию: " + e.getMessage(), e);
        }
    }

    @Override
    public Serviceman save(Serviceman entity) {
        try {
            String json = mapper.writeValueAsString(ServicemanDTO.fromServiceman(entity));
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/servicemen"))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            ensureSuccess(response);
            return mapper.readValue(response.body(), Serviceman.class);
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("Ошибка при создании военнослужащего: " + e.getMessage(), e);
        }
    }

    @Override
    public Serviceman update(Serviceman entity) {
        try {
            String json = mapper.writeValueAsString(ServicemanDTO.fromServiceman(entity));
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/servicemen/" + entity.getId()))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(json))
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            ensureSuccess(response);
            return mapper.readValue(response.body(), Serviceman.class);
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("Ошибка при обновлении военнослужащего: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(Serviceman entity) {
        if (entity != null && entity.getId() != null) {
            deleteById(entity.getId());
        }
    }

    @Override
    public void deleteById(Long id) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/servicemen/" + id))
                    .timeout(Duration.ofSeconds(10))
                    .DELETE()
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            ensureSuccess(response);
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("Ошибка при удалении военнослужащего: " + e.getMessage(), e);
        }
    }

    public List<Rank> findAllRanks() {
        try {
            HttpResponse<String> response = sendGet(URI.create(BASE_URL + "/ranks"));
            ensureSuccess(response);
            return mapper.readValue(response.body(), new TypeReference<List<Rank>>() {});
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("Ошибка при получении справочника званий: " + e.getMessage(), e);
        }
    }

    public List<Address> findAllAddresses() {
        try {
            HttpResponse<String> response = sendGet(URI.create(BASE_URL + "/addresses"));
            ensureSuccess(response);
            return mapper.readValue(response.body(), new TypeReference<List<Address>>() {});
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("Ошибка при получении справочника адресов: " + e.getMessage(), e);
        }
    }

    private HttpResponse<String> sendGet(URI uri) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json")
                .GET()
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private void ensureSuccess(HttpResponse<String> response) {
        int status = response.statusCode();
        if (status < 200 || status >= 300) {
            throw new RuntimeException("Сервер вернул код " + status + ": " + response.body());
        }
    }
}
