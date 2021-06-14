package es.gossan.gosbilling.comunicaciones.procesos;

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
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mail.business.IMailBusiness;
import es.gossan.core.mail.business.MailBusiness;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.sms.cc.business.ISMSFacade;
import es.gossan.gosbilling.sms.cc.dto.SMSDTO;

public class ProcesoEnvioSMSConsulta extends Thread {

    private static Logger logger = Logger.getLogger(ProcesoEnvioSMSConsulta.class);
    private String cuerpo;
    private String mailNotificacion = null;
    private String smsNotificacion = null;

    private Long delay = null;

    private IParamGSBusiness paramGSBusiness;
    private ISMSFacade smsFacade = null;
    private IMailBusiness mailBusiness = null;
    private List<Map<String, String>> datos;

    public ProcesoEnvioSMSConsulta(String cuerpo, String mailNotificacion, List<Map<String, String>> datos) {
        this.cuerpo = cuerpo;
        this.mailNotificacion = mailNotificacion;
        this.datos = datos;

        delay = null;

        if (!StringUtils.isBlank(mailNotificacion)) {
            mailBusiness = (IMailBusiness) ContextLoader.getCurrentWebApplicationContext().getBean(Constantes.ContextObjectName.MAIL_BUSINESS);
        }
        paramGSBusiness = (IParamGSBusiness) ContextLoader.getCurrentWebApplicationContext().getBean(Constantes.ContextObjectName.GS_PARAM_BUSINESS);
        smsFacade = (ISMSFacade) ContextLoader.getCurrentWebApplicationContext().getBean(Constantes.ContextObjectName.SMS_FACADE);
    }

    @Override
    public void run() {
        StringBuilder sbuild = new StringBuilder();

        try {
            ParamGSDTO paramgs = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DELAY_SMS);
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

            List<String> telefono = null;
            for (Map<String, String> item : datos) {
                String telefRegistro = item.get("TELEFONO");
                if (!StringUtils.isBlank(telefRegistro)) {
                    // usar un mapa con los codigos de clientes procesados. para los abonados
                    try {
                        if (delay != null) {
                            try {
                                Thread.sleep(delay);
                            } catch (InterruptedException e) {
                                logger.error(e.getMessage(), e);
                            }
                        }

                        telefono = new ArrayList<String>();

                        telefRegistro = StringUtils.replace(StringUtils.replace(telefRegistro, " ", ""), "-", "");
                        if (!StringUtils.isBlank(telefRegistro)) {
                            String[] st = StringUtils.split(StringUtils.replace(telefRegistro, ",", ";"), ";");
                            // telefono = "";
                            for (String ele : st) {
                                ele = StringUtils.trim(ele);
                                if (UtilsEnum.instance.esTelefonoMovil(ele)) {
                                    telefono.add(ele);
                                    break;
                                }
                            }
                        }

                        if (!telefono.isEmpty()) {

                            SMSDTO sms = new SMSDTO();
                            String bodyParsed = cuerpo;
                            for (String key : item.keySet()) {
                                bodyParsed = StringUtils.replace(bodyParsed, "{" + key.trim() + "}", item.get(key));
                            }
                            sms.setMensaje(bodyParsed);

                            for (String ntelf : telefono) {
                                sms.setDestinatario(ntelf);
                                smsFacade.enviar(sms);
                            }
                            sbuild.append(String.valueOf(telefRegistro)).append(", ");
                        }
                    } catch (BusinessException | RuleException e) {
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
            valores.put("nombre_proceso", "Envío de Mail desde Buscador");
            valores.put("detalle_proceso", smsNotificacion + " " + (sbuild.length() > 0 ? sbuild.substring(0, sbuild.length() - 2) : "-"));
            try {
                mailBusiness.sendMail(MailBusiness.TEMPLATE_PROCESO_FINALIZADO, "Gosbilling Envio Mails", Arrays.asList(mailNotificacion), valores);
            } catch (MailBusinessException e) {
                logger.error(e.getMessage(), e);
            }
        }
    }
}
