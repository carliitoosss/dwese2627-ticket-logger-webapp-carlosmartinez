package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.nio.file.*;
import java.io.IOException;
import java.util.UUID;
import java.util.Set;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.exceptions.InvalidFileException;

@Service
public class FileStorageService {
    private static final Logger logger = LoggerFactory.getLogger(FileStorageService.class);
    private final Path uploadsDir;
    public FileStorageService(@Value("${app.upload-root}") String uploadRootPath) {
        uploadsDir = Path.of(uploadRootPath).resolve("uploads").toAbsolutePath().normalize();
    }
    public Path getUploadsDir() {
        return uploadsDir;
    }

    public String saveFile(MultipartFile file) {
        if (file.getSize() > 2 * 1024 * 1024) {
            throw invalidImage(file);
        }
        try {
            String extension = imageExtension(file);
            String name = UUID.randomUUID() + "." + extension;
            Files.createDirectories(uploadsDir);
            Path target = uploadsDir.resolve(name);
            try {
                file.transferTo(target);
            } catch (IOException | IllegalStateException e) {
                deleteFile("/uploads/" + name);
                throw e;
            }
            return "/uploads/" + name;
        } catch (IOException | IllegalStateException e) {
            logger.warn("No se pudo guardar la imagen de perfil", e);
            throw invalidImage(file);
        }
    }

    private String imageExtension(MultipartFile file) throws IOException {
        try (var input = new MemoryCacheImageInputStream(file.getInputStream())) {
            var readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw invalidImage(file);
            var reader = readers.next();
            try {
                String format = reader.getFormatName().toLowerCase(java.util.Locale.ROOT);
                if (!Set.of("png", "jpeg", "gif").contains(format)) throw invalidImage(file);
                reader.setInput(input, true, true);
                if ((long) reader.getWidth(0) * reader.getHeight(0) > 16_000_000) {
                    throw invalidImage(file);
                }
                reader.read(0);
                return format;
            } finally {
                reader.dispose();
            }
        }
    }

    private InvalidFileException invalidImage(MultipartFile file) {
        return new InvalidFileException("userProfile", "profileImageFile",
                file.getOriginalFilename(), "Se requiere una imagen PNG, JPEG o GIF válida de hasta 2 MB");
    }

    public void deleteFile(String webPath) {
        if (webPath == null || !webPath.startsWith("/uploads/")) return;
        String name = webPath.substring("/uploads/".length());
        Path target = uploadsDir.resolve(name).normalize();
        if (!target.getParent().equals(uploadsDir)) return;
        try {
            Files.deleteIfExists(target);
        } catch (IOException e) {
            logger.error("Error al eliminar el archivo", e);
        }
    }
}
