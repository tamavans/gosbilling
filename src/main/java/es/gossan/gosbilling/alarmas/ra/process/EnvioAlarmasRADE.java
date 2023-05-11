package es.gossan.gosbilling.alarmas.ra.process;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.codehaus.jackson.map.ObjectMapper;
import org.codehaus.jackson.type.TypeReference;

import es.gossan.core.jsf.validator.EmailValidator;
import es.gossan.core.mail.business.IClienteMailBusiness;
import es.gossan.core.mail.dto.AttachementDTO;
import es.gossan.core.mail.dto.MailDTO;
import es.gossan.core.mapper.SessionProfileEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.bean.ExternalContextBean;
import es.gossan.gosbilling.alarmas.ra.bean.TiposAlarmasEnum;
import es.gossan.gosbilling.alarmas.ra.business.IAlarmasRABusiness;
import es.gossan.gosbilling.alarmas.ra.dto.AlarmaBoolEjecutadoEnum;
import es.gossan.gosbilling.alarmas.ra.dto.AlarmasRADTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.sms.cc.business.ISMSFacade;
import es.gossan.gosbilling.sms.cc.dto.SMSDTO;

/**
 * El objeto es leer alamarmas pendiente de notificacion y ejecutarlas. no importará el contenido de las alaramas. Entiende que el texto de la alarma
 * viene finalizado.
 * 
 * @author jmsanchezmartagon
 *
 */
public class EnvioAlarmasRADE extends ExternalContextBean {

    /**
     * serila uid
     */
    private static final long serialVersionUID = 4780427767475158071L;
    public static final String PREFIJO_SMSTO = "smsto:";
    public static final String PREFIJO_MAILTO = "mailto:";

    private static final Logger logger = Logger.getLogger(EnvioAlarmasRADE.class);

    private IParamGSBusiness paramGSBusiness;
    private IAlarmasRABusiness alarmasRABusiness;
    private IClienteMailBusiness clienteMailBusiness;
    private ISMSFacade smsFacade;

    public EnvioAlarmasRADE() {
    }

    @Override
    public void init() {
    }

    public void run() {
        for (SessionProfileEnum item : SessionProfileEnum.values()) {
            if (item.isActive()) {
                try {
                    paramGSBusiness = (IParamGSBusiness) obtenerSpringObject(Constantes.ContextSHDObjectName.SHD_PARAMGS_BUSINESS, item);
                    alarmasRABusiness = (IAlarmasRABusiness) obtenerSpringObject(Constantes.ContextSHDObjectName.SHD_ALARMASRA_BUSINESS, item);
                    smsFacade = (ISMSFacade) obtenerSpringObject(Constantes.ContextSHDObjectName.SHD_SMSFACADE_BUSINESS, item);
                    clienteMailBusiness = (IClienteMailBusiness) obtenerSpringObject(Constantes.ContextSHDObjectName.SHD_CLIENTEMAIL_BUSINESS, item);

                    doAction();
                } catch (Exception ex) {
                    logger.error("Error en EnvioAlarmas " + item.name() + " : " + ex.getMessage());
                }
            }
        }
    }

    private void doAction() {

        List<AlarmasRADTO> alarmas = null;
        try {
            AlarmasRADTO filtro = new AlarmasRADTO();
            filtro.setCodTipAlarma(TiposAlarmasEnum.NOTIFICACION.getValue());
            filtro.setBoolEjecutadoEnum(AlarmaBoolEjecutadoEnum.SIN_PROCESAR);
            alarmas = alarmasRABusiness.find(filtro);
            filtro = null;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        if (alarmas != null && !alarmas.isEmpty()) {
            boolean aProcesada = false;
            String empresa = null;
            Long delayMail = null;
            Long delaySMS = null;

            try {
                ParamGSDTO p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOMBRE_EMPRESA);
                if (p != null && !StringUtils.isBlank(p.getValor())) {
                    empresa = p.getValor();
                }
                if (StringUtils.isBlank(empresa)) {
                    empresa = "";
                }
                p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DELAY_MAIL);
                if (p != null && !StringUtils.isBlank(p.getValor())) {
                    try {
                        delayMail = Long.parseLong(p.getValor());
                    } catch (Exception ex) {
                        delayMail = null;
                    }
                }
                p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DELAY_SMS);
                if (p != null && !StringUtils.isBlank(p.getValor())) {
                    try {
                        delaySMS = Long.parseLong(p.getValor());
                    } catch (Exception ex) {
                        delaySMS = null;
                    }
                }
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            }

            for (AlarmasRADTO a : alarmas) {
                aProcesada = false;
                if (StringUtils.startsWithIgnoreCase(a.getTxtDirmail(), PREFIJO_SMSTO)) {
                    String tlef = StringUtils.substringAfter(a.getTxtDirmail(), PREFIJO_SMSTO);
                    try {
                        if (UtilsEnum.instance.esTelefono(tlef)) {
                            smsFacade.enviar(new SMSDTO().setCertificadoObject(false).setDestinatarioObject(tlef).setMensajeObject(a.getTxtTexto()));
                            aProcesada = true;
                        }
                    } catch (Exception ex) {
                        logger.error(ex.getMessage(), ex);
                    }
                    if (delaySMS != null) {
                        try {
                            Thread.sleep(delaySMS);
                        } catch (Exception e) {
                            logger.error(e.getMessage(), e);
                        }
                    }
                } else {
                    if (StringUtils.startsWithIgnoreCase(a.getTxtDirmail(), PREFIJO_MAILTO)) {
                        try {
                            MailDTO mdto = new MailDTO();
                            Map<String, String> map = new HashMap<>();

                            mdto.setSubject(a.getTxtSubject());
                            map.put(Constantes.Mail.Body.Alarmas.SUBJECT_MAIL, a.getTxtSubject());

                            try {
                                Map<String, String> jsonMap = new ObjectMapper().readValue(a.getTxtTexto().getBytes(),
                                        new TypeReference<Map<String, String>>() {
                                        });
                                if (jsonMap != null && !jsonMap.isEmpty()) {
                                    for (Entry<String, String> e : jsonMap.entrySet()) {
                                        map.put(e.getKey(), e.getValue());
                                    }
                                    if (jsonMap.containsKey(Constantes.Mail.Config.TEMPLATE))
                                        mdto.setTemplate(jsonMap.get(Constantes.Mail.Config.TEMPLATE));
                                }
                            } catch (Exception ex) {
                                map.put(Constantes.Mail.Body.Alarmas.BODY_MAIL, a.getTxtTexto());
                            }

                            map.put(Constantes.Mail.Body.Alarmas.EMPRESA, empresa);

                            EmailValidator emv = EmailValidator.getInstance();
                            mdto.setMails(new ArrayList<>());
                            for (String mail : StringUtils
                                    .split(StringUtils.replace(StringUtils.substringAfter(a.getTxtDirmail(), PREFIJO_MAILTO), ",", ";"), ";")) {
                                if (emv.validarMail(mail))
                                    mdto.getMails().add(mail);
                            }

                            if (!mdto.getMails().isEmpty()) {
                                clienteMailBusiness.sendMail(mdto, map, new AttachementDTO[] {});
                                aProcesada = true;
                            }

                        } catch (Exception ex) {
                            logger.error(ex.getMessage(), ex);
                        }

                        if (delayMail != null) {
                            try {
                                Thread.sleep(delayMail);
                            } catch (Exception e) {
                                logger.error(e.getMessage(), e);
                            }
                        }
                    }
                }

                if (aProcesada) {
                    try {
                        alarmasRABusiness.updateProcesoEnvioAlarmaCliente(a);
                    } catch (Exception ex) {
                        logger.error(ex.getMessage(), ex);
                    }
                }
            }
        }

    }

}
