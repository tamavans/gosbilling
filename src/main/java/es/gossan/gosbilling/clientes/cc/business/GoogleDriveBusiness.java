package es.gossan.gosbilling.clientes.cc.business;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.List;

import org.apache.log4j.Logger;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import com.google.api.services.drive.model.File;
import com.google.api.services.drive.model.FileList;

import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;

public class GoogleDriveBusiness implements IGoogleDriveBusiness {

    private static Logger logger = Logger.getLogger(GoogleDriveBusiness.class);
    /** Application name. */
    private static final String APPLICATION_NAME = "Drive4Gosbilling";

    /** Directory to store user credentials for this application. */
    private static final java.io.File DATA_STORE_DIR = new java.io.File(System.getProperty("user.home"), ".credentials/drive-gossan");

    /** Global instance of the {@link FileDataStoreFactory}. */
    private static FileDataStoreFactory DATA_STORE_FACTORY;

    /** Global instance of the JSON factory. */
    private static final JsonFactory JSON_FACTORY = JacksonFactory.getDefaultInstance();

    /** Global instance of the HTTP transport. */
    private static HttpTransport HTTP_TRANSPORT;

    private static final java.util.List<String> SCOPES = Arrays.asList(DriveScopes.DRIVE_METADATA, DriveScopes.DRIVE_FILE, DriveScopes.DRIVE);

    static {
        try {
            HTTP_TRANSPORT = GoogleNetHttpTransport.newTrustedTransport();
            DATA_STORE_FACTORY = new FileDataStoreFactory(DATA_STORE_DIR);
        } catch (Throwable t) {
            logger.error(t.getMessage(), t);
        }
    }

    public IParamGSBusiness paramGSBusiness;

    public void init() {
        // paramGSBusiness.obtenerParametro(FinalParamGSEnum.GDRIVE_KEY);
    }

    /**
     * Build and return an authorized Drive client service.
     * 
     * @return an authorized Drive client service
     * @throws IOException
     */
    private static Drive getService(String key) throws IOException {
        // Credential credential = GoogleCredential.fromStream(new ByteArrayInputStream(key.getBytes())).createScoped(SCOPES);
        GoogleClientSecrets clientSecrets = GoogleClientSecrets.load(JacksonFactory.getDefaultInstance(),
                new InputStreamReader(new FileInputStream(new java.io.File(key))));

        // Build flow and trigger user authorization request.
        GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(HTTP_TRANSPORT, JacksonFactory.getDefaultInstance(), clientSecrets,
                SCOPES).setDataStoreFactory(DATA_STORE_FACTORY).setAccessType("offline").build();
        Credential credential = new AuthorizationCodeInstalledApp(flow, new LocalServerReceiver()).authorize("user");
        // System.out.println("Credentials saved to " + DATA_STORE_DIR.getAbsolutePath());
        return new Drive.Builder(HTTP_TRANSPORT, JSON_FACTORY, credential).setApplicationName(APPLICATION_NAME).build();
    }

    public static void main(String[] args) throws IOException {
        // Build a new authorized API client service.
        Drive service = getService("C:/resources/google-api/oauth.json");

        // File fileMetadata = new File();
        // fileMetadata.setName("testgoogle");
        // fileMetadata.setMimeType("text/plain");
        // java.io.File filePath = new java.io.File("/home/jmsanchez/testgoogle");
        // FileContent mediaContent = new FileContent("text/plain", filePath);
        // File sfile = service.files().create(fileMetadata, mediaContent).setFields("id").execute();
        // System.out.println("File ID: " + sfile.getId());

        // Print the names and IDs for up to 10 files.
        FileList result = service.files().list().setPageSize(10).setFields("nextPageToken, files(id, name)").execute();
        List<File> files = result.getFiles();
        if (files == null || files.size() == 0) {
            System.out.println("No files found.");
        } else {
            System.out.println("Files:");
            for (File file : files) {
                System.out.printf("%s (%s)\n", file.getName(), file.getId());
                // file = service.files().get(file.getId()).execute();
                // // OutputStream outputStream = new ByteArrayOutputStream();
                // java.io.File jfile = new java.io.File("/home/jmsanchez/gdrive_" + file.getId());
                //
                // FileOutputStream fi = new FileOutputStream(jfile);
                // if ("drive#file".equals(file.getKind())) {
                // service.files().get(file.getId()).executeMediaAndDownloadTo(fi);
                //
                // } else {
                // // service.files().get(file.getId()).executeMediaAndDownloadTo(fi);
                // service.files().export(file.getId(), "application/vnd.openxmlformats-officedocument.wordprocessingml.document")
                // .executeMediaAndDownloadTo(fi);
                // }
            }
        }
    }

}
