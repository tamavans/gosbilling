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
import java.util.Date;
import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.file.UploadedFile;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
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

public class CargarCDRBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -8076763334062530845L;

    private static final Logger logger = Logger.getLogger(CargarCDRBean.class);
    private static final String MASK = "YYYYMMDDHHmmssms_";

    private IParamGSBusiness paramGSBusiness;
    private ICDRClaseRABusiness cdrClaseRABusiness;
    private DataSourceTransactionManager dsManager;
    private IPeriodosBIBusiness periodosBIBusiness;

    private UploadedFile file;
    private List<CDRClaseRADTO> tipoFichero;
    private Long tipo;
    private String directorio;
    private String jarFile;
    private String resultado;

    private List<SelectItem> periodos;
    private boolean mostrarPeriodo = false;
    private Long codPeriodo = null;
    private Boolean borrarDatosPeriodo = Boolean.FALSE;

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
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void handleTipoFichero() {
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
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(UtilsEnum.instance.DATE_FORMAT);
                PeriodosBIDTO filtro = new PeriodosBIDTO();
                filtro.setIndMostrar(1);
                filtro.setFechaLimite(periodosBIBusiness.fechaLimiteMostrarPeriodosCombo());
                List<PeriodosBIDTO> aux = periodosBIBusiness.find(filtro);
                if (aux != null && !aux.isEmpty()) {
                    periodos = new ArrayList<>();
                    for (PeriodosBIDTO item : aux) {
                        periodos.add(new SelectItem(item.getId(),
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CARGOS_EXTRA_CICLOS_PERIODOS,
                                        String.valueOf(item.getCodCiclo()), sdf.format(item.getFecDesde()), sdf.format(item.getFecHasta()))));
                    }
                }
            } catch (BusinessException e) {
                periodos = null;
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                periodos = null;
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    public void handleFileUpload(FileUploadEvent event) {
        file = event.getFile();
    }

    public void procesar(ActionEvent evt) {
        resultado = null;
        if (file != null && tipo != null && tipoFichero != null) {
            try {
                Path ficheroDestino = Paths.get(directorio + (new SimpleDateFormat(MASK)).format(new Date()) + file.getFileName());
                Files.copy(file.getInputStream(), ficheroDestino);

                CDRClaseRADTO dto = null;
                for (CDRClaseRADTO e : tipoFichero) {
                    if (tipo.equals(e.getId())) {
                        dto = e;
                        break;
                    }
                }
                if (dto != null) {
                    Connection conn = null;
                    try {

                        Class c = null;
                        File f = new File(jarFile);
                        if (f.exists() && f.canRead()) {
                            f = null;
                            URL[] urls = { new URL("jar:file:" + jarFile + "!/") };
                            ClassLoader cl = URLClassLoader.newInstance(urls, Thread.currentThread().getContextClassLoader());
                            c = cl.loadClass(dto.getClase());
                        }
                        // Class c = Class.forName(dto.getClase());

                        conn = dsManager.getDataSource().getConnection();
                        if (codPeriodo == null) {
                            resultado = (String) c.getMethod("loadData", Connection.class, Path.class).invoke(c.newInstance(), conn, ficheroDestino);
                        } else {
                            resultado = (String) c.getMethod("loadData", Connection.class, Path.class, Long.class, Boolean.class)
                                    .invoke(c.newInstance(), conn, ficheroDestino, codPeriodo, borrarDatosPeriodo);
                        }

                        // String mensajes = ((ILoadCDRS) Class.forName(dto.getClase()).newInstance()).loadData(conn, ficheroDestino);
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
                        if (!StringUtils.isBlank(resultado)) {
                            FacesContext.getCurrentInstance().addMessage(null,
                                    new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, resultado));
                        }
                    } catch (Exception ex) {
                        logger.error(ex.getMessage(), ex);
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                                UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode()), ex.getMessage()));
                    } finally {
                        if (conn != null)
                            conn.close();
                    }
                }
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                        UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode()), e.getMessage()));
            }
        }
        file = null;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public ICDRClaseRABusiness getCdrClaseRABusiness() {
        return cdrClaseRABusiness;
    }

    public void setCdrClaseRABusiness(ICDRClaseRABusiness cdrClaseRABusiness) {
        this.cdrClaseRABusiness = cdrClaseRABusiness;
    }

    public UploadedFile getFile() {
        return file;
    }

    public void setFile(UploadedFile file) {
        this.file = file;
    }

    public DataSourceTransactionManager getDsManager() {
        return dsManager;
    }

    public void setDsManager(DataSourceTransactionManager dsManager) {
        this.dsManager = dsManager;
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

    public String getResultado() {
        return resultado;
    }

    public void setResultado(String resultado) {
        this.resultado = resultado;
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

    public IPeriodosBIBusiness getPeriodosBIBusiness() {
        return periodosBIBusiness;
    }

    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }

    public List<SelectItem> getPeriodos() {
        return periodos;
    }

    public void setPeriodos(List<SelectItem> periodos) {
        this.periodos = periodos;
    }

}
