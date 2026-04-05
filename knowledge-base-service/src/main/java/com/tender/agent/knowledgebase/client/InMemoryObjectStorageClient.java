package com.tender.agent.knowledgebase.client;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/**
 * Simulates object storage for local knowledge file flows.
 */
@Component
public class InMemoryObjectStorageClient {

    private final Map<String, byte[]> storage = new ConcurrentHashMap<>();

    /**
     * Builds one local upload url.
     *
     * @param prefix upload url prefix
     * @param storageKey storage key
     * @return local upload url
     */
    public String buildUploadUrl(String prefix, String storageKey) {
        return prefix + storageKey;
    }

    /**
     * Stores one object.
     *
     * @param bucket storage bucket
     * @param key storage key
     * @param content object content
     */
    public void putObject(String bucket, String key, byte[] content) {
        storage.put(buildStorageId(bucket, key), content.clone());
    }

    /**
     * Returns whether one object exists.
     *
     * @param bucket storage bucket
     * @param key storage key
     * @return true when the object exists
     */
    public boolean exists(String bucket, String key) {
        return storage.containsKey(buildStorageId(bucket, key));
    }

    /**
     * Loads one object.
     *
     * @param bucket storage bucket
     * @param key storage key
     * @return object content
     */
    public byte[] getObject(String bucket, String key) {
        byte[] content = storage.get(buildStorageId(bucket, key));

        if (content == null) {
            return null;
        }

        return content.clone();
    }

    private String buildStorageId(String bucket, String key) {
        return bucket + "/" + key;
    }
}
