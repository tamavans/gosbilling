package es.gossan.core.primefaces.util;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.Cleaner;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.apache.log4j.Logger;
import org.primefaces.model.file.UploadedFile;

/**
 * En la actualización a OpenJDK 17, se dejó de usar la subida de ficheros a través de la librería commons-fileupload y se utilizó la funcionalidad
 * por defecto de Primefaces. <br>
 * <br>
 * Primefaces una vez ejecutado el listener genera la acción de subida y borra el fichero del directorio temporal. Para solucionar este problema se
 * creó esta clase que copia el fichero al directorio temporal del sistema, permitiendo mantener el control del mismo. <br>
 * <br>
 * El fichero será borrado si no existe ninguna variable que apunte al objeto, aunque es posible borrarlo de forma explícita con el método
 * <code>delete()</code>.
 */
public class GossanUploadedFile implements UploadedFile {

    private static final Logger logger = Logger.getLogger(GossanUploadedFile.class);

    private final Cleaner cleaner = Cleaner.create();
    private final Cleaner.Cleanable cleanable;

    private String fileName;
    private String contentType;
    private long size;

    private File tempFile;

    public GossanUploadedFile(UploadedFile uploadedFile) throws IOException {
        cleanable = cleaner.register(this, () -> {
            try {
                if (tempFile != null && tempFile.exists()) {
                    Files.delete(tempFile.toPath());
                    tempFile = null;
                }
            } catch (IOException e) {
                logger.error(e);
            }
        });

        fileName = uploadedFile.getFileName();
        contentType = uploadedFile.getContentType();
        size = uploadedFile.getSize();

        try (InputStream input = uploadedFile.getInputStream()) {
            tempFile = new File(System.getProperty("java.io.tmpdir"), UUID.randomUUID().toString());
            Files.copy(input, tempFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    @Override
    public String getFileName() {
        return fileName;
    }

    @Override
    public InputStream getInputStream() throws IOException {
        return Files.newInputStream(tempFile.toPath());
    }

    @Override
    public byte[] getContent() {
        try {
            if (tempFile != null && tempFile.exists())
                return Files.readAllBytes(tempFile.toPath());
        } catch (IOException e) {
            logger.error(e);
        }

        return new byte[0];
    }

    @Override
    public String getContentType() {
        return contentType;
    }

    @Override
    public long getSize() {
        return size;
    }

    @Override
    public void write(String filePath) throws Exception {
        try (InputStream input = getInputStream()) {
            Files.copy(input, Paths.get(filePath), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    @Override
    public void delete() throws IOException {
        cleanable.clean();
    }
}
