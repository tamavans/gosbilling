package es.gossan.gosbilling.comunicaciones.procesos;

import java.io.ByteArrayInputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.web.context.ContextLoader;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.MailBusinessException;
import es.gossan.core.jsf.validator.EmailValidator;
import es.gossan.core.mail.business.IClienteMailBusiness;
import es.gossan.core.mail.business.IMailBusiness;
import es.gossan.core.mail.business.MailBusiness;
import es.gossan.core.mail.dto.AttachementDTO;
import es.gossan.core.mail.dto.MailDTO;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.clientes.cc.bean.AdjuntoDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class ProcesoEnvioCorreoConsulta extends Thread {

    private static final String SUBJECT = "Gosbilling Envio Mails";

    public static class LogItem {
        public String label;
        public String value;

        LogItem(String label, String value) {
            this.label = label;
            this.value = value;
        }

        @Override
        public String toString() {
            return label + ";" + value + ";";
        }

        public String getLabel() {
            return label;
        }

        public String getValue() {
            return value;
        }
    }

    public static class LogItemSend {
        public String destiny;
        public String date;
        public String result;

        LogItemSend(String destiny, String date, String result) {
            this.destiny = destiny;
            this.date = date;
            this.result = result;
        }

        @Override
        public String toString() {
            return destiny + ";" + date + ";" + result;
        }

        public String getDestiny() {
            return destiny;
        }

        public String getDate() {
            return date;
        }

        public String getResult() {
            return result;
        }
    }

    private static Logger logger = Logger.getLogger(ProcesoEnvioCorreoConsulta.class);
    private String mailNotificacion;
    private String asunto;
    private String cuerpo;

    private Long delay = null;

    private IParamGSBusiness paramGSBusiness;
    private IMailBusiness mailBusiness;
    private IClienteMailBusiness clienteMailBusiness;
    private List<Map<String, String>> datos;
    private List<AdjuntoDTO> adjuntos = null;

    public ProcesoEnvioCorreoConsulta(String asunto, String cuerpo, String mailNotificacion, List<Map<String, String>> datos,
            List<AdjuntoDTO> adjuntos) {
        this.asunto = asunto;
        this.cuerpo = cuerpo;
        this.mailNotificacion = mailNotificacion;
        this.datos = datos;
        this.adjuntos = adjuntos;

        if (!StringUtils.isBlank(mailNotificacion)) {
            mailBusiness = (IMailBusiness) ContextLoader.getCurrentWebApplicationContext().getBean(Constantes.ContextObjectName.MAIL_BUSINESS);
        }

        clienteMailBusiness = (IClienteMailBusiness) ContextLoader.getCurrentWebApplicationContext()
                .getBean(Constantes.ContextObjectName.MAIL_CLIENTE_BUSINESS);

        paramGSBusiness = (IParamGSBusiness) ContextLoader.getCurrentWebApplicationContext().getBean(Constantes.ContextObjectName.GS_PARAM_BUSINESS);

        findDelayMail();
    }

    @Override
    public void run() {
        Map<String, String> param = new HashMap<>();
        List<LogItemSend> listLogItemSend = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat(UtilsEnum.instance.EXTEND_DATE_FORMAT);
        boolean error;

        if (datos != null && !datos.isEmpty()) {
            MailDTO mdto = null;
            String template = findTemplateMailEnvioBuscador();

            for (Map<String, String> item : datos) {
                String mailCliente = item.get("MAIL");
                if (!StringUtils.isBlank(mailCliente)) {
                    try {
                        sleep();

                        mdto = new MailDTO();
                        mdto.setTemplate(template);
                        mdto.setSubject(asunto);

                        String[] listMail = UtilsEnum.instance.tokenizer(mailCliente);
                        if (listMail != null && listMail.length > 0) {
                            mdto.setMails(new ArrayList<>());
                            EmailValidator emv = EmailValidator.getInstance();
                            for (String sm : listMail) {
                                if (emv.validarMail(sm)) {
                                    mdto.getMails().add(sm);
                                }
                            }
                        }

                        String bodyParsed = cuerpo;
                        for (Map.Entry<String, String> entry : item.entrySet()) {
                            bodyParsed = StringUtils.replace(bodyParsed, "{" + entry.getKey() + "}", entry.getValue());
                        }
                        param.put("body", bodyParsed);

                        if (adjuntos != null && !adjuntos.isEmpty()) {
                            AttachementDTO[] attachement = new AttachementDTO[adjuntos.size()];
                            int i = 0;
                            for (AdjuntoDTO e : adjuntos) {
                                attachement[i++] = new AttachementDTO(e.getName(), new ByteArrayInputStream(e.getData()));
                            }
                            clienteMailBusiness.sendMail(mdto, param, attachement);
                        } else {
                            clienteMailBusiness.sendMail(mdto, param);
                        }

                        error = false;
                    } catch (MailBusinessException e) {
                        logger.error(e.getMessage(), e);
                        error = true;
                    }

                    listLogItemSend.add(new LogItemSend(mailCliente, sdf.format(new Date()), (error ? "Error" : "Ok")));
                }
            }
        }

        if (!StringUtils.isBlank(mailNotificacion)) {
            // notificar la finalización

            List<LogItem> listLogItem = new ArrayList<>();
            listLogItem.add(new LogItem("Asunto:", asunto));
            listLogItem.add(new LogItem("Cuerpo:", cuerpo));

            Map<String, Object> params = new HashMap<>();
            params.put("listLogItemSend", listLogItemSend);
            params.put("listLogItem", listLogItem);

            try {
                if (adjuntos != null && !adjuntos.isEmpty()) {
                    AttachementDTO[] attachement = new AttachementDTO[adjuntos.size()];
                    int i = 0;
                    for (AdjuntoDTO e : adjuntos) {
                        attachement[i++] = new AttachementDTO(e.getName(), new ByteArrayInputStream(e.getData()));
                    }
                    mailBusiness.sendMail(MailBusiness.TEMPLATE_MAIL_ENVIO_BUSCADOR_NOTIFICACION, SUBJECT, Arrays.asList(mailNotificacion), params,
                            attachement);
                } else {
                    mailBusiness.sendMail(MailBusiness.TEMPLATE_MAIL_ENVIO_BUSCADOR_NOTIFICACION, SUBJECT, Arrays.asList(mailNotificacion), params);
                }
            } catch (MailBusinessException e) {
                logger.error(e.getMessage(), e);
            }
        }
    }

    private void findDelayMail() {
        try {
            delay = null;
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DELAY_MAIL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                delay = Long.parseLong(param.getValor());
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    private String findTemplateMailEnvioBuscador() {
        String template = MailBusiness.TEMPLATE_MAIL_ENVIO_BUSCADOR;
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TEMPLATE_MAIL_ENVIO_BUSCADOR);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                template = param.getValor();
            }
        } catch (BusinessException bex) {
            logger.error(bex.getMessage(), bex);
        }

        return template;
    }

    private void sleep() {
        if (delay != null) {
            try {
                Thread.sleep(delay);
            } catch (InterruptedException e) {
                logger.error(e.getMessage(), e);
                Thread.currentThread().interrupt();
            }
        }
    }
}
