package ru.rabtra.devlogapi.util;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Getter
@Component
@RequiredArgsConstructor
@Slf4j
public class ReaderUtils {

    private String cachedPrompt;

    @PostConstruct
    public void init() throws IOException {
        var resource = new ClassPathResource("prompt.txt");
        if (!resource.exists()) {
            log.error("Failed to find a prompt file in classpath");
            throw new FileNotFoundException("Failed to find a prompt file");
        }
        cachedPrompt = resource.getContentAsString(StandardCharsets.UTF_8);
    }

}
