package com.Funeraria.Funeraria_G3;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.NoCredentials;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;

// Firebase Storage (igual que StorageConfig en Tienda): crea el cliente de Storage con la llave de la cuenta de
// servicio que está en resources/firebase (no se sube al repositorio, ver .gitignore).
// Si la llave no está en el classpath se busca en /etc/secrets (Secret File de Render). Si tampoco está, el sistema
// arranca igual y solo falla la subida de imágenes (el producto se guarda sin imagen).
@Slf4j
@Configuration
public class StorageConfig {

    @Value("${firebase.json.path}")
    private String jsonPath;

    @Value("${firebase.json.file}")
    private String jsonFile;

    @Bean
    public Storage storage() throws IOException {
        Resource resource = new ClassPathResource(jsonPath + File.separator + jsonFile);
        if (!resource.exists()) {
            resource = new FileSystemResource("/etc/secrets/" + jsonFile);
        }
        if (!resource.exists()) {
            log.warn("No se encontró la llave de Firebase ({}): las imágenes no se podrán subir.", jsonFile);
            return StorageOptions.newBuilder().setProjectId("sin-credenciales")
                    .setCredentials(NoCredentials.getInstance()).build().getService();
        }
        try (InputStream inputStream = resource.getInputStream()) {
            GoogleCredentials credentials = GoogleCredentials.fromStream(inputStream);
            return StorageOptions.newBuilder().setCredentials(credentials).build().getService();
        }
    }
}
