package com.legaladvisor.pdfservice.storage;

import java.io.InputStream;

public interface StorageService {
    String upload(String bucket, String objectName, InputStream stream, long size, String contentType) throws Exception;

}
