package com.legaladvisor.pdfservice.tts;


import java.io.InputStream;
public interface TtsService {
    byte[] synthesize(String text) throws Exception;

}

