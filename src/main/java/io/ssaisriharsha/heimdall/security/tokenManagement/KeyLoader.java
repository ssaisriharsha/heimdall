package io.ssaisriharsha.heimdall.security.tokenManagement;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.util.HtmlUtils;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

/**
 * keyPath is the absolute path of the key
 * */
public class KeyLoader {
    public static String loadPrivateKey(String keyPath) throws IOException {
        Path filePath = Path.of(keyPath);
        if(Files.notExists(filePath)) throw new FileNotFoundException();
        List<String> keyFile = Files.readAllLines(filePath);
        StringBuilder privateKey = new StringBuilder();
        for(int i = 1; i<keyFile.size()-1; i++) {
            privateKey.append(keyFile.get(i));
        }
        return privateKey.toString();
    }
}
