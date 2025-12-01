package com.legaladvisor.pdfservice.tts;
import org.springframework.ai.openai.api.OpenAiAudioApi;
import org.springframework.ai.openai.OpenAiAudioSpeechModel;
import org.springframework.ai.openai.OpenAiAudioSpeechOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.client.DefaultResponseErrorHandler;

@Service
public class OpenAiTtsService implements TtsService{

    private final OpenAiAudioSpeechModel speechModel;

    public OpenAiTtsService(@Value("${openai.api-key}") String apiKey) {
        // Build the OpenAI audio API client. Passing null for error handler is fine for now.
        OpenAiAudioApi audioApi = new OpenAiAudioApi(
                "https://api.openai.com/v1",
                apiKey,
                RestClient.builder(),
                WebClient.builder(),
                new DefaultResponseErrorHandler()
        );

        // Default options we want for TTS (voice, format, speed, model)
        OpenAiAudioSpeechOptions defaultOptions = OpenAiAudioSpeechOptions.builder()
                .withModel("tts-1")
                // use the enum from OpenAiAudioApi.SpeechRequest.Voice
                .withVoice(OpenAiAudioApi.SpeechRequest.Voice.ALLOY)
                // use the enum for response format (MP3/WAV/etc)
                .withResponseFormat(OpenAiAudioApi.SpeechRequest.AudioResponseFormat.MP3)
                .withSpeed(1.0f)
                .build();

        // Construct model with default options so call(String) uses these defaults
        this.speechModel = new OpenAiAudioSpeechModel(audioApi, defaultOptions);
    }

    @Override
    public byte[] synthesize(String text) {
        // This matches the decompiled method: public byte[] call(String text)
        return speechModel.call(text);
    }
}
