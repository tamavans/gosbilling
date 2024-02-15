package es.gossan.gosbilling.process.bean;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.jsf.file.GosStreamedContent;
import es.gossan.core.utils.SortFileEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class MostrarLogMailBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -4746312233518813320L;
    private Logger logger = Logger.getLogger(MostrarLogMailBean.class);

    private IParamGSBusiness paramGSBusiness;

    private GosStreamedContent fileDownload;
    private boolean visible = false;
    private List<File> files = null;
    private List<File> filterValue = null;
    private String directorio = null;

    @Override
    public void init() {
        visible = false;
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LOG_ENVIO_MAIL);
            if (param != null && !StringUtils.isBlank(param.getValor()) && new File(param.getValor()).isDirectory()) {
                directorio = param.getValor();
            }
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(be.getMessage())));
        }
    }

    public void abrir() {
        files = new ArrayList<>();

        File[] afiles = new File(directorio).listFiles();
        if (afiles != null) {
            Arrays.sort(afiles, SortFileEnum.instance.ordernarModificacionDescendente);
            for (File item : afiles) {
                if (item.isFile())
                    files.add(item);
            }
        }
        visible = true;
    }

    public void cerrar() {
        visible = false;
    }

    public void descargar(ActionEvent evt) {
        File item = (File) evt.getComponent().getAttributes().get("ele");
        if (item != null) {
            try {

                fileDownload = new GosStreamedContent(new FileInputStream(item), item.getName(), "text/plain");
            } catch (FileNotFoundException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
            }
        }
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public List<File> getFiles() {
        return files;
    }

    public void setFiles(List<File> files) {
        this.files = files;
    }

    public String getDirectorio() {
        return directorio;
    }

    public void setDirectorio(String directorio) {
        this.directorio = directorio;
    }

    public GosStreamedContent getFileDownload() {
        return fileDownload;
    }

    public void setFileDownload(GosStreamedContent fileDownload) {
        this.fileDownload = fileDownload;
    }

    public List<File> getFilterValue() {
        return filterValue;
    }

    public void setFilterValue(List<File> filterValue) {
        this.filterValue = filterValue;
    }

}
