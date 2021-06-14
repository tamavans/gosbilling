package es.gossan.seafile.test;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.DefaultHttpClient;
import org.codehaus.jackson.map.DeserializationConfig;
import org.codehaus.jackson.map.ObjectMapper;
import org.codehaus.jackson.type.TypeReference;
import org.junit.Test;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.seafile.business.SeafileBusiness;
import es.gossan.gosbilling.seafile.dto.RequestSeafileDTO;
import es.gossan.gosbilling.seafile.dto.SeafileDTO;
import junit.framework.Assert;

public class SeafileTest {

    private static final String TOKEN_ID = "Token 6692fc2d080a666d9ddff24cf22cacb3c1861c67";
    private static final String URL = "http://localhost:9092/api2/accounts";

    // @Test
    public void t001() {
        try {
            HttpClient httpclient = null;
            if (StringUtils.startsWithIgnoreCase(URL, "https")) {
                httpclient = UtilsEnum.instance.createHTTPSSLClient();
            } else {
                httpclient = new DefaultHttpClient();
            }

            // Prepare a request object
            HttpGet httpget = new HttpGet(URL);
            httpget.addHeader("Authorization", TOKEN_ID);

            // Execute the request
            HttpResponse response = httpclient.execute(httpget);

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
            mapper.configure(DeserializationConfig.Feature.FAIL_ON_UNKNOWN_PROPERTIES, false);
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
            HttpClient httpclient = null;
            if (StringUtils.startsWithIgnoreCase(URL, "https")) {
                httpclient = UtilsEnum.instance.createHTTPSSLClient();
            } else {
                httpclient = new DefaultHttpClient();
            }

            // Prepare a request object
            HttpPut put = new HttpPut(URL + "/jmsanchez@gossan.es/");
            put.addHeader("Authorization", TOKEN_ID);
            put.addHeader("Accept", "application/json; charset=utf-8");
            put.addHeader("Content-Type", "application/json");

            put.setEntity(new StringEntity("{\"password\": \"44448888\"}"));
            // Execute the request
            HttpResponse response = httpclient.execute(put);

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
