package es.gossan.seafile.test;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.HttpHeaders;
import org.apache.hc.core5.http.Method;
import org.junit.Assert;
import org.junit.Test;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.GosConnectionException;
import es.gossan.core.utils.HTTPUtils;
import es.gossan.gosbilling.seafile.business.SeafileBusiness;
import es.gossan.gosbilling.seafile.dto.RequestSeafileDTO;
import es.gossan.gosbilling.seafile.dto.SeafileDTO;

public class SeafileTest {

    private static final String TOKEN_ID = "Token 6692fc2d080a666d9ddff24cf22cacb3c1861c67";
    private static final String URL = "http://localhost:9092/api2/accounts";

    // @Test
    public void t001() {
        try {
            Map<String, String> header = new HashMap<>();
            header.put(HttpHeaders.AUTHORIZATION, TOKEN_ID);

            ClassicHttpResponse response = HTTPUtils.client.send(Method.GET, header, URL, null, null);

            // Get hold of the response entity
            HttpEntity entity = response.getEntity();

            StringBuilder sbuild = new StringBuilder();
            try (InputStream is = entity.getContent()) {
                byte[] buffer = new byte[2048];
                int length;
                while ((length = is.read(buffer)) != -1) {
                    sbuild.append(new String(buffer, 0, length));
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            System.out.println(sbuild.toString());
            ObjectMapper mapper = new ObjectMapper();
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            List<SeafileDTO> list = mapper.readValue(sbuild.toString().getBytes(), new TypeReference<List<SeafileDTO>>() {
            });
            mapper.writeValueAsString(list);
            System.out.println(String.valueOf(list));
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // @Test
    public void t002() {
        try {
            Map<String, String> header = new HashMap<>();
            header.put(HttpHeaders.AUTHORIZATION, TOKEN_ID);
            header.put(HttpHeaders.ACCEPT, ContentType.APPLICATION_JSON.toString());
            header.put(HttpHeaders.CONTENT_TYPE, ContentType.APPLICATION_JSON.toString());

            ClassicHttpResponse response = HTTPUtils.client.send(Method.GET, header, URL + "/jmsanchez@gossan.es/", "{\"password\": \"44448888\"}",
                    ContentType.APPLICATION_JSON);

            if (response == null) {
                throw new GosConnectionException("Response null");
            }

            System.out.println(HTTPUtils.client.readResponse(response));
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @Test
    public void t003() {
        SeafileBusiness sb = new SeafileBusiness();
        RequestSeafileDTO request = new RequestSeafileDTO();
        request.setTokenId(TOKEN_ID);
        request.setUrlBase(URL);
        request.setDto(new es.gossan.gosbilling.seafile.dto.SeafileDTO());
        request.getDto().setEmail("test@gossan.es");

        try {
            List<SeafileDTO> list = sb.listUser(request);
            Assert.assertNotNull(list);
            Assert.assertFalse(list.isEmpty());
        } catch (BusinessException e) {
            e.printStackTrace();
            Assert.assertFalse(e.getMessage(), true);
        }

        try {
            SeafileDTO info = sb.infoUser(request);
            Assert.assertNotNull(info);
        } catch (BusinessException e) {
            e.printStackTrace();
            Assert.assertFalse(e.getMessage(), true);
        }

        // try {
        // request.getDto().setPassword("44448888");
        // sb.createUser(request);
        // } catch (BusinessException e) {
        // Assert.assertFalse(e.getMessage(), true);
        // }

        try {
            request.getDto().setStorage("107374182400");
            request.getDto().setPassword("44448888");
            sb.modifyUser(request);
        } catch (BusinessException e) {
            e.printStackTrace();
            Assert.assertFalse(e.getMessage(), true);
        } catch (RuleException e) {
            e.printStackTrace();
        }

        try {
            sb.deleteUser(request);
        } catch (BusinessException e) {
            e.printStackTrace();
            Assert.assertFalse(e.getMessage(), true);
        }
    }
}
