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
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.bean.AdjuntoDTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class ProcesoEnvioCorreoBusqueda extends Thread {

    private final String TEMPLATE_MESSAGE = "envio_mail_buscador.vm";

    private static Logger logger = Logger.getLogger(ProcesoEnvioCorreoBusqueda.class);
    private String mailNotificacion;
    private String smsNotificacion;
    private String asunto;
    private String cuerpo;
    private ClienteCCDTO filtroCliente = null;
    private AbonadosCCDTO filtroAbonado = null;
    private List<AdjuntoDTO> adjuntos = null;

    private Long delay = null;

    private IParamGSBusiness paramGSBusiness;
    private IMailBusiness mailBusiness;
    private IClienteMailBusiness clienteMailBusiness;
    private IClienteCCBusiness clienteCCBusiness = null;
    private IAbonadosCCBusiness abonadosCCBusiness = null;

    public ProcesoEnvioCorreoBusqueda(String asunto, String cuerpo, ClienteCCDTO filtroCliente, AbonadosCCDTO filtroAbonado, String mailNotificacion,
            String smsNotificacion, List<AdjuntoDTO> adjuntos) {
        this.asunto = asunto;
        this.cuerpo = cuerpo;
        this.filtroCliente = filtroCliente;
        this.filtroAbonado = filtroAbonado;
        this.mailNotificacion = mailNotificacion;
        this.smsNotificacion = smsNotificacion;
        this.adjuntos = adjuntos;

        delay = null;

        if (!StringUtils.isBlank(mailNotificacion)) {
            mailBusiness = (IMailBusiness) ContextLoader.getCurrentWebApplicationContext().getBean(Constantes.ContextObjectName.MAIL_BUSINESS);
        }
        clienteMailBusiness = (IClienteMailBusiness) ContextLoader.getCurrentWebApplicationContext()
                .getBean(Constantes.ContextObjectName.MAIL_CLIENTE_BUSINESS);
        paramGSBusiness = (IParamGSBusiness) ContextLoader.getCurrentWebApplicationContext().getBean(Constantes.ContextObjectName.GS_PARAM_BUSINESS);
        if (filtroCliente != null)
            clienteCCBusiness = (IClienteCCBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.CLIENTE_BUSINESS);
        if (filtroAbonado != null)
            abonadosCCBusiness = (IAbonadosCCBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.ABONADO_BUSINESS);
    }

    @Override
    public void run() {
        Map<String, String> param = new HashMap<String, String>();
        param.put("body", cuerpo);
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
            for (ClienteCCDTO item : clientes) {
                if (!StringUtils.isBlank(item.getTxtEmail())) {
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

                        String[] listMail = StringUtils.split(StringUtils.replace(item.getTxtEmail(), ",", ";"), ";");
                        if (listMail != null && listMail.length > 0) {
                            mdto.setMails(new ArrayList<>());
                            EmailValidator emv = EmailValidator.getInstance();
                            for (String sm : listMail) {
                                if (emv.validarMail(sm)) {
                                    mdto.getMails().add(sm);
                                }
                            }
                        }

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
                        sbuild.append(String.valueOf(item.getId())).append(", ");
                    } catch (MailBusinessException e) {
                        logger.error(e.getMessage(), e);
                    }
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
            MailDTO mdto = null;
            for (AbonadosCCDTO item : abonados) {
                if (item.getCliente() != null && item.getCliente().getId() != null && !StringUtils.isBlank(item.getCliente().getTxtEmail())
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
                        mdto = new MailDTO();
                        mdto.setTemplate(TEMPLATE_MESSAGE);
                        mdto.setSubject(asunto);

                        String[] listMail = StringUtils.split(StringUtils.replace(item.getCliente().getTxtEmail(), ",", ";"), ";");
                        if (listMail != null && listMail.length > 0) {
                            mdto.setMails(new ArrayList<>());
                            EmailValidator emv = EmailValidator.getInstance();
                            for (String sm : listMail) {
                                if (emv.validarMail(sm)) {
                                    mdto.getMails().add(sm);
                                }
                            }
                        }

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

                        sbuild.append(String.valueOf(item.getCliente().getId())).append(", ");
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
