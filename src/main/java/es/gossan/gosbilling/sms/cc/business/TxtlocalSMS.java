package es.gossan.gosbilling.sms.cc.business;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;

public class TxtlocalSMS implements IProveedorSMS {

    private static final String TXT_CODIFICACION = "UTF-8";
    private static final String ETIQUETA_SMS = "sms";
    private static final String STATUS_SUCCESS = "success";

    private static final Logger logger = Logger.getLogger(TxtlocalSMS.class);

    private String urlEnvio; // http://api.txtlocal.com/send/
    private String urlConsulta; // http://api.txtlocal.com/balance/
    private String user;
    private String pass;
    private String remitente;
    private String apiKey;
    private Boolean test;

    public TxtlocalSMS() {
    }

    public TxtlocalSMS(String user, String pass, String urlEnvio, String urlConsulta, String remitente, String apikey, Boolean test) {
        this.user = user;
        this.pass = pass;
        this.urlEnvio = urlEnvio;
        this.urlConsulta = urlConsulta;
        this.remitente = remitente;
        this.apiKey = apikey;
        this.test = test;
    }

    @Override
    public List<String> consultaCreditos() throws BusinessException {
        List<String> creditos = null;
        BufferedReader rd = null;
        ObjectMapper mapper = new ObjectMapper();
        TxtlocalSMS_ConsultaCreditos result;

        if (urlConsulta != null && !StringUtils.isBlank(urlConsulta)) {
            try {
                creditos = new ArrayList<String>();

                String data = urlConsulta + "?";

                if (StringUtils.isBlank(this.apiKey)) {
                    data += "username=" + URLEncoder.encode(user, TXT_CODIFICACION);
                    data += "&hash=" + URLEncoder.encode(pass, TXT_CODIFICACION);
                } else {
                    data += "apiKey=" + URLEncoder.encode(apiKey, TXT_CODIFICACION);
                }

                // Send data
                URL url = new URL(data);
                URLConnection conn = url.openConnection();
                conn.setDoOutput(true);

                // Get the response
                rd = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                String line;
                StringBuilder sbResult = new StringBuilder();
                while ((line = rd.readLine()) != null) {
                    sbResult.append(line + " ");
                }
                rd.close();

                result = mapper.readValue(sbResult.toString(), TxtlocalSMS_ConsultaCreditos.class);

                if (result.getStatus().compareToIgnoreCase(STATUS_SUCCESS) == 0) {
                    creditos.add(result.getBalance().get(ETIQUETA_SMS).toString());
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sbResult.toString());
                }
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            } finally {
                if (rd != null) {
                    try {
                        rd.close();
                    } catch (Exception ex) {
                        logger.error(ex.getMessage(), ex);
                    }
                }
            }
        }
        return creditos;
    }

    @Override
    public void enviarSMS(String destinatario, String mensaje, boolean certificado) throws BusinessException {
        BufferedReader rd = null;
        ObjectMapper mapper = new ObjectMapper();
        TxtlocalSMS_EnviarSMS result;

        try {
            destinatario = destinatario.replace(";", ",");

            String data = "";

            data = urlEnvio + "?";

            if (StringUtils.isBlank(this.apiKey)) {
                data += "username=" + URLEncoder.encode(this.user, TXT_CODIFICACION);
                data += "&hash=" + URLEncoder.encode(this.pass, TXT_CODIFICACION);
            } else {
                data += "apiKey=" + URLEncoder.encode(this.apiKey, TXT_CODIFICACION);
            }

            data += "&message=" + URLEncoder.encode(mensaje, TXT_CODIFICACION);
            data += "&sender=" + URLEncoder.encode(this.remitente, TXT_CODIFICACION);
            data += "&numbers=" + URLEncoder.encode(destinatario, TXT_CODIFICACION);
            if (this.test) {
                data += "&test=" + URLEncoder.encode("true", TXT_CODIFICACION); // No se enviará el SMS
                logger.info("##### URL : >> " + data);
            }

            // Send data
            URL url = new URL(data);
            URLConnection conn = url.openConnection();
            conn.setDoOutput(true);

            // Get the response
            rd = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String line;
            StringBuilder sbResult = new StringBuilder();
            while ((line = rd.readLine()) != null) {
                sbResult.append(line + " ");
            }
            rd.close();

            result = mapper.readValue(sbResult.toString(), TxtlocalSMS_EnviarSMS.class);

            if ((result.getStatus().compareToIgnoreCase(STATUS_SUCCESS) == 0)) {
                logger.info("##### Envio (" + String.valueOf(destinatario) + "): >> " + sbResult.toString());
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sbResult.toString());
            }

        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        } finally {
            if (rd != null) {
                try {
                    rd.close();
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                }
            }
        }
    }

}
