package com.example.xunjia.service;

import java.util.List;
import java.util.Map;

public interface VectorService {

    void createCollection(String collectionName, int vectorSize);

    void upsertSupplierVector(Long id, String text);

    void upsertPartVector(Long id, String text);

    List<Map<String, Object>> searchSuppliers(String query, int limit);

    List<Map<String, Object>> searchParts(String query, int limit);
}
