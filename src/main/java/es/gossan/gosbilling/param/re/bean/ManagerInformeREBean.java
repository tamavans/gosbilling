package es.gossan.gosbilling.param.re.bean;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.model.SelectItem;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;
import org.primefaces.model.UploadedFile;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.param.re.business.IInformesREBusiness;
import es.gossan.gosbilling.param.re.business.ITipoInformeREBusiness;
import es.gossan.gosbilling.param.re.dto.InformesREDTO;
import es.gossan.gosbilling.param.re.dto.TipoInformeREDTO;

/**
 * @author jmsanchezmartagon
 */
public class ManagerInformeREBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1377672390529648857L;

    public static final Logger log = Logger.getLogger(ManagerInformeREBean.class);

    /**
     * Negocio acceso a los tipos de informes.
     */
    private ITipoInformeREBusiness tipoInformeREBusiness;

    /**
     * archivo subido
     */
    private UploadedFile file;

    /**
     * listado de elementos.
     */
    private List<InformesREDTO> list = null;
    /**
     * elemento de alta o modificación.
     */
    private InformesREDTO dto = null;
    /**
     * elemento seleccionado.
     */
    private InformesREDTO selected = null;

    /**
     * Contiene la operaciones de negocio básicas para insertar, modificar, eliminar y buscar.
     */
    private IInformesREBusiness business;
    //
    // /**
    // * indica que se ha actualizado el registro.
    // */
    // private boolean update = false;

    private boolean mode = true; // true es alta, false update;

    /**
     * listado de los tipos de informes seleccionables por el usuario
     */
    private List<SelectItem> reInformes;

    private List<InformesREDTO> filterValue;

    private boolean mostrarAnadirPermiso;
    private List<String> permisosDisponibles;

    private SelectItem[] filterDescatalogado = new SelectItem[] {
            new SelectItem("", UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.COMBOS_SI_NO)),
            new SelectItem(0, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.COMBOS_NO)),
            new SelectItem(1, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.COMBOS_SI)) };

    @Override
    public void init() {
        clean(null);
        list = new ArrayList<InformesREDTO>();
        try {
            reInformes = UtilsEnum.instance.parser2SelectItem(tipoInformeREBusiness.findAll(null));
            permisosDisponibles = business.listarPermisos();
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }

        find();
    }

    public void clean(ActionEvent event) {
        if (event != null) {
            FormReset.instance.cleanFields(event);
        }
        dto = new InformesREDTO();
        dto.setTipo(new TipoInformeREDTO());
        mode = true;
    }

    /**
     * get file.
     * 
     * @return StreamedContent
     */
    public StreamedContent getFileDownload() {
        InformesREDTO item;
        try {
            item = business.findById(dto);
            return new DefaultStreamedContent(IOUtils.toInputStream(item.getInforme()), "text/plain", item.getFichero());
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
        }
        return null;

    }

    /**
     * guarda o actualiza archivo una entidad de dominio
     */
    public void saveOrUpdate() {

        try {

            if (mode) {
                if (StringUtils.isBlank(dto.getFichero())) {
                    if (!StringUtils.isBlank(dto.getDescription())) {
                        if (file != null) {
                            dto.setFichero(file.getFileName());
                            try {
                                dto.setInforme(IOUtils.toString(new ByteArrayInputStream(file.getContents())));
                            } catch (IOException e) {
                                log.error(e.getMessage(), e);
                                FacesContext.getCurrentInstance().addMessage(
                                        null,
                                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                                .getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
                            }

                            dto = business.create(dto);
                            FacesContext.getCurrentInstance().addMessage(
                                    null,
                                    new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_CREATE)));
                            clean(null);

                        } else {
                            FacesContext.getCurrentInstance().addMessage(
                                    null,
                                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FILE_VAL)));
                        }
                    } else {
                        FacesContext.getCurrentInstance().addMessage(
                                null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_RE_INF_VAL_DESCRIPTION)));
                    }
                } else {
                    FacesContext.getCurrentInstance().addMessage(
                            null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_RE_INF_VAL_FILE)));
                }
            } else {
                dto = business.modify(dto);
                FacesContext.getCurrentInstance().addMessage(
                        null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_UPDATE)));
                clean(null);
            }

            find();

        } catch (BusinessException e) {
            // Error de sistema
            log.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            // Error de sistema
            log.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }

    }

    /**
     * prepara el formulario de modificación
     */
    public void prepareModify() {
        if (selected != null) {
            dto = selected;
            selected = null;
            mode = false;// indica si ha sido actualizado
        }
    }

    public void prepareDel(ActionEvent evt) {
        if (selected != null) {
            dto = selected;
            selected = null;
        }
    }

    public void borrarInforme(ActionEvent evt) {
        if (dto != null) {
            try {
                getBusiness().delete(dto);
                FacesContext.getCurrentInstance().addMessage(
                        null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_DELETE_SUCCESS)));
                find();
                dto = new InformesREDTO();
            } catch (BusinessException e) {
                log.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(
                        null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
            } catch (RuleException e) {
                log.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }

        }
    }

    /**
     * Busca entidades de dominio
     */
    public void find() {
        try {
            list = business.findAll(null);
        } catch (BusinessException e) {
            // Error de sistema
            log.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            // Error de sistema
            log.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void prepareAnadirPermisos(ActionEvent evt) {
        if (selected != null) {
            this.mostrarAnadirPermiso = true;
        }
    }

    public void cancelarPermiso(ActionEvent evt) {
        this.mostrarAnadirPermiso = false;
        selected = null;
    }

    public void confirmarPermiso(ActionEvent evt) {
        try {
            this.business.anadirPermiso(selected);
            this.mostrarAnadirPermiso = false;
            selected = null;
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
        } catch (BusinessException e) {
            log.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
        } catch (RuleException e) {
            log.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void prepareQuitarPermisos(ActionEvent evt) {
        if (selected != null) {
            try {
                business.eliminarPermiso(selected);
                selected.setTxtPermiso("");
            } catch (BusinessException e) {
                log.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(
                        null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
            } catch (RuleException e) {
                log.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    // /**
    // * true si estamos en modo alta, false en modo modificacion.
    // *
    // * @return the mode
    // */
    // public boolean isMode() {
    // // si hemos actualizado el modo es alta, si nos llefa informado el parametro userid o el dto tiene id >0 el modo es actualización.
    // return update
    // || !((!StringUtils.isBlank(JSFUtils.instance.getParameter("formCU:userid")) && !"0".equals(JSFUtils.instance
    // .getParameter("formCU:userid"))) || (dto != null && !StringUtils.isBlank(dto.getFichero())));
    // }

    /**
     * @return the tipoInformeREBusiness
     */
    public ITipoInformeREBusiness getTipoInformeREBusiness() {
        return tipoInformeREBusiness;
    }

    /**
     * @param tipoInformeREBusiness
     *            the tipoInformeREBusiness to set
     */
    public void setTipoInformeREBusiness(ITipoInformeREBusiness tipoInformeREBusiness) {
        this.tipoInformeREBusiness = tipoInformeREBusiness;
    }

    /**
     * @return the file
     */
    public UploadedFile getFile() {
        return file;
    }

    /**
     * @param file
     *            the file to set
     */
    public void setFile(UploadedFile file) {
        this.file = file;
    }

    /**
     * @return the list
     */
    public List<InformesREDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<InformesREDTO> list) {
        this.list = list;
    }

    /**
     * @return the dto
     */
    public InformesREDTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public void setDto(InformesREDTO dto) {
        this.dto = dto;
    }

    /**
     * @return the selected
     */
    public InformesREDTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(InformesREDTO selected) {
        this.selected = selected;
    }

    /**
     * @return the business
     */
    public IInformesREBusiness getBusiness() {
        return business;
    }

    /**
     * @param business
     *            the business to set
     */
    public void setBusiness(IInformesREBusiness business) {
        this.business = business;
    }

    /**
     * @return the reInformes
     */
    public List<SelectItem> getReInformes() {
        return reInformes;
    }

    /**
     * @param reInformes
     *            the reInformes to set
     */
    public void setReInformes(List<SelectItem> reInformes) {
        this.reInformes = reInformes;
    }

    /**
     * @return the filterDescatalogado
     */
    public SelectItem[] getFilterDescatalogado() {
        return filterDescatalogado;
    }

    /**
     * @param filterDescatalogado
     *            the filterDescatalogado to set
     */
    public void setFilterDescatalogado(SelectItem[] filterDescatalogado) {
        this.filterDescatalogado = filterDescatalogado;
    }

    /**
     * @return the filterValue
     */
    public List<InformesREDTO> getFilterValue() {
        return filterValue;
    }

    /**
     * @param filterValue
     *            the filterValue to set
     */
    public void setFilterValue(List<InformesREDTO> filterValue) {
        this.filterValue = filterValue;
    }

    /**
     * @return the mode
     */
    public boolean isMode() {
        return mode;
    }

    /**
     * @param mode
     *            the mode to set
     */
    public void setMode(boolean mode) {
        this.mode = mode;
    }

    /**
     * @return the mostrarAnadirPermiso
     */
    public boolean isMostrarAnadirPermiso() {
        return mostrarAnadirPermiso;
    }

    /**
     * @param mostrarAnadirPermiso
     *            the mostrarAnadirPermiso to set
     */
    public void setMostrarAnadirPermiso(boolean mostrarAnadirPermiso) {
        this.mostrarAnadirPermiso = mostrarAnadirPermiso;
    }

    /**
     * @return the permisosDisponibles
     */
    public List<String> getPermisosDisponibles() {
        return permisosDisponibles;
    }

    /**
     * @param permisosDisponibles
     *            the permisosDisponibles to set
     */
    public void setPermisosDisponibles(List<String> permisosDisponibles) {
        this.permisosDisponibles = permisosDisponibles;
    }

}
