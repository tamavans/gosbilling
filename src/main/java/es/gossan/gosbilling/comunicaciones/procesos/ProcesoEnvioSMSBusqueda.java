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
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.sms.cc.business.ISMSFacade;
import es.gossan.gosbilling.sms.cc.dto.SMSDTO;

public class ProcesoEnvioSMSBusqueda extends Thread {

    private static Logger logger = Logger.getLogger(ProcesoEnvioSMSBusqueda.class);
    private String cuerpo;
    private ClienteCCDTO filtroCliente = null;
    private AbonadosCCDTO filtroAbonado = null;
    private String mailNotificacion = null;
    private String smsNotificacion = null;

    private Long delay = null;

    private IParamGSBusiness paramGSBusiness;
    private IClienteCCBusiness clienteCCBusiness = null;
    private IAbonadosCCBusiness abonadosCCBusiness = null;
    private ISMSFacade smsFacade = null;
    private IMailBusiness mailBusiness = null;

    public ProcesoEnvioSMSBusqueda(String cuerpo, ClienteCCDTO filtroCliente, AbonadosCCDTO filtroAbonado, String mailNotificacion,
            String smsNotificacion) {
        this.cuerpo = cuerpo;
        this.filtroCliente = filtroCliente;
        this.filtroAbonado = filtroAbonado;

        delay = null;

        this.mailNotificacion = mailNotificacion;
        this.smsNotificacion = smsNotificacion;

        delay = null;

        if (!StringUtils.isBlank(mailNotificacion)) {
            mailBusiness = (IMailBusiness) ContextLoader.getCurrentWebApplicationContext().getBean(Constantes.ContextObjectName.MAIL_BUSINESS);
        }
        paramGSBusiness = (IParamGSBusiness) ContextLoader.getCurrentWebApplicationContext().getBean(Constantes.ContextObjectName.GS_PARAM_BUSINESS);
        smsFacade = (ISMSFacade) ContextLoader.getCurrentWebApplicationContext().getBean(Constantes.ContextObjectName.SMS_FACADE);
        if (filtroCliente != null) {
            clienteCCBusiness = (IClienteCCBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.CLIENTE_BUSINESS);
            abonadosCCBusiness = (IAbonadosCCBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.ABONADO_BUSINESS);
        }
        if (filtroAbonado != null)
            abonadosCCBusiness = (IAbonadosCCBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.ABONADO_BUSINESS);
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
        List<ClienteCCDTO> clientes = null;
        if (filtroCliente != null) {
            try {
                filtroCliente.setLimiteResultados(null);
                clientes = clienteCCBusiness.threadFind(filtroCliente);
            } catch (Exception ex) {
                clientes = null;
                logger.error(ex.getMessage(), ex);
            }
        }
        if (clientes != null && !clientes.isEmpty()) {

            ParamGSDTO pdto = null;
            try {
                pdto = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SMS_BUSCADOR_ADD_ABONADO);
            } catch (Exception ex) {
                pdto = null;
            }
            boolean anadirAbonados = pdto != null && !StringUtils.isBlank(pdto.getValor());
            pdto = null;

            List<String> telefono = null;
            String aux = null;
            for (ClienteCCDTO item : clientes) {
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
                    aux = "";
                    if (!StringUtils.isEmpty(item.getTxtNumtelf1())) {
                        aux = StringUtils.trim(item.getTxtNumtelf1());
                    }
                    if (!StringUtils.isEmpty(item.getTxtNumtelf2())) {
                        aux += ";" + StringUtils.trim(item.getTxtNumtelf2());
                    }

                    aux = StringUtils.replace(StringUtils.replace(aux, " ", ""), "-", "");
                    if (!StringUtils.isBlank(aux)) {
                        String[] st = StringUtils.split(StringUtils.replace(aux, ",", ";"), ";");
                        // telefono = "";
                        for (String ele : st) {
                            ele = StringUtils.trim(ele);
                            if (UtilsEnum.instance.esTelefonoMovil(ele)) {
                                telefono.add(ele);
                                break;
                            }
                        }
                    }

                    if (anadirAbonados) {
                        List<String> abonadosTelefonos = abonadosCCBusiness.obtenerAbonadosTelefonos(new AbonadosCCDTO().setClienteObject(item));
                        if (abonadosTelefonos != null) {
                            for (String t : abonadosTelefonos)
                                telefono.add(t);
                        }
                    }

                    if (!telefono.isEmpty()) {

                        SMSDTO sms = new SMSDTO();
                        sms.setCliente(item.getName());
                        sms.setMensaje(this.cuerpo);
                        for (String ntelf : telefono) {
                            sms.setDestinatario(ntelf);
                            smsFacade.enviar(sms);
                        }
                        sbuild.append(String.valueOf(item.getId())).append(", ");
                    }
                } catch (BusinessException | RuleException e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }

        List<AbonadosCCDTO> abonados = null;
        if (filtroAbonado != null) {
            filtroAbonado.setLimiteQuery(null);
            try {
                abonados = abonadosCCBusiness.threadFindGranular(filtroAbonado);
            } catch (Exception ex) {
                abonados = null;
                logger.error(ex.getMessage(), ex);
            }
        }
        Map<Long, Boolean> notificados = new HashMap<Long, Boolean>();
        if (abonados != null && !abonados.isEmpty()) {
            String aux = "";
            List<String> telefono = null;
            for (AbonadosCCDTO item : abonados) {
                if (item.getCliente() != null && item.getCliente().getId() != null
                        && (!StringUtils.isBlank(item.getCliente().getTxtNumtelf1()) || !StringUtils.isBlank(item.getCliente().getTxtNumtelf2()))
                        && !notificados.containsKey(item.getCliente().getId())) {
                    notificados.put(item.getCliente().getId(), Boolean.TRUE);
                    try {
                        if (delay != null) {
                            try {
                                Thread.sleep(delay);
                            } catch (InterruptedException e) {
                                logger.error(e.getMessage(), e);
                            }
                        }

                        telefono = new ArrayList<>();
                        aux = "";
                        if (!StringUtils.isEmpty(item.getCliente().getTxtNumtelf1())) {
                            aux = StringUtils.trim(item.getCliente().getTxtNumtelf1());
                        }
                        if (!StringUtils.isEmpty(item.getCliente().getTxtNumtelf2())) {
                            aux += ";" + StringUtils.trim(item.getCliente().getTxtNumtelf2());
                        }

                        aux = StringUtils.replace(StringUtils.replace(aux, " ", ""), "-", "");
                        if (!StringUtils.isBlank(aux)) {
                            String[] st = StringUtils.split(StringUtils.replace(aux, ",", ";"), ";");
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
                            sms.setCliente(item.getName());
                            sms.setMensaje(this.cuerpo);
                            for (String ntlef : telefono) {
                                sms.setDestinatario(ntlef);
                                smsFacade.enviar(sms);
                            }
                            sbuild.append(String.valueOf(item.getId())).append(", ");
                        }

                        sbuild.append(String.valueOf(item.getCliente().getId())).append(", ");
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
