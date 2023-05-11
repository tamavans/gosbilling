package es.gossan.gosbilling.process.bean;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.HttpStatus;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.impl.conn.PoolingClientConnectionManager;
import org.apache.http.params.HttpConnectionParams;
import org.apache.log4j.Logger;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.web.context.ContextLoader;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.MailBusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.validator.EmailValidator;
import es.gossan.core.mail.business.IEnvioFacturasMailBusiness;
import es.gossan.core.mail.business.IMailBusiness;
import es.gossan.core.mail.dto.AttachementDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.business.IClienteAtributoCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteAtributoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.facturas.bi.business.IClientesBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IFacturaBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IFacturaConceptoBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.gosbilling.facturas.impresion.OrigenPeticionEnum;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.process.personalizacion.bean.IProcesoImpresionParametros;
import es.gossan.gosbilling.process.personalizacion.bean.ProcesoImpresionParametrosDefecto;
import es.gossan.gosbilling.process.personalizacion.bean.ProcesoImpresionParametrosEstabanell;

public class ProcesoImpresionFactura extends Thread {

    private static final String FORMATO_MM_YY = "MM-yy";

    private static final Logger logger = Logger.getLogger(ProcesoImpresionFactura.class);

    public static final String FLAG_PROCESO_ARRANCADO = "impresionMailProceso";

    private Map<String, Object> context;
    private IMailBusiness mailBusiness;
    private IEnvioFacturasMailBusiness envioFacturasMailBusiness;
    private IParamGSBusiness paramGSBusiness;
    private JavaMailSender mailSender;
    private IClienteAtributoCCBusiness clienteAtributoCCBusiness;
    private IClientesBIBusiness clientesBIBusiness;
    private IFacturaBIBusiness facturaBIBusiness;
    private IFacturaConceptoBIBusiness facturaConceptosBIBusiness;
    private IProcesoImpresionParametros procesoImpresionParametros;

    private Map<String, String> configMail;

    private String mailNotificacion;
    private String empresa;
    private String adobeLogo;
    private String nombreFactura;
    private String template;
    private boolean ponerFecha = false;

    private List<FacturaBIDTO> list = null;
    private List<FacturaBIDTO> facturasErrores = null;

    // fichero de log
    private String fileLog;
    private GosUser username;

    private final String urlFile;
    private Long delay = null;
    private String tokenInfo = "";

    public ProcesoImpresionFactura(Map<String, String> configMail, Properties javaMailProperties, String email, String fileName, String urlFile,
            Map<String, Object> context, List<FacturaBIDTO> list, boolean envioMasivo) {

        this.context = context;
        this.mailNotificacion = email;

        if (ContextLoader.getCurrentWebApplicationContext() != null) {
            if (!StringUtils.isBlank(this.mailNotificacion)) {
                mailBusiness = (IMailBusiness) ContextLoader.getCurrentWebApplicationContext().getBean(Constantes.ContextObjectName.MAIL_BUSINESS);
            }
            envioFacturasMailBusiness = (IEnvioFacturasMailBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.MAIL_ENVIO_FACTURA_BUSINESS);
            paramGSBusiness = (IParamGSBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.GS_PARAM_BUSINESS);
            clienteAtributoCCBusiness = (IClienteAtributoCCBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.CLIENTE_ATRIBUTO_BUSINESS);
            clientesBIBusiness = (IClientesBIBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.CLIENTE_BI_BUSINESS);
            facturaBIBusiness = (IFacturaBIBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.FACTURAS_BUSINESS);
            facturaConceptosBIBusiness = (IFacturaConceptoBIBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.FACTURAS_CONCEPTOS_BUSINESS);
        }

        if (configMail.containsKey(Constantes.Mail.Config.Facturas.ORIGEN_PETICION)) {
            this.urlFile = urlFile + "&origenPeticion=" + configMail.get(Constantes.Mail.Config.Facturas.ORIGEN_PETICION) + "&GetBill=";
        } else {
            this.urlFile = urlFile + "&origenPeticion=" + OrigenPeticionEnum.SIN_DEFINIR.getValor() + "&GetBill=";
        }

        this.list = list;

        ParamGSDTO param = null;
        if (paramGSBusiness != null) {
            try {
                if (configMail.containsKey(FinalParamGSEnum.NOMBRE_EMPRESA.getKey())) {
                    empresa = configMail.get(FinalParamGSEnum.NOMBRE_EMPRESA.getKey());
                }
                if (empresa == null) {
                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOMBRE_EMPRESA);
                    if (param != null) {
                        empresa = param.getValor();
                    } else {
                        empresa = "";
                    }
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ADOBE_LOGO);
                if (param != null) {
                    adobeLogo = param.getValor();
                } else {
                    adobeLogo = "";
                }

                if (StringUtils.isBlank(fileName)) {
                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOMBRE_FACTURA);
                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                        nombreFactura = param.getValor();
                    }
                } else {
                    nombreFactura = fileName;
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PONER_FECHA_NOMBRE_FACTURA);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    ponerFecha = true;
                } else {
                    ponerFecha = false;
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PLANTILLA_ENVIO_PROCESO_FACTURAS);
                if (param != null && StringUtils.isBlank(param.getValor())) {
                    template = param.getValor();
                } else {
                    template = IEnvioFacturasMailBusiness.TEMPLATE_MAIL_ENVIO_FACTURA;
                }

                if (configMail.containsKey(FinalParamGSEnum.DELAY_MAIL.getKey())) {
                    try {
                        delay = Long.parseLong(configMail.get(FinalParamGSEnum.DELAY_MAIL.getKey()));
                    } catch (Exception ex) {
                        delay = null;
                    }
                }
                if (delay == null) {
                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DELAY_MAIL);
                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                        try {
                            delay = Long.parseLong(param.getValor());
                        } catch (Exception ex) {
                            logger.error("Delay mal configurado, no se usará", ex);
                            delay = null;
                        }
                    }
                }

                fileLog = null;
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LOG_ENVIO_MAIL);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    try {
                        File f = new File(param.getValor());
                        if (f.exists() && f.canWrite()) {
                            if (envioMasivo) {

                                fileLog = param.getValor();
                                fileLog += new SimpleDateFormat("yyyyMMdd_hhmm").format(new Date());
                                username = JSFUtils.instance.getUser();
                                if (username != null) {
                                    fileLog += "_" + username.getSessionProfile().name();
                                }
                            } else {
                                fileLog = param.getValor() + "envio_manual";
                                username = JSFUtils.instance.getUser();
                                if (username != null) {
                                    fileLog += "_" + username.getSessionProfile().name();
                                }
                                tokenInfo = " - Usuario: [" + username.getUsername() + "] Esquema: [" + username.getSessionProfile().name()
                                        + "] Hora: [" + new SimpleDateFormat("dd/MM/yyyy hh:mm").format(new Date()) + "]";
                            }
                        }
                    } catch (Exception ex) {
                        fileLog = null;
                        logger.error(ex.getMessage(), ex);
                    }
                }

            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
            }
        }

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
                    temp.getJavaMailProperties().putAll(javaMailProperties);
                }
            }
            mailSender = temp;
            this.configMail = configMail;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), new BusinessException(ex.getMessage(), ex, false));
        }
    }

    private String TemplateForLocale(String pTemplate, Locale pLocale) {
        String[] vTemplateNameExtension = null;

        if (Constantes.DEFAULT_LOCALE_LANG.equalsIgnoreCase(pLocale.getLanguage())
                && Constantes.DEFAULT_LOCALE_COUNTRY.equalsIgnoreCase(pLocale.getCountry())) {
            return pTemplate;
        } else {
            vTemplateNameExtension = pTemplate.split("\\.");

            return vTemplateNameExtension[0] + "_" + pLocale.getLanguage().toLowerCase() + "_" + pLocale.getCountry().toUpperCase() + "."
                    + vTemplateNameExtension[1];
        }
    }

    private Locale FindLocale(Long pCodCliente) throws BusinessException, RuleException {
        ParamGSDTO vParam = null;
        String[] vLanguageCountry = null;
        ClienteAtributoCCDTO vClienteAtributo = null;
        List<ClienteAtributoCCDTO> vClienteAtributos = null;

        if (pCodCliente != null) {
            vClienteAtributo = new ClienteAtributoCCDTO();
            vClienteAtributo.setCliente(new ClienteCCDTO(pCodCliente));
            vClienteAtributo.setAtributo(new AtributosDTO(Constantes.ATRIBUTO_LOCALE_CLIENTE));
            vClienteAtributos = clienteAtributoCCBusiness.find(vClienteAtributo);

            if (vClienteAtributos != null && !vClienteAtributos.isEmpty()) {
                vLanguageCountry = StringUtils.split(vClienteAtributos.get(0).getName(), "_");
            } else {
                vParam = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LOCALE_FECHA_EFMAIL);

                if (vParam != null && !StringUtils.isBlank(vParam.getValor())) {
                    vLanguageCountry = StringUtils.split(vParam.getValor(), "_");
                }
            }
        }

        if (vLanguageCountry != null && vLanguageCountry.length == 2)
            return new Locale(vLanguageCountry[0], vLanguageCountry[1]);
        else
            return new Locale(Constantes.DEFAULT_LOCALE_LANG, Constantes.DEFAULT_LOCALE_COUNTRY);
    }

    @Override
    public void run() {
        context.put(FLAG_PROCESO_ARRANCADO, Boolean.TRUE);
        Map<String, String> map = new HashMap<String, String>();
        AttachementDTO adjunto = null;
        HttpClient httpclient = null;
        FileWriter file = null;
        PrintWriter pw = null;

        if (fileLog != null) {
            try {
                file = new FileWriter(fileLog, true);
                pw = new PrintWriter(file);
                if (StringUtils.isBlank(tokenInfo)) {
                    pw.println("#### Impresion de Facturas ####");
                    pw.println(
                            "--------------------------------------------------------------------------------------------------------------------------------------------------------------");
                    pw.println(" ");
                    pw.println("Usuario: " + username.getUsername());
                    pw.println("Esquema: " + username.getSessionProfile().name());
                    pw.println("Hora de Inicio: " + (new SimpleDateFormat("dd/MM/yyyy HH:mm:SS").format(new Date())));
                    pw.println("LT: " + String.valueOf(System.currentTimeMillis()));
                    pw.println(
                            "--------------------------------------------------------------------------------------------------------------------------------------------------------------");
                    pw.println(" ");
                }
            } catch (IOException e) {
                file = null;
                logger.error(e.getMessage(), e);
            }
        }

        if (!StringUtils.isBlank(urlFile)) {
            try {
                if (StringUtils.startsWithIgnoreCase(urlFile.trim(), "https")) {
                    httpclient = UtilsEnum.instance.createHTTPSSLClient();
                } else {
                    httpclient = new DefaultHttpClient(new PoolingClientConnectionManager());
                }
                int timeOut = 600000;// 10m
                HttpConnectionParams.setSoTimeout(httpclient.getParams(), timeOut);
                HttpConnectionParams.setConnectionTimeout(httpclient.getParams(), timeOut);
            } catch (Exception ex) {
                httpclient = null;
                logger.error(ex.getMessage(), ex);
            }

            if (httpclient != null) {
                facturasErrores = new ArrayList<>();
                String fechaEmi = null;
                String mesaniotxt = null;
                String asunto = null;
                if (configMail.containsKey(Constantes.Mail.Config.ASUNTO)) {
                    asunto = configMail.get(Constantes.Mail.Config.ASUNTO);
                }

                if (list != null) {
                    ParamGSDTO param = null;
                    Locale locale = null;
                    SimpleDateFormat formatMonthName = null;
                    SimpleDateFormat formatYear4 = null;
                    SimpleDateFormat formatParamFechaEmision = null;
                    HttpGet httpget = null;
                    HttpResponse response = null;
                    HttpEntity entity = null;

                    for (FacturaBIDTO f : list) {
                        try {
                            locale = FindLocale(f.getCodCliente());

                            formatMonthName = new SimpleDateFormat("MMMMM", locale);
                            formatYear4 = new SimpleDateFormat("yyyy", locale);

                            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.FORMATO_FECHA_EFMAIL);
                            if (param != null && !StringUtils.isBlank(param.getValor())) {
                                formatParamFechaEmision = new SimpleDateFormat(param.getValor(), locale);
                            } else {
                                formatParamFechaEmision = new SimpleDateFormat(FORMATO_MM_YY, locale);
                            }

                            if (pw != null) {
                                pw.print(" Factura [" + (f.getCodCliente() != null ? " CLI " + String.valueOf(f.getCodCliente()) : "")
                                        + (StringUtils.isBlank(f.getNumFactura()) ? " # NF " + f.getNumFactura() : "") + " # FID "
                                        + String.valueOf(f.getId()) + " # ML " + String.valueOf(f.getMail()) + "]: ");
                            }

                            if (!StringUtils.isBlank(f.getMail())) {

                                // Prepare a request object
                                httpget = new HttpGet(urlFile + String.valueOf(f.getId()));
                                // Execute the request
                                response = httpclient.execute(httpget);

                                if (response != null && response.getStatusLine() != null
                                        && response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                                    // Get hold of the response entity
                                    entity = response.getEntity();

                                    fechaEmi = formatParamFechaEmision.format(f.getFecEmision());

                                    mesaniotxt = StringUtils.capitalize(
                                            formatMonthName.format(f.getFecEmision()).toLowerCase() + " " + formatYear4.format(f.getFecEmision()));

                                    adjunto = new AttachementDTO();
                                    if (ponerFecha) {
                                        adjunto.setName(nombreFactura + fechaEmi + ".pdf");
                                    } else {
                                        adjunto.setName(nombreFactura + ".pdf");
                                    }

                                    adjunto.setStream(entity != null ? entity.getContent() : null);

                                    if (adjunto.getStream() != null && response.getEntity().getContentLength() > 0) {

                                        map.put(Constantes.Mail.Body.Facturas.EMPRESA, empresa);
                                        map.put(Constantes.Mail.Body.Facturas.ADOBE_LOGO, adobeLogo);
                                        map.put(Constantes.Mail.Body.Facturas.MES_ANIO, fechaEmi);
                                        map.put(Constantes.Mail.Body.Facturas.MES_ANIO_TXT, mesaniotxt);

                                        if (f.getCodCliente() != null) {
                                            map.put(Constantes.Mail.Body.Facturas.COD_CLIENTE, f.getCodCliente().toString());
                                        }

                                        param = this.paramGSBusiness.obtenerParametro(FinalParamGSEnum.PROCESO_IMPRESION_PARAMETROS);
                                        if (param != null && "ESTABANELL".equalsIgnoreCase(param.getValor())) {
                                            procesoImpresionParametros = new ProcesoImpresionParametrosEstabanell(paramGSBusiness, clientesBIBusiness,
                                                    facturaBIBusiness, facturaConceptosBIBusiness);
                                        } else {
                                            procesoImpresionParametros = new ProcesoImpresionParametrosDefecto();
                                        }

                                        procesoImpresionParametros.update(locale, f, map);

                                        f.setMail(StringUtils.replace(f.getMail(), EmailValidator.MAIL_TOKEN_COMA, EmailValidator.MAIL_TOKEN_PTCOMA));
                                        List<String> correos = new ArrayList<String>();
                                        for (String it : StringUtils.split(f.getMail(), EmailValidator.MAIL_TOKEN_PTCOMA)) {
                                            if (!StringUtils.isBlank(it)) {
                                                correos.add(it.trim());
                                            }
                                        }
                                        if (StringUtils.isBlank(asunto)) {
                                            envioFacturasMailBusiness.enviarFacturas(mailSender, configMail, TemplateForLocale(template, locale),
                                                    empresa + ": "
                                                            + UtilsMessagesEnum.instance.getMessageLocale(locale.getLanguage(),
                                                                    FinalKeyPropertiesEnum.MESSAGE_PROCESO_IMPRESION_MAIL_SUBJECT)
                                                            + " " + fechaEmi,
                                                    correos, map, adjunto);
                                        } else {
                                            envioFacturasMailBusiness.enviarFacturas(mailSender, configMail, TemplateForLocale(template, locale),
                                                    asunto, correos, map, adjunto);
                                        }
                                        if (pw != null)
                                            pw.println("OK" + tokenInfo);
                                        logger.info("Factura Enviada: " + String.valueOf(f.getId()));

                                        if (facturaBIBusiness != null) {
                                            facturaBIBusiness.actualizarFechaEnvio(f);
                                        } else {
                                            logger.error(
                                                    "Es null facturaBIBusiness, no update de fecha envio para factura:" + String.valueOf(f.getId()));
                                        }

                                        if (delay != null) {
                                            Thread.sleep(delay);
                                        }
                                    } else {
                                        if (pw != null)
                                            pw.println("Error al obtener PDF (No data) " + tokenInfo);
                                        this.facturasErrores.add(f);
                                        logger.error("Factura no generada: " + String.valueOf(f.getId()));
                                    }

                                } else {
                                    if (pw != null)
                                        pw.println("Error al obtener PDF (Bad Response) " + tokenInfo);
                                    this.facturasErrores.add(f);
                                    logger.error("Factura no generada: " + String.valueOf(f.getId()));
                                }
                            } else {
                                if (pw != null)
                                    pw.println("Mail Vacío" + tokenInfo);
                                this.facturasErrores.add(f);
                                logger.error("Factura con Mail vacío: " + String.valueOf(f.getId()));
                            }
                        } catch (Exception e) {
                            if (pw != null) {
                                pw.println("Error " + tokenInfo + " - Detalle Error: [ " + e.getMessage() + " ]");
                            }
                            this.facturasErrores.add(f);
                            logger.error(e.getMessage(), e);
                        }
                    }
                }

                if (pw != null && StringUtils.isBlank(tokenInfo)) {
                    pw.println(
                            "--------------------------------------------------------------------------------------------------------------------------------------------------------------");
                    pw.println("");
                    pw.println("Hora de Fin: " + (new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date())));
                    pw.println("LT: " + String.valueOf(System.currentTimeMillis()));
                    pw.println(
                            "--------------------------------------------------------------------------------------------------------------------------------------------------------------");
                    pw.println(" ");
                }

                logger.info("########### Proceso de envío de factura Factura FINALIZADO ########### ");
                // notificacion por correo: pdte crear plnatilla y definir parametros, utilizar el messages para los textos.
                if (!StringUtils.isBlank(this.mailNotificacion) && mailBusiness != null) {
                    Map<String, String> mapMail = new HashMap<String, String>();
                    try {
                        if (facturasErrores == null || facturasErrores.isEmpty()) {
                            mapMail.put("resumen",
                                    UtilsMessagesEnum.instance.getMessage("es.gossan.gosbilling.proceso.impresion.email.resumen.success"));
                        } else {
                            StringBuilder sbuild = null;
                            for (FacturaBIDTO item : facturasErrores) {
                                if (sbuild == null) {
                                    sbuild = new StringBuilder(String.valueOf(item.getId()) + " (Email: "
                                            + (StringUtils.isBlank(item.getMail()) ? "no indicado" : item.getMail()) + ")");
                                } else {
                                    sbuild.append(",").append(String.valueOf(item.getId())).append(" (Email: ")
                                            .append((StringUtils.isBlank(item.getMail()) ? "no indicado" : item.getMail())).append(")");
                                }
                            }
                            mapMail.put("resumen", UtilsMessagesEnum.instance.getMessage("es.gossan.gosbilling.proceso.impresion.email.resumen.fail")
                                    + ": " + sbuild.toString());
                        }
                        mapMail.put("proceso", "GOSBILLING IMPRESION FACTURAS");
                        mailBusiness.sendMail("es/gossan/gosbilling/mail/notificacion_cliente.vm", "Proceso Envio Impresion Finalizado",
                                Arrays.asList(this.mailNotificacion), mapMail, (AttachementDTO[]) null);
                    } catch (MailBusinessException e) {
                        logger.error(e.getMessage(), e);
                    }
                }
                context.put(FLAG_PROCESO_ARRANCADO, Boolean.FALSE);
            } else {
                logger.error("SE FINALIZA EL PROCESO AL NO PODER CREAR EL CLIENTE");
                context.put(FLAG_PROCESO_ARRANCADO, Boolean.FALSE);
            }
        } else {
            logger.error("SE FINALIZA EL PROCESO AL NO ENCOTRAR LA URL del RESOURCES");
            context.put(FLAG_PROCESO_ARRANCADO, Boolean.FALSE);
        }

        if (file != null) {
            if (pw != null) {
                pw.flush();
                pw.close();
            }

            try {
                file.close();
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            }
        }
    }
}
