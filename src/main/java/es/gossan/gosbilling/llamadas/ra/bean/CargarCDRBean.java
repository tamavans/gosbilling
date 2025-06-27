package es.gossan.gosbilling.llamadas.ra.bean;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.file.UploadedFile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Scope;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Component;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.mail.business.IClienteMailBusiness;
import es.gossan.core.mail.dto.MailDTO;
import es.gossan.core.primefaces.util.GossanUploadedFile;
import es.gossan.core.utils.Constantes;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.facturas.bi.business.IPeriodosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;
import es.gossan.gosbilling.llamadas.ra.business.ICDRClaseRABusiness;
import es.gossan.gosbilling.llamadas.ra.dto.CDRClaseRADTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import jakarta.annotation.PostConstruct;
import jakarta.faces.model.SelectItem;

@Component
@Scope("view")
public class CargarCDRBean extends BasicBean {

    private static final long serialVersionUID = -8076763334062530845L;

    private static Logger logger = Logger.getLogger(CargarCDRBean.class);

    private static final String MASK = "yyyyMMddHHmmssSSS";

    private final IParamGSBusiness paramGSBusiness;
    private final ICDRClaseRABusiness cdrClaseRABusiness;
    private final DataSourceTransactionManager dsManager;
    private final IPeriodosBIBusiness periodosBIBusiness;
    private final transient IClienteMailBusiness clienteMailBusiness;

    private transient UploadedFile file;
    private List<CDRClaseRADTO> tipoFichero;
    private Long tipo;
    private String directorio;
    private String jarFile;

    private List<SelectItem> periodos;
    private boolean mostrarPeriodo = false;
    private Long codPeriodo = null;
    private Boolean borrarDatosPeriodo = Boolean.FALSE;
    private String mailNotificacion;

    @Autowired
    public CargarCDRBean(//
            @Qualifier("paramGSBusiness") IParamGSBusiness paramGSBusiness, //
            ICDRClaseRABusiness cdrClaseRABusiness, //
            @Qualifier("txManager") DataSourceTransactionManager dsManager, //
            @Qualifier("periodosBIBusiness") IPeriodosBIBusiness periodosBIBusiness, //
            @Qualifier("clienteMailBusiness") IClienteMailBusiness clienteMailBusiness//
    ) {
        super();
        this.paramGSBusiness = paramGSBusiness;
        this.cdrClaseRABusiness = cdrClaseRABusiness;
        this.dsManager = dsManager;
        this.periodosBIBusiness = periodosBIBusiness;
        this.clienteMailBusiness = clienteMailBusiness;
    }

    @PostConstruct
    @Override
    public void init() {
        try {
            tipoFichero = cdrClaseRABusiness.findAll(null);
            if (tipoFichero != null && !tipoFichero.isEmpty()) {
                tipo = tipoFichero.get(0).getId();
                handleTipoFichero();
            }

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DIRECTORIO_CARGA_CDR);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                directorio = param.getValor();
            }
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.JAR_FILE_CARGA_CDR);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                jarFile = param.getValor();
            }
        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }
    }

    public void handleTipoFichero() {
        try {
            codPeriodo = null;
            borrarDatosPeriodo = Boolean.FALSE;

            if (tipo != null) {
                for (CDRClaseRADTO item : tipoFichero) {
                    if (item.getId().longValue() == tipo) {
                        mostrarPeriodo = item.getIndPeriodo() != null && item.getIndPeriodo().intValue() == 1;
                        break;
                    }
                }
            }

            if (mostrarPeriodo && periodos == null) {
                SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.SHORT);
                PeriodosBIDTO filtro = new PeriodosBIDTO();
                filtro.setIndMostrar(1);
                filtro.setFechaLimite(periodosBIBusiness.fechaLimiteMostrarPeriodosCombo());
                List<PeriodosBIDTO> aux = periodosBIBusiness.find(filtro);
                if (aux != null && !aux.isEmpty()) {
                    periodos = new ArrayList<>();
                    for (PeriodosBIDTO item : aux) {
                        periodos.add(new SelectItem(item.getId(),
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_CORE_GENERIC_CICLO_PERIODO,
                                        String.valueOf(item.getCodCiclo()), sdf.format(item.getFecDesde()), sdf.format(item.getFecHasta()))));
                    }
                }
            }
        } catch (Exception e) {
            periodos = null;
            setFacesMessageManagerException(e, logger);
        }
    }

    public void handleFileUpload(FileUploadEvent event) {
        try {
            if (file != null)
                file.delete();

            file = new GossanUploadedFile(event.getFile());
        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }
    }

    public void procesar() {
        try {
            if (file != null && tipo != null && tipoFichero != null && !StringUtils.isBlank(mailNotificacion)) {

                Path ficheroDestino = Paths.get(directorio + (new SimpleDateFormat(MASK)).format(new Date()) + "_" + file.getFileName());

                Files.copy(file.getInputStream(), ficheroDestino);

                file.delete();
                file = null;

                ExecutorService executor = Executors.newSingleThreadExecutor();

                executor.submit(() -> {
                    try (Connection conn = dsManager.getDataSource().getConnection()) {

                        CDRClaseRADTO dto = null;
                        for (CDRClaseRADTO e : tipoFichero) {
                            if (tipo.equals(e.getId())) {
                                dto = e;
                                break;
                            }
                        }

                        if (dto != null) {
                            Class<?> c = null;
                            File f = new File(jarFile);
                            if (f.exists() && f.canRead()) {
                                f = null;
                                URL[] urls = { new URL("jar:file:" + jarFile + "!/") };
                                ClassLoader cl = URLClassLoader.newInstance(urls, Thread.currentThread().getContextClassLoader());
                                c = cl.loadClass(dto.getClase());
                            }

                            String resultado;

                            if (codPeriodo == null) {
                                resultado = (String) c.getMethod("loadData", Connection.class, Path.class)
                                        .invoke(c.getDeclaredConstructor().newInstance(), conn, ficheroDestino);
                            } else {
                                resultado = (String) c.getMethod("loadData", Connection.class, Path.class, Long.class, Boolean.class)
                                        .invoke(c.getDeclaredConstructor().newInstance(), conn, ficheroDestino, codPeriodo, borrarDatosPeriodo);
                            }

                            if (!StringUtils.isBlank(resultado))
                                logger.info(resultado);

                            enviarNotifiacion(ficheroDestino, resultado);
                        }
                    } catch (Exception e) {
                        logger.error(e.getMessage(), e);
                    }
                });

                setFacesMessageInfo(FinalKeyPropertiesEnum.ES_GOSSAN_CORE_GENERIC_MESSAGES_OPERATION_BACKGROUND);
            } else {
                setFacesMessageInfo(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS);
            }
        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }
    }

    private void enviarNotifiacion(Path fichero, String resultado) {
        try {
            Map<String, Object> data = new HashMap<>();
            Map<String, String> values = new HashMap<>();

            values.put(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_CORE_GENERIC_MESSAGES_FILE), fichero.toString());
            values.put(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_CORE_GENERIC_MESSAGES_RESULT),
                    StringUtils.isBlank(resultado) ? UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)
                            : resultado);

            data.put("title", UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CARGA_CDRS_TITLE) + " - "
                    + fichero.getFileName().toString());
            data.put("values", values);

            MailDTO mailDto = new MailDTO();

            mailDto.setSubject(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CARGA_CDRS_TITLE) + " - "
                    + fichero.getFileName().toString());
            mailDto.setMails(Arrays.asList(UtilsEnum.instance.tokenizer(mailNotificacion)));
            mailDto.setTemplate("notificacion_generico.vm");

            clienteMailBusiness.sendMailAsync(mailDto, data);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    public UploadedFile getFile() {
        return file;
    }

    public List<CDRClaseRADTO> getTipoFichero() {
        return tipoFichero;
    }

    public void setTipoFichero(List<CDRClaseRADTO> tipoFichero) {
        this.tipoFichero = tipoFichero;
    }

    public Long getTipo() {
        return tipo;
    }

    public void setTipo(Long tipo) {
        this.tipo = tipo;
    }

    public Long getCodPeriodo() {
        return codPeriodo;
    }

    public void setCodPeriodo(Long codPeriodo) {
        this.codPeriodo = codPeriodo;
    }

    public Boolean getBorrarDatosPeriodo() {
        return borrarDatosPeriodo;
    }

    public void setBorrarDatosPeriodo(Boolean borrarDatosPeriodo) {
        this.borrarDatosPeriodo = borrarDatosPeriodo;
    }

    public boolean isMostrarPeriodo() {
        return mostrarPeriodo;
    }

    public void setMostrarPeriodo(boolean mostrarPeriodo) {
        this.mostrarPeriodo = mostrarPeriodo;
    }

    public List<SelectItem> getPeriodos() {
        return periodos;
    }

    public void setPeriodos(List<SelectItem> periodos) {
        this.periodos = periodos;
    }

    public String getMailNotificacion() {
        return mailNotificacion;
    }

    public void setMailNotificacion(String mailNotificacion) {
        this.mailNotificacion = mailNotificacion;
    }

}
