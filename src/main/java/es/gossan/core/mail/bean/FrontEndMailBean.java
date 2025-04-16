package es.gossan.core.mail.bean;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.MailBusinessException;
import es.gossan.core.mail.business.ClienteMailBusiness;
import es.gossan.core.mail.business.IClienteMailBusiness;
import es.gossan.core.mail.business.IEnvioFacturasMailBusiness;
import es.gossan.core.mail.business.IMailBusiness;
import es.gossan.core.mail.business.MailBusiness;
import es.gossan.core.mail.dto.MailDTO;
import es.gossan.core.utils.Constantes;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.re.reporting.dto.FieldItemDTO;
import es.gossan.gosbilling.process.bean.ProcesoImpresionConfig;
import es.gossan.gosbilling.process.dto.PIConfigDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

public class FrontEndMailBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 742491046631452363L;

    private static Logger logger = Logger.getLogger(FrontEndMailBean.class);

    private IMailBusiness mailErrorBusiness;
    private IMailBusiness mailBusiness;
    private IClienteMailBusiness clienteMailBusiness;
    private IEnvioFacturasMailBusiness envioFacturasMailBusiness;
    private IParamGSBusiness paramGSBusiness;

    private String correoTest;
    private List<SelectItem> impresiones = null;
    private String selected = null;

    @Override
    public void init() {
        impresiones = new ArrayList<SelectItem>();
        ParamGSDTO param = null;
        SelectItem selectItem = null;
        try {
            ParamGSDTO aux = null;
            for (int x = 0; x < 500; x++) { // condición sin significado, la uso para evitar un bucle infinito.
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PROCESO_GENERADOR_IMPRESION.getKey() + String.valueOf(x));
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    aux = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PROCESO_GENERADOR_IMPRESION_XML.getKey() + String.valueOf(x));
                    if (aux != null && !StringUtils.isBlank(aux.getValor())) {
                        switch (aux.getTipo()) {
                            case MARCA_ESPECIAL:
                                selectItem = new SelectItem(FinalParamGSEnum.PROCESO_GENERADOR_IMPRESION_XML.getKey() + String.valueOf(x),
                                        param.getValor());
                                impresiones.add(selectItem);
                        }
                    }
                }
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }
    }

    public void lanzarGossanErrorMail(ActionEvent evt) {
        try {
            mailErrorBusiness.sendMailError(new BusinessException("Front End Test Mail", new Exception("Esto es una prueba")));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, "Correo Enviado"));
    }

    public void lanzarGossanNotifMail(ActionEvent evt) {
        if (!StringUtils.isBlank(correoTest)) {
            Map<String, String> valores = new HashMap<String, String>();
            valores.put("nombre_proceso", "Correo de notificacion de procesos");
            valores.put("detalle_proceso", "Prueba correo notificación");
            try {
                mailBusiness.sendMail(MailBusiness.TEMPLATE_PROCESO_FINALIZADO, "Gosbilling Envio Mails", Arrays.asList(correoTest), valores);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, "Correo Enviado"));
            } catch (MailBusinessException e) {
                logger.error(e.getMessage(), e);
            }
        }
    }

    public void lanzarClienteMailBuscador(ActionEvent evt) {
        MailDTO mdto = new MailDTO();
        mdto.setTemplate(ClienteMailBusiness.TEMPLATE_MAIL_ENVIO_BUSCADOR);
        mdto.setSubject("Prueba Envio desde buscador");
        mdto.setMails(Arrays.asList(correoTest));
        Map<String, String> param = new HashMap<String, String>();
        param.put("body", "<html><body><b>Esto es una prueba</b></body></html>");
        try {
            clienteMailBusiness.sendMail(mdto, param);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, "Correo Enviado"));
        } catch (MailBusinessException e) {
            logger.error(e.getMessage(), e);
        }
    }

    public void lanzarClienteMailAlarma(ActionEvent evt) {
        Map<String, String> param = new HashMap<String, String>();
        param.put(Constantes.Mail.Body.Alarmas.EMPRESA, "Empresa Test");
        param.put(Constantes.Mail.Body.Alarmas.SUBJECT_MAIL, "Asunto Alarma");
        param.put(Constantes.Mail.Body.Alarmas.BODY_MAIL, "Mensaje Alarma");
        MailDTO mdto = new MailDTO();
        mdto.setSubject("Asunto Alarma");
        mdto.setMails(Arrays.asList(correoTest));
        try {
            clienteMailBusiness.enviarAlarmas(mdto, param);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, "Correo Enviado"));
        } catch (MailBusinessException e) {
            logger.error(e.getMessage(), e);
        }
    }

    public void lanzarFacturaMail(ActionEvent evt) {

        try {
            if (!StringUtils.isBlank(selected)) {

                Properties javaMailProperties = null;
                Map<String, String> configMail = new HashMap<String, String>();
                Map<String, String> map = new HashMap<String, String>();
                ParamGSDTO param = paramGSBusiness.obtenerParametro(selected);

                if (param != null && !StringUtils.isBlank(param.getValor())) {

                    // Carga de configuración
                    PIConfigDTO pic = ProcesoImpresionConfig.parser.obtenerDatos(param.getValor());
                    if (pic.getControl() != null && !pic.getControl().isEmpty()) {
                        for (FieldItemDTO i : pic.getControl()) {
                            if (StringUtils.startsWith(i.getName(), ProcesoImpresionConfig.TOKEN_JAVA_MAIL_PROPERTIES)) {
                                if (javaMailProperties == null) {
                                    javaMailProperties = new Properties();
                                }
                                javaMailProperties.put(
                                        StringUtils.replace(i.getName(), ProcesoImpresionConfig.TOKEN_JAVA_MAIL_PROPERTIES, StringUtils.EMPTY),
                                        i.getValue());
                            } else {
                                configMail.put(i.getName(), i.getValue());
                            }
                        }
                    }

                    JavaMailSenderImpl mailSender = null;
                    String template = "";

                    try {
                        JavaMailSenderImpl temp = new JavaMailSenderImpl();
                        temp.setHost(configMail.get(Constantes.Mail.Config.HOST));
                        temp.setPort(Integer.parseInt(configMail.get(Constantes.Mail.Config.PORT)));
                        temp.setUsername(configMail.get(Constantes.Mail.Config.USER));
                        temp.setPassword(configMail.get(Constantes.Mail.Config.PASS));
                        if (configMail.containsKey(Constantes.Mail.Config.PROTOCOLO)) {
                            temp.setProtocol(configMail.get(Constantes.Mail.Config.PROTOCOLO));
                        } else {
                            temp.setProtocol(configMail.get(Constantes.Mail.Config.STMP));
                        }
                        if (configMail.containsKey(Constantes.Mail.Config.DEFAULT_ENCODING)) {
                            temp.setDefaultEncoding(configMail.get(Constantes.Mail.Config.DEFAULT_ENCODING));
                        }

                        if (configMail.containsKey(Constantes.Mail.Config.TEMPLATE)) {
                            template = configMail.get(Constantes.Mail.Config.TEMPLATE);
                        }

                        if (javaMailProperties != null && !javaMailProperties.isEmpty()) {
                            if (temp.getJavaMailProperties() == null) {
                                temp.setJavaMailProperties(javaMailProperties);
                            } else {
                                temp.setJavaMailProperties(javaMailProperties);
                            }
                        }
                        mailSender = temp;
                    } catch (Exception ex) {
                        logger.error(ex.getMessage(), new BusinessException(ex.getMessage(), ex));
                    }

                    // Envío

                    String asunto = Constantes.Mail.Config.ASUNTO_DEFAULT;
                    if (configMail.containsKey(Constantes.Mail.Config.ASUNTO)) {
                        asunto = configMail.get(Constantes.Mail.Config.ASUNTO);
                    }

                    GregorianCalendar gc = new GregorianCalendar();
                    String mesaniotxt = UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MONTH_ + String.valueOf(gc.get(GregorianCalendar.MONTH))) + " "
                            + String.valueOf(gc.get(GregorianCalendar.YEAR));

                    map.put(Constantes.Mail.Body.Facturas.EMPRESA, "EMPRESA TEST");
                    map.put(Constantes.Mail.Body.Facturas.ADOBE_LOGO, "adobe.jpg");
                    map.put(Constantes.Mail.Body.Facturas.MES_ANIO, "01-13");
                    map.put(Constantes.Mail.Body.Facturas.MES_ANIO_TXT, mesaniotxt);

                    envioFacturasMailBusiness.enviarFacturas(mailSender, configMail, template, asunto, Arrays.asList(correoTest), map);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, "Correo Enviado"));
                }
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    /**
     * @return the mailBusiness
     */
    public IMailBusiness getMailBusiness() {
        return mailBusiness;
    }

    /**
     * @param mailBusiness
     *            the mailBusiness to set
     */
    public void setMailBusiness(IMailBusiness mailBusiness) {
        this.mailBusiness = mailBusiness;
    }

    /**
     * @return the clienteMailBusiness
     */
    public IClienteMailBusiness getClienteMailBusiness() {
        return clienteMailBusiness;
    }

    /**
     * @param clienteMailBusiness
     *            the clienteMailBusiness to set
     */
    public void setClienteMailBusiness(IClienteMailBusiness clienteMailBusiness) {
        this.clienteMailBusiness = clienteMailBusiness;
    }

    /**
     * @return the envioFacturasMailBusiness
     */
    public IEnvioFacturasMailBusiness getEnvioFacturasMailBusiness() {
        return envioFacturasMailBusiness;
    }

    /**
     * @param envioFacturasMailBusiness
     *            the envioFacturasMailBusiness to set
     */
    public void setEnvioFacturasMailBusiness(IEnvioFacturasMailBusiness envioFacturasMailBusiness) {
        this.envioFacturasMailBusiness = envioFacturasMailBusiness;
    }

    /**
     * @return the paramGSBusiness
     */
    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    /**
     * @param paramGSBusiness
     *            the paramGSBusiness to set
     */
    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    /**
     * @return the impresiones
     */
    public List<SelectItem> getImpresiones() {
        return impresiones;
    }

    /**
     * @param impresiones
     *            the impresiones to set
     */
    public void setImpresiones(List<SelectItem> impresiones) {
        this.impresiones = impresiones;
    }

    /**
     * @return the correoTest
     */
    public String getCorreoTest() {
        return correoTest;
    }

    /**
     * @param correoTest
     *            the correoTest to set
     */
    public void setCorreoTest(String correoTest) {
        this.correoTest = correoTest;
    }

    /**
     * @return the selected
     */
    public String getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(String selected) {
        this.selected = selected;
    }

    public IMailBusiness getMailErrorBusiness() {
        return mailErrorBusiness;
    }

    public void setMailErrorBusiness(IMailBusiness mailErrorBusiness) {
        this.mailErrorBusiness = mailErrorBusiness;
    }

}
