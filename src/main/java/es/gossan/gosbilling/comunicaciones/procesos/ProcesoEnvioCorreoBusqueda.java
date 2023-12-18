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
import es.gossan.core.mail.business.ConfigMailDTO;
import es.gossan.core.mail.business.IClienteMailBusiness;
import es.gossan.core.mail.business.IConfigMailBusiness;
import es.gossan.core.mail.business.IMailBusiness;
import es.gossan.core.mail.business.MailBusiness;
import es.gossan.core.mail.dto.AttachementDTO;
import es.gossan.core.mail.dto.MailDTO;
import es.gossan.core.utils.UtilsEnum;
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

    private static Logger logger = Logger.getLogger(ProcesoEnvioCorreoBusqueda.class);
    private String mailNotificacion;
    private String smsNotificacion;
    private String asunto;
    private String cuerpo;
    private ClienteCCDTO filtroCliente = null;
    private AbonadosCCDTO filtroAbonado = null;
    private List<AdjuntoDTO> adjuntos = null;

    private IParamGSBusiness paramGSBusiness;
    private IMailBusiness mailBusiness;
    private IClienteMailBusiness clienteMailBusiness;
    private IClienteCCBusiness clienteCCBusiness = null;
    private IAbonadosCCBusiness abonadosCCBusiness = null;
    private IConfigMailBusiness configMailBusiness;

    public ProcesoEnvioCorreoBusqueda(String asunto, String cuerpo, ClienteCCDTO filtroCliente, AbonadosCCDTO filtroAbonado, String mailNotificacion,
            String smsNotificacion, List<AdjuntoDTO> adjuntos) {
        this.asunto = asunto;
        this.cuerpo = cuerpo;
        this.filtroCliente = filtroCliente;
        this.filtroAbonado = filtroAbonado;
        this.mailNotificacion = mailNotificacion;
        this.smsNotificacion = smsNotificacion;
        this.adjuntos = adjuntos;

        if (!StringUtils.isBlank(mailNotificacion)) {
            mailBusiness = (IMailBusiness) ContextLoader.getCurrentWebApplicationContext().getBean(Constantes.ContextObjectName.MAIL_BUSINESS);
        }

        clienteMailBusiness = (IClienteMailBusiness) ContextLoader.getCurrentWebApplicationContext()
                .getBean(Constantes.ContextObjectName.MAIL_CLIENTE_BUSINESS);

        paramGSBusiness = (IParamGSBusiness) ContextLoader.getCurrentWebApplicationContext().getBean(Constantes.ContextObjectName.GS_PARAM_BUSINESS);

        if (filtroCliente != null) {
            clienteCCBusiness = (IClienteCCBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.CLIENTE_BUSINESS);
        }

        if (filtroAbonado != null) {
            abonadosCCBusiness = (IAbonadosCCBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.ABONADO_BUSINESS);
        }

        configMailBusiness = (IConfigMailBusiness) ContextLoader.getCurrentWebApplicationContext()
                .getBean(Constantes.ContextObjectName.CONFIG_MAIL_BUSINESS);
    }

    @Override
    public void run() {
        Map<String, String> paramsMail = new HashMap<>();
        paramsMail.put("body", cuerpo);
        StringBuilder sbuild = new StringBuilder();
        Long delay = null;
        String template = null;

        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DELAY_MAIL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                delay = Long.parseLong(param.getValor());
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TEMPLATE_MAIL_ENVIO_BUSCADOR);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                template = param.getValor();
            } else {
                logger.info(String.format("Falta parámetro %s", FinalParamGSEnum.TEMPLATE_MAIL_ENVIO_BUSCADOR));
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }

        // Si template es vacío no podemos seguir.
        if (StringUtils.isBlank(template)) {
            return;
        }

        List<ClienteCCDTO> listClientes = null;
        if (filtroCliente != null) {
            filtroCliente.setLimiteResultados(null);
            try {
                listClientes = clienteCCBusiness.threadFind(filtroCliente);
            } catch (Exception ex) {
                listClientes = null;
                logger.error(ex.getMessage(), ex);
            }
        }

        if (listClientes != null && !listClientes.isEmpty()) {

            MailDTO mail = null;

            for (ClienteCCDTO clienteLoop : listClientes) {

                if (!StringUtils.isBlank(clienteLoop.getTxtEmail())) {

                    try {
                        if (delay != null) {
                            try {
                                Thread.sleep(delay);
                            } catch (InterruptedException e) {
                                logger.error(e.getMessage(), e);
                                Thread.currentThread().interrupt();
                            }
                        }

                        mail = new MailDTO();
                        mail.setTemplate(template);
                        mail.setSubject(asunto);

                        String[] listMail = UtilsEnum.instance.tokenizer(clienteLoop.getTxtEmail());
                        if (listMail != null && listMail.length > 0) {
                            mail.setMails(new ArrayList<>());
                            EmailValidator emv = EmailValidator.getInstance();
                            for (String sm : listMail) {
                                if (emv.validarMail(sm)) {
                                    mail.getMails().add(sm);
                                }
                            }
                        }

                        ConfigMailDTO configMail = configMailBusiness.ofCliente(clienteLoop);

                        if (configMail != null) {
                            clienteMailBusiness.inicializarJavaMail(configMail.getConfig(), configMail.getProperties());
                        }

                        if (adjuntos != null && !adjuntos.isEmpty()) {
                            AttachementDTO[] attachements = new AttachementDTO[adjuntos.size()];
                            int i = 0;
                            for (AdjuntoDTO adjunto : adjuntos) {
                                attachements[i++] = new AttachementDTO(adjunto.getName(), new ByteArrayInputStream(adjunto.getData()));
                            }
                            clienteMailBusiness.sendMail(mail, paramsMail, attachements);
                        } else {
                            clienteMailBusiness.sendMail(mail, paramsMail);
                        }

                        sbuild.append(String.valueOf(clienteLoop.getId())).append(", ");
                    } catch (Exception e) {
                        logger.error(e.getMessage(), e);
                    }
                }
            }
        }

        List<AbonadosCCDTO> listAbonados = null;
        if (filtroAbonado != null) {
            filtroAbonado.setLimiteQuery(null);
            try {
                listAbonados = abonadosCCBusiness.threadFindGranular(filtroAbonado);
            } catch (Exception ex) {
                listAbonados = null;
                logger.error(ex.getMessage(), ex);
            }
        }

        Map<Long, Boolean> clientesNotificados = new HashMap<>();

        if (listAbonados != null && !listAbonados.isEmpty()) {

            MailDTO mail = null;

            for (AbonadosCCDTO abonadoLoop : listAbonados) {

                if (abonadoLoop.getCliente() != null //
                        && abonadoLoop.getCliente().getId() != null //
                        && !StringUtils.isBlank(abonadoLoop.getCliente().getTxtEmail()) //
                        && !clientesNotificados.containsKey(abonadoLoop.getCliente().getId())) {

                    clientesNotificados.put(abonadoLoop.getCliente().getId(), Boolean.TRUE);

                    try {
                        if (delay != null) {
                            try {
                                Thread.sleep(delay);
                            } catch (InterruptedException e) {
                                logger.error(e.getMessage(), e);
                                Thread.currentThread().interrupt();
                            }
                        }

                        mail = new MailDTO();
                        mail.setTemplate(template);
                        mail.setSubject(asunto);

                        String[] listMail = UtilsEnum.instance.tokenizer(abonadoLoop.getCliente().getTxtEmail());
                        if (listMail != null && listMail.length > 0) {
                            mail.setMails(new ArrayList<>());
                            EmailValidator emv = EmailValidator.getInstance();
                            for (String sm : listMail) {
                                if (emv.validarMail(sm)) {
                                    mail.getMails().add(sm);
                                }
                            }
                        }

                        ConfigMailDTO configMail = configMailBusiness.ofCliente(abonadoLoop.getCliente());

                        if (configMail != null) {
                            clienteMailBusiness.inicializarJavaMail(configMail.getConfig(), configMail.getProperties());
                        }

                        if (adjuntos != null && !adjuntos.isEmpty()) {
                            AttachementDTO[] attachements = new AttachementDTO[adjuntos.size()];
                            int i = 0;
                            for (AdjuntoDTO adjunto : adjuntos) {
                                attachements[i++] = new AttachementDTO(adjunto.getName(), new ByteArrayInputStream(adjunto.getData()));
                            }
                            clienteMailBusiness.sendMail(mail, paramsMail, attachements);
                        } else {
                            clienteMailBusiness.sendMail(mail, paramsMail);
                        }

                        sbuild.append(String.valueOf(abonadoLoop.getCliente().getId())).append(", ");
                    } catch (Exception e) {
                        logger.error(e.getMessage(), e);
                    }
                }
            }
        }

        if (sbuild != null)
            logger.info("LOG ENVIO: " + sbuild.toString());

        if (!StringUtils.isBlank(mailNotificacion)) {
            // notificar la finalización
            Map<String, String> valores = new HashMap<>();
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
