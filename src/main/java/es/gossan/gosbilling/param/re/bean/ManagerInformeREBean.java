package es.gossan.gosbilling.param.re.bean;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;
import org.primefaces.model.file.UploadedFile;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.primefaces.util.InputStreamSerializableSupplier;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.param.re.business.IInformesREBusiness;
import es.gossan.gosbilling.param.re.business.ITipoInformeREBusiness;
import es.gossan.gosbilling.param.re.dto.InformesREDTO;
import es.gossan.gosbilling.param.re.dto.TipoInformeREDTO;

public class ManagerInformeREBean extends BasicBean {

    private static final long serialVersionUID = -1377672390529648857L;

    public static final Logger log = Logger.getLogger(ManagerInformeREBean.class);

    private ITipoInformeREBusiness tipoInformeREBusiness;
    private IInformesREBusiness business;

    private transient UploadedFile file;
    private List<InformesREDTO> list = null;
    private InformesREDTO dto = null;
    private InformesREDTO selected = null;
    private boolean mode = true; // Verdad es alta y Falso actualización.
    private List<SelectItem> reInformes; // Listado de los tipos de informes seleccionables por el usuario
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
        list = new ArrayList<>();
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

    public StreamedContent getFileDownload() {
        InformesREDTO item;
        try {
            item = business.findById(dto);

            return DefaultStreamedContent.builder().name(item.getFichero()).contentType("text/plain")
                    .stream(new InputStreamSerializableSupplier(IOUtils.toInputStream(item.getInforme()))).build();
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
        }
        return null;
    }

    public void saveOrUpdate() {
        try {
            if (mode) {
                if (StringUtils.isBlank(dto.getFichero())) {
                    if (!StringUtils.isBlank(dto.getDescription())) {
                        if (file != null) {
                            dto.setFichero(file.getFileName());
                            try {
                                dto.setInforme(IOUtils.toString(new ByteArrayInputStream(file.getContent())));
                            } catch (IOException e) {
                                log.error(e.getMessage(), e);
                                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                                        UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
                            }

                            dto = business.create(dto);
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_CREATE)));
                            clean(null);

                        } else {
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FILE_VAL)));
                        }
                    } else {
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RE_INF_VAL_DESCRIPTION)));
                    }
                } else {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RE_INF_VAL_FILE)));
                }
            } else {
                dto = business.modify(dto);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_UPDATE)));
                clean(null);
            }

            find();
        } catch (RuleException e) {
            log.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public void prepareModify() {
        if (selected != null) {
            dto = selected;
            selected = null;
            mode = false;// indica si ha sido actualizado
        }
    }

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void prepareDel(ActionEvent event) {
        if (selected != null) {
            dto = selected;
            selected = null;
        }
    }

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void borrarInforme(ActionEvent event) {
        if (dto != null) {
            try {
                getBusiness().delete(dto);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_DELETE_SUCCESS)));
                find();
                dto = new InformesREDTO();
            } catch (RuleException e) {
                log.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
            }
        }
    }

    public void find() {
        try {
            list = business.findAll(null);
        } catch (RuleException e) {
            log.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void prepareAnadirPermisos(ActionEvent event) {
        if (selected != null) {
            this.mostrarAnadirPermiso = true;
        }
    }

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void cancelarPermiso(ActionEvent event) {
        this.mostrarAnadirPermiso = false;
        selected = null;
    }

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void confirmarPermiso(ActionEvent event) {
        try {
            this.business.anadirPermiso(selected);
            this.mostrarAnadirPermiso = false;
            selected = null;
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
        } catch (BusinessException e) {
            log.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
        } catch (RuleException e) {
            log.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void prepareQuitarPermisos(ActionEvent event) {
        if (selected != null) {
            try {
                business.eliminarPermiso(selected);
                selected.setTxtPermiso("");
            } catch (BusinessException e) {
                log.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
            } catch (RuleException e) {
                log.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    public void setTipoInformeREBusiness(ITipoInformeREBusiness tipoInformeREBusiness) {
        this.tipoInformeREBusiness = tipoInformeREBusiness;
    }

    public UploadedFile getFile() {
        return file;
    }

    public void setFile(UploadedFile file) {
        this.file = file;
    }

    public List<InformesREDTO> getList() {
        return list;
    }

    public void setList(List<InformesREDTO> list) {
        this.list = list;
    }

    public InformesREDTO getDto() {
        return dto;
    }

    public void setDto(InformesREDTO dto) {
        this.dto = dto;
    }

    public InformesREDTO getSelected() {
        return selected;
    }

    public void setSelected(InformesREDTO selected) {
        this.selected = selected;
    }

    public IInformesREBusiness getBusiness() {
        return business;
    }

    public void setBusiness(IInformesREBusiness business) {
        this.business = business;
    }

    public List<SelectItem> getReInformes() {
        return reInformes;
    }

    public void setReInformes(List<SelectItem> reInformes) {
        this.reInformes = reInformes;
    }

    public SelectItem[] getFilterDescatalogado() {
        return filterDescatalogado;
    }

    public void setFilterDescatalogado(SelectItem[] filterDescatalogado) {
        this.filterDescatalogado = filterDescatalogado;
    }

    public List<InformesREDTO> getFilterValue() {
        return filterValue;
    }

    public void setFilterValue(List<InformesREDTO> filterValue) {
        this.filterValue = filterValue;
    }

    public boolean isMode() {
        return mode;
    }

    public void setMode(boolean mode) {
        this.mode = mode;
    }

    public boolean isMostrarAnadirPermiso() {
        return mostrarAnadirPermiso;
    }

    public void setMostrarAnadirPermiso(boolean mostrarAnadirPermiso) {
        this.mostrarAnadirPermiso = mostrarAnadirPermiso;
    }

    public List<String> getPermisosDisponibles() {
        return permisosDisponibles;
    }

    public void setPermisosDisponibles(List<String> permisosDisponibles) {
        this.permisosDisponibles = permisosDisponibles;
    }

}
