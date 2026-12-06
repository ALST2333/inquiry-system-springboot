package com.example.xunjia.service.impl;

import com.example.xunjia.service.VectorService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.qdrant.client.QdrantClient;
import io.qdrant.client.grpc.Collections;
import io.qdrant.client.grpc.Points;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class VectorServiceImpl implements VectorService {

    private final QdrantClient qdrantClient;
    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;

    @Value("${qdrant.collection.supplier:suppliers}")
    private String supplierCollection;

    @Value("${qdrant.collection.part:parts}")
    private String partCollection;

    @Value("${embedding.base-url:http://localhost:11434}")
    private String embeddingBaseUrl;

    @Value("${embedding.model:all-minilm}")
    private String embeddingModel;

    private static final int VECTOR_SIZE = 384;

    public VectorServiceImpl(QdrantClient qdrantClient) {
        this.qdrantClient = qdrantClient;
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
        this.objectMapper = new ObjectMapper();
    }

    @PostConstruct
    public void init() {
        createCollection(supplierCollection, VECTOR_SIZE);
        createCollection(partCollection, VECTOR_SIZE);
    }

    @Override
    public void createCollection(String collectionName, int vectorSize) {
        try {
            var exists = qdrantClient.collectionExists(collectionName).get();
            if (!exists) {
                var vectorsConfig = Collections.VectorParams.newBuilder()
                        .setSize(vectorSize)
                        .setDistance(Collections.Distance.Cosine)
                        .build();

                var config = Collections.CollectionConfig.newBuilder()
                        .addVectors(vectorsConfig)
                        .build();

                qdrantClient.createCollection(collectionName, config).get();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void upsertSupplierVector(Long id, String text) {
        upsertVector(supplierCollection, id, text);
    }

    @Override
    public void upsertPartVector(Long id, String text) {
        upsertVector(partCollection, id, text);
    }

    private void upsertVector(String collectionName, Long id, String text) {
        try {
            float[] vector = getEmbedding(text);

            var vectorBuilder = Points.Vector.newBuilder();
            for (float v : vector) {
                vectorBuilder.addData(v);
            }

            var point = Points.PointStruct.newBuilder()
                    .setId(Points.PointId.newBuilder().setNum(id))
                    .setVectors(Points.Vectors.newBuilder().addVectors(vectorBuilder.build()).build())
                    .setPayload(com.google.protobuf.Struct.newBuilder()
                            .putFields("text", com.google.protobuf.Value.newBuilder()
                                    .setStringValue(text)
                                    .build())
                            .build())
                    .build();

            qdrantClient.upsert(collectionName, List.of(point)).get();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Map<String, Object>> searchSuppliers(String query, int limit) {
        return searchVector(supplierCollection, query, limit);
    }

    @Override
    public List<Map<String, Object>> searchParts(String query, int limit) {
        return searchVector(partCollection, query, limit);
    }

    private List<Map<String, Object>> searchVector(String collectionName, String query, int limit) {
        try {
            float[] queryVector = getEmbedding(query);

            var searchResult = qdrantClient.search(collectionName, queryVector, limit).get();

            List<Map<String, Object>> results = new ArrayList<>();
            for (var result : searchResult) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", result.getId().getNum());
                item.put("score", result.getScore());
                if (result.hasPayload()) {
                    var payload = result.getPayload();
                    if (payload.containsFields("text")) {
                        item.put("text", payload.getFieldsOrThrow("text").getStringValue());
                    }
                }
                results.add(item);
            }
            return results;
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public void deleteSupplierVector(Long id) {
        deleteVector(supplierCollection, id);
    }

    public void deletePartVector(Long id) {
        deleteVector(partCollection, id);
    }

    private void deleteVector(String collectionName, Long id) {
        try {
            qdrantClient.delete(collectionName, Points.PointId.newBuilder().setNum(id).build()).get();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private float[] getEmbedding(String text) {
        if (text == null || text.isEmpty()) {
            text = " ";
        }

        try {
            String jsonBody = String.format(
                    "{\"model\": \"%s\", \"prompt\": \"%s\"}",
                    embeddingModel,
                    text.replace("\"", "\\\"")
            );

            RequestBody body = RequestBody.create(jsonBody, okhttp3.MediaType.parse("application/json"));
            Request request = new Request.Builder()
                    .url(embeddingBaseUrl + "/api/embeddings")
                    .post(body)
                    .build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new RuntimeException("Embedding API request failed: " + response);
                }

                String responseBody = response.body().string();
                JsonNode root = objectMapper.readTree(responseBody);
                JsonNode embeddingNode = root.get("embedding");

                if (embeddingNode == null || !embeddingNode.isArray()) {
                    throw new RuntimeException("Invalid embedding response");
                }

                float[] vector = new float[embeddingNode.size()];
                for (int i = 0; i < embeddingNode.size(); i++) {
                    vector[i] = (float) embeddingNode.get(i).asDouble();
                }

                float magnitude = 0;
                for (float v : vector) {
                    magnitude += v * v;
                }
                magnitude = (float) Math.sqrt(magnitude);

                if (magnitude > 0) {
                    for (int i = 0; i < vector.length; i++) {
                        vector[i] /= magnitude;
                    }
                }

                return vector;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return generateFallbackVector(text);
        }
    }

    private float[] generateFallbackVector(String text) {
        byte[] bytes = text.getBytes();
        float[] vector = new float[VECTOR_SIZE];

        for (int i = 0; i < VECTOR_SIZE; i++) {
            int byteIndex = i % bytes.length;
            vector[i] = (bytes[byteIndex] - 128) / 128.0f;
        }

        float magnitude = 0;
        for (float v : vector) {
            magnitude += v * v;
        }
        magnitude = (float) Math.sqrt(magnitude);

        if (magnitude > 0) {
            for (int i = 0; i < vector.length; i++) {
                vector[i] /= magnitude;
            }
        }

        return vector;
    }
}
