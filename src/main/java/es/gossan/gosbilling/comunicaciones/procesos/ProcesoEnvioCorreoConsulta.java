package es.gossan.gosbilling.comunicaciones.procesos;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Arrays;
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
import es.gossan.gosbilling.clientes.cc.bean.AdjuntoDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class ProcesoEnvioCorreoConsulta extends Thread {

    private final String TEMPLATE_MESSAGE = "envio_mail_buscador.vm";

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

        delay = null;

        if (!StringUtils.isBlank(mailNotificacion)) {
            mailBusiness = (IMailBusiness) ContextLoader.getCurrentWebApplicationContext().getBean(Constantes.ContextObjectName.MAIL_BUSINESS);
        }
        clienteMailBusiness = (IClienteMailBusiness) ContextLoader.getCurrentWebApplicationContext()
                .getBean(Constantes.ContextObjectName.MAIL_CLIENTE_BUSINESS);
        paramGSBusiness = (IParamGSBusiness) ContextLoader.getCurrentWebApplicationContext().getBean(Constantes.ContextObjectName.GS_PARAM_BUSINESS);
    }

    @Override
    public void run() {
        Map<String, String> param = new HashMap<String, String>();

        StringBuilder sbuild = new StringBuilder();

        try {
            ParamGSDTO paramgs = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DELAY_MAIL);
            if (paramgs != null && !StringUtils.isBlank(paramgs.getValor())) {
                try {
                    delay = Long.parseLong(paramgs.getValor());
                } catch (Exception ex) {
                    logger.warn(ex.getMessage(), ex);
                    delay = null;
                }
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }

        if (datos != null && !datos.isEmpty()) {
            MailDTO mdto = null;
            String template = TEMPLATE_MESSAGE;
            try {
                ParamGSDTO pdto;
                pdto = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TEMPLATE_MAIL_ENVIO_BUSCADOR);
                if (pdto != null && !StringUtils.isBlank(pdto.getValor())) {
                    template = pdto.getValor();
                }
                pdto = null;
            } catch (BusinessException bex) {
                logger.error(bex.getMessage(), bex);
            }
            for (Map<String, String> item : datos) {
                String mailCliente = item.get("MAIL");
                if (!StringUtils.isBlank(mailCliente)) {
                    // usar un mapa con los codigos de clientes procesados. para los abonados
                    try {
                        if (delay != null) {
                            try {
                                Thread.sleep(delay);
                            } catch (InterruptedException e) {
                                logger.error(e.getMessage(), e);
                            }
                        }
                        mdto = new MailDTO();

                        mdto.setTemplate(template);
                        mdto.setSubject(asunto);

                        String[] listMail = StringUtils.split(StringUtils.replace(mailCliente, ",", ";"), ";");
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
                        for (String key : item.keySet()) {
                            bodyParsed = StringUtils.replace(bodyParsed, "{" + key.trim() + "}", item.get(key));
                        }
                        param.put("body", bodyParsed);

                        if (adjuntos != null && !adjuntos.isEmpty()) {
                            AttachementDTO[] atdto = new AttachementDTO[adjuntos.size()];
                            int i = 0;
                            for (AdjuntoDTO e : adjuntos) {
                                atdto[i++] = new AttachementDTO(e.getName(), new ByteArrayInputStream(e.getData()));
                            }
                            clienteMailBusiness.sendMail(mdto, param, atdto);
                        } else {
                            clienteMailBusiness.sendMail(mdto, param);
                        }

                        sbuild.append(String.valueOf(mailCliente)).append(", ");
                    } catch (MailBusinessException e) {
                        logger.error(e.getMessage(), e);
                    }
                }
            }
        }

        if (sbuild != null)
            logger.info("LOG ENVIO: " + sbuild.toString());

        if (!StringUtils.isBlank(mailNotificacion)) {
            // notificar la finalización
            Map<String, String> valores = new HashMap<String, String>();
            valores.put("nombre_proceso", "Envío de Mail desde Consulta");
            valores.put("detalle_proceso", (sbuild.length() > 0 ? sbuild.substring(0, sbuild.length() - 2) : "-"));
            try {
                mailBusiness.sendMail(MailBusiness.TEMPLATE_PROCESO_FINALIZADO, "Gosbilling Envio Mails", Arrays.asList(mailNotificacion), valores);
            } catch (MailBusinessException e) {
                logger.error(e.getMessage(), e);
            }
        }
    }
}
