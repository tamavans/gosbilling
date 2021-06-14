/**
 * 
 */
package es.gossan.gosbilling.param.re.bean;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.model.SelectItem;
import javax.faces.validator.ValidatorException;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.model.StreamedContent;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.file.GosStreamedContent;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.validator.EmailValidator;
import es.gossan.core.mail.business.IMailBusiness;
import es.gossan.core.mail.dto.AttachementDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.re.business.IInformesREBusiness;
import es.gossan.gosbilling.param.re.business.ITipoInformeREBusiness;
import es.gossan.gosbilling.param.re.dto.InformesREDTO;
import es.gossan.gosbilling.param.re.dto.TipoInformeREDTO;
import es.gossan.gosbilling.param.re.reporting.business.IReportingBusiness;
import es.gossan.gosbilling.param.re.reporting.dto.FieldItemDTO;
import es.gossan.gosbilling.param.re.reporting.dto.ReportingDTO;
import es.gossan.gosbilling.param.re.reporting.parser.TipoReportingEnum;
import es.gossan.gosbilling.permisos.GosPermisosEnum;

/**
 * @author jmsanchezmartagon
 * 
 */
public class GenerarInformesRE extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -498778011929408524L;
    private static Logger logger = Logger.getLogger(GenerarInformesRE.class);

    private ITipoInformeREBusiness tipoInformeREBusiness;
    private IInformesREBusiness informesREBusiness;
    private IReportingBusiness reportingBusiness;
    private IMailBusiness mailBusiness;
    private IParamGSBusiness paramGSBusiness;

    private List<InformesREDTO> list;
    private List<SelectItem> tipos;
    private InformesREDTO filtro;
    private boolean load = false; // indica si hay informes.
    private boolean visible = false; // flag formulario generar informe
    private List<FieldItemDTO> paramList; // parametros a pintar.
    private StreamedContent file; // fichero a descargar
    private InformesREDTO dto = null; // informe seleccionado.
    // parmaetros generacion informe
    private List<SelectItem> formatoInforme;
    private Integer formatoSeleccionado;
    private String email;
    private String templateEmail = "";

    public GenerarInformesRE() {
    }

    @Override
    public void init() {
        try {
            visible = false;
            tipos = UtilsEnum.instance.parser2SelectItem(tipoInformeREBusiness.findAll(null));
            filtro = new InformesREDTO();
            filtro.setTipo(new TipoInformeREDTO());
            filtro.setIndDescatalogado(0); // no mostrar descatalogado
            list = informesREBusiness.find(filtro);
            load = false;
            if (list != null && !list.isEmpty()) {
                load = true;
                List<InformesREDTO> auxList = new ArrayList<InformesREDTO>();
                for (InformesREDTO i : list) {
                    if (StringUtils.isBlank(i.getTxtPermiso())) {
                        auxList.add(i);
                    } else {
                        if (GosPermisosEnum.tienePermiso(i.getTxtPermiso())) {
                            auxList.add(i);
                        }
                    }
                }
                list = auxList;
            }

            formatoInforme = new ArrayList<SelectItem>();
            for (TipoReportingEnum item : TipoReportingEnum.values()) {
                formatoInforme.add(new SelectItem(item.getValue(), item.name()));
            }
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PLANTILLA_ENVIO_INFORMES);
            templateEmail = param.getValor();
        } catch (BusinessException e) {
            // Error de sistema
            load = false;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            // Error de sistema
            load = false;
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void handleInformes() {
        try {
            list = informesREBusiness.find(filtro);
        } catch (BusinessException e) {
            // Error de sistema
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            // Error de sistema
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void generarFormulario(ActionEvent evt) {

        dto = (InformesREDTO) evt.getComponent().getAttributes().get("ele");
        if (dto != null && !StringUtils.isBlank(dto.getInforme())) {

            if (StringUtils.isBlank(dto.getTxtPermiso()) || GosPermisosEnum.tienePermiso(dto.getTxtPermiso())) {
                ReportingDTO param = new ReportingDTO();
                param.setName(dto.getFichero());
                param.setIstream(new ByteArrayInputStream(dto.getInforme().getBytes(Charset.forName("UTF-8"))));
                try {
                    param = reportingBusiness.obtenerParametros(param);
                    paramList = param.getFieldItem();
                    formatoSeleccionado = null;
                    visible = true;
                } catch (BusinessException e) {
                    // Error de sistema
                    logger.error(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
                }
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERAR_INFORME_FALTAN_PERMISOS)));
            }
        }
    }

    public void generarInforme(ActionEvent evt) {
        boolean valid = true;
        file = null;

        if (paramList != null && !list.isEmpty()) {
            for (FieldItemDTO item : paramList) {
                if (!item.validar()) { // Recorremos todas las validaciones pero sólo asignamos a valid en caso de que fallen.
                    valid = false;
                }
            }
        }
        if (valid) {
            TipoReportingEnum tipo = null;
            tipo = TipoReportingEnum.inverse(formatoSeleccionado);
            if (tipo != null) {
                try {
                    ReportingDTO repoDto = new ReportingDTO();
                    InputStream is = null;
                    repoDto.setFieldItem(paramList);
                    repoDto.setIstream(new ByteArrayInputStream(dto.getInforme().getBytes(Charset.forName("UTF-8"))));
                    repoDto.setTipo(tipo);

                    if (repoDto.getFieldItem() != null && !repoDto.getFieldItem().isEmpty()) {
                        InformesREDTO infoFiltro = new InformesREDTO();
                        InformesREDTO infovalue = null;
                        for (FieldItemDTO i : repoDto.getFieldItem()) {
                            if (i.isSubreport()) {
                                logger.info("###> CARGANDO SUBINFORME " + String.valueOf(i.getValue()));
                                infoFiltro.setFichero(i.getValue());
                                infovalue = informesREBusiness.findById(infoFiltro);
                                if (infovalue == null || infovalue.getInforme() == null) {
                                    logger.info("###> NO EXISTE");
                                }
                                i.setIs(new ByteArrayInputStream(infovalue.getInforme().getBytes(Charset.forName("UTF-8"))));
                            }
                        }
                    }
                    repoDto.setName(dto.getFichero());
                    logger.info("###> CARGANDO SUBINFORME " + dto.getFichero());
                    is = reportingBusiness.generarInforme(repoDto);

                    if (is != null) {
                        String fileName = null;
                        if (StringUtils.isBlank(dto.getFichero())) {
                            fileName = UUID.randomUUID().toString() + tipo.getExtension();
                        } else {
                            int pos = dto.getFichero().lastIndexOf(".");
                            if (pos > 0) {
                                fileName = dto.getFichero().substring(0, dto.getFichero().lastIndexOf("."));
                                fileName += tipo.getExtension();
                            } else {
                                fileName = dto.getFichero() + tipo.getExtension();
                            }
                        }
                        file = new GosStreamedContent(is, fileName, tipo.getContentType());

                        if (!StringUtils.isBlank(this.email)) {
                            String[] listMails = null;
                            if (this.email.indexOf(",") >= 0) {
                                listMails = this.email.split(",");
                                if (listMails != null) {
                                    for (int i = 0, max = listMails.length; i < max; i++) {
                                        listMails[i] = listMails[i].trim();
                                    }
                                }
                            } else {
                                listMails = new String[] { this.email };
                            }

                            EmailValidator validador = new EmailValidator();
                            try {
                                for (String item : listMails) {
                                    validador.validate(FacesContext.getCurrentInstance(), null, item);
                                }
                                AttachementDTO attach = new AttachementDTO();
                                attach.setName(fileName);
                                attach.setStream(is);
                                mailBusiness.sendMail(templateEmail, "GOSBILLING REPORTING", Arrays.asList(listMails), null, attach);
                                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERAR_INFORME_ENVIO_DIR, this.email)));
                            } catch (ValidatorException ve) {
                                file = null;
                                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERAR_INFORME_ENVIO_ERROR)));
                            }
                            // envío por email.
                        }
                        JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.TRUE);
                    } else {
                        file = null;
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERAR_INFORME_ERROR)));
                    }

                } catch (BusinessException e) {
                    logger.error(e.getMessage(), e);
                    logger.error("### < Error al generar el informe: " + String.valueOf(dto.getFichero()));
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
                } catch (RuleException re) {
                    logger.debug(re.getMessage(), re);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, re.getMessage()));
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), new BusinessException(ex.getMessage(), ex));
                    logger.error("### < Error al generar el informe: " + String.valueOf(dto.getFichero()));
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
                }
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERAR_INFORME_VAL_FORMATO)));
            }
            System.gc();
        }
    }

    public void cerrarVentana(ActionEvent evt) {
        visible = false;
    }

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
     * @return the informesREBusiness
     */
    public IInformesREBusiness getInformesREBusiness() {
        return informesREBusiness;
    }

    /**
     * @param informesREBusiness
     *            the informesREBusiness to set
     */
    public void setInformesREBusiness(IInformesREBusiness informesREBusiness) {
        this.informesREBusiness = informesREBusiness;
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
     * @return the tipos
     */
    public List<SelectItem> getTipos() {
        return tipos;
    }

    /**
     * @param tipos
     *            the tipos to set
     */
    public void setTipos(List<SelectItem> tipos) {
        this.tipos = tipos;
    }

    /**
     * @return the filtro
     */
    public InformesREDTO getFiltro() {
        return filtro;
    }

    /**
     * @param filtro
     *            the filtro to set
     */
    public void setFiltro(InformesREDTO filtro) {
        this.filtro = filtro;
    }

    /**
     * @return the load
     */
    public boolean isLoad() {
        return load;
    }

    /**
     * @param load
     *            the load to set
     */
    public void setLoad(boolean load) {
        this.load = load;
    }

    /**
     * @return the visible
     */
    public boolean isVisible() {
        return visible;
    }

    /**
     * @param visible
     *            the visible to set
     */
    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    /**
     * @return the paramList
     */
    public List<FieldItemDTO> getParamList() {
        return paramList;
    }

    /**
     * @param paramList
     *            the paramList to set
     */
    public void setParamList(List<FieldItemDTO> paramList) {
        this.paramList = paramList;
    }

    /**
     * @return the reportingBusiness
     */
    public IReportingBusiness getReportingBusiness() {
        return reportingBusiness;
    }

    /**
     * @param reportingBusiness
     *            the reportingBusiness to set
     */
    public void setReportingBusiness(IReportingBusiness reportingBusiness) {
        this.reportingBusiness = reportingBusiness;
    }

    /**
     * @return the file
     */
    public StreamedContent getFile() {
        return file;
    }

    /**
     * @param file
     *            the file to set
     */
    public void setFile(StreamedContent file) {
        this.file = file;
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
     * @return the formatoInforme
     */
    public List<SelectItem> getFormatoInforme() {
        return formatoInforme;
    }

    /**
     * @param formatoInforme
     *            the formatoInforme to set
     */
    public void setFormatoInforme(List<SelectItem> formatoInforme) {
        this.formatoInforme = formatoInforme;
    }

    /**
     * @return the formatoSeleccionado
     */
    public Integer getFormatoSeleccionado() {
        return formatoSeleccionado;
    }

    /**
     * @param formatoSeleccionado
     *            the formatoSeleccionado to set
     */
    public void setFormatoSeleccionado(Integer formatoSeleccionado) {
        this.formatoSeleccionado = formatoSeleccionado;
    }

    /**
     * @return the email
     */
    public String getEmail() {
        return email;
    }

    /**
     * @param email
     *            the email to set
     */
    public void setEmail(String email) {
        this.email = email;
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
     * @return the templateEmail
     */
    public String getTemplateEmail() {
        return templateEmail;
    }

    /**
     * @param templateEmail
     *            the templateEmail to set
     */
    public void setTemplateEmail(String templateEmail) {
        this.templateEmail = templateEmail;
    }

}
