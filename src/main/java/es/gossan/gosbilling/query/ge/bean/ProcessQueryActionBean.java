package es.gossan.gosbilling.query.ge.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpHeaders;
import org.apache.hc.core5.http.HttpStatus;
import org.apache.hc.core5.http.Method;
import org.apache.log4j.Logger;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.core.business.ManageToken;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.dto.ErrorDTO;
import es.gossan.core.mail.business.IMailBusiness;
import es.gossan.core.mail.dto.AttachementDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.GosConnectionException;
import es.gossan.core.utils.HTTPUtils;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.integration.mq.business.IMessageMQBusiness;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.query.ge.dto.ActionGEDTO;
import es.gossan.gosbilling.query.ge.dto.QueryActionsDataGEDTO;

public class ProcessQueryActionBean implements Serializable {

    private static final long serialVersionUID = 2968225213893992803L;

    private static final Logger LOGGER = Logger.getLogger(ProcessQueryActionBean.class);

    private static final String HEADER_TOKEN_ID = "tokenId";

    private IParamGSBusiness paramGSBusiness;
    private transient IMailBusiness mailBusiness;
    private IMessageMQBusiness messageMQBusiness;

    public void run(ActionGEDTO action, List<Map<String, String>> datos, String mail) throws BusinessException {
        String urlServicio = "";
        ParamGSDTO param;

        // validar action
        if (action != null && !StringUtils.isBlank(action.getUrl())) {

            Map<String, String> header = null;

            switch (ActionsTypeEnum.of(action.getType())) {
                case BE_GOSSAN:
                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BE_URL);
                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                        urlServicio = param.getValor();
                    } else {
                        throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS) + ": BE_URL");
                    }

                    header = generaCabecerasBeGossan();

                    new Thread(new StartActionProcesss(action, urlServicio, header, datos, mail)).start();
                    break;
                case GOSS_SERVICE:
                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GOSSERVICES_API);
                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                        urlServicio = param.getValor();
                    } else {
                        throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS)
                                        + ": GOSSERVICES_API");
                    }

                    header = generaCabecerasGosService();

                    new Thread(new StartActionProcesss(action, urlServicio, header, datos, mail)).start();
                    break;
                case MQ_GOSSAN:
                    new Thread(new StartActionProcesssMQ(action, datos, mail)).start();
                    break;
                default:
                    break;
            }
        }
    }

    private void enviarMail(List<String> messages, String mail, String actionName) {
        try {
            StringBuilder resumen;

            if (!StringUtils.isBlank(mail)) {
                Map<String, String> mapMail = new HashMap<>();

                List<String> mails = new ArrayList<>();

                for (String em : UtilsEnum.instance.tokenizer(mail)) {
                    mails.add(em);
                }

                resumen = new StringBuilder();

                for (String message : messages) {
                    resumen.append("<br/>" + message);
                }

                mapMail.put("resumen", resumen.toString());
                mapMail.put("proceso", "CONSULTA ACCIÓN [" + actionName + "]");

                this.mailBusiness.sendMail("es/gossan/gosbilling/mail/notificacion_cliente.vm", "CONSULTA ACCIÓN [" + actionName + "] finalizado",
                        mails, mapMail, (AttachementDTO[]) null);
            }
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    private class StartActionProcesss implements Runnable {
        private Map<String, String> header = null;
        private ObjectMapper mapper = null;
        private QueryActionsDataGEDTO requestBody = new QueryActionsDataGEDTO();
        private ActionGEDTO action;
        private String urlServicio;
        private String mail;

        public StartActionProcesss(ActionGEDTO action, String urlServicio, Map<String, String> header, List<Map<String, String>> data, String mail) {
            this.action = action;
            this.urlServicio = urlServicio;
            this.header = header;
            this.requestBody.setData(data);
            this.mail = mail;

            this.mapper = new ObjectMapper();
            this.mapper.setSerializationInclusion(Include.NON_NULL);
        }

        @Override
        public void run() {
            List<String> messages = new ArrayList<>();
            ClassicHttpResponse response;

            try {
                ErrorDTO error = null;

                if (this.action.getTimeout() != null) {
                    response = HTTPUtils.client.send(this.action.getTimeout(), Method.PUT, this.header, this.urlServicio + this.action.getUrl(),
                            this.mapper.writeValueAsString(requestBody), ContentType.APPLICATION_JSON);
                } else {
                    response = HTTPUtils.client.send(Method.PUT, this.header, this.urlServicio + this.action.getUrl(),
                            this.mapper.writeValueAsString(requestBody), ContentType.APPLICATION_JSON);
                }

                if (response == null) {
                    throw new GosConnectionException("Response null");
                }

                if (response.getCode() == HttpStatus.SC_OK) {
                    error = mapper.readValue(response.getEntity().getContent(), ErrorDTO.class);
                    messages = error.getMessages();
                } else {
                    messages.add(HTTPUtils.client.readResponse(response));
                }
            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
                messages.add("Proceso finalizado con error: " + e.getMessage());
            } finally {
                enviarMail(messages, this.mail, this.action.getName());
            }
        }
    }

    private class StartActionProcesssMQ implements Runnable {
        private ObjectMapper mapper = null;
        private List<Map<String, String>> data;
        private ActionGEDTO action;
        private String mail;

        public StartActionProcesssMQ(ActionGEDTO action, List<Map<String, String>> data, String mail) {
            this.action = action;
            this.data = data;
            this.mail = mail;
            this.mapper = new ObjectMapper();
            this.mapper.setSerializationInclusion(Include.NON_NULL);
        }

        @Override
        public void run() {
            List<String> messages = new ArrayList<>();

            try {
                ErrorDTO error = null;

                if (this.action.getTimeout() != null) {
                    error = messageMQBusiness.executeFromQuery(this.action.getTimeout(), this.action.getUrl(), data);
                } else {
                    error = messageMQBusiness.executeFromQuery(this.action.getUrl(), data);
                }

                messages = error.getMessages();
            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
                messages.add("Proceso finalizado con error: " + e.getMessage());
            } finally {
                enviarMail(messages, this.mail, this.action.getName());
            }
        }
    }

    private Map<String, String> generaCabecerasGosService() throws BusinessException {
        ParamGSDTO param;
        String apiToken = "";
        Map<String, String> header = new HashMap<>();

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GOSSERVICES_TOKEN);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            apiToken = param.getValor();
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS) + ": GOSSERVICES_TOKEN");
        }

        header.put(HttpHeaders.ACCEPT, ContentType.APPLICATION_JSON.toString());
        header.put(HttpHeaders.CONTENT_TYPE, ContentType.APPLICATION_JSON.toString());
        header.put(HEADER_TOKEN_ID, apiToken);

        return header;
    }

    private Map<String, String> generaCabecerasBeGossan() throws BusinessException {
        String url = null;
        String user = null;
        String password = null;
        ParamGSDTO param = null;

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BE_URL);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            url = param.getValor();
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS) + ": BE_URL");
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BE_USR);
        if (param != null) {
            user = param.getValor();
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS) + ": BE_USR");
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BE_PWD);
        if (param != null) {
            password = param.getValor();
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS) + ": BE_PWD");
        }

        Map<String, String> header = new HashMap<>();
        header.put(HttpHeaders.CONTENT_TYPE, ContentType.APPLICATION_JSON.toString());
        header.put(HttpHeaders.AUTHORIZATION, ManageToken.instance.getToken(url, user, password));

        return header;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public IMailBusiness getMailBusiness() {
        return mailBusiness;
    }

    public void setMailBusiness(IMailBusiness mailBusiness) {
        this.mailBusiness = mailBusiness;
    }

    public IMessageMQBusiness getMessageMQBusiness() {
        return messageMQBusiness;
    }

    public void setMessageMQBusiness(IMessageMQBusiness messageMQBusiness) {
        this.messageMQBusiness = messageMQBusiness;
    }
}
