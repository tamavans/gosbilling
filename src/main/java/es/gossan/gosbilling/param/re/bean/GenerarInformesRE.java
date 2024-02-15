/**
 * 
 */
package es.gossan.gosbilling.param.re.bean;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;
import jakarta.faces.validator.ValidatorException;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.model.StreamedContent;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.MailBusinessException;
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
        // No hacemos nada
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
                List<InformesREDTO> auxList = new ArrayList<>();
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

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PLANTILLA_ENVIO_INFORMES);
            templateEmail = param.getValor();
        } catch (BusinessException e) {
            load = false;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            load = false;
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void handleInformes() {
        try {
            list = informesREBusiness.find(filtro);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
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
                String extension = param.getName().substring(param.getName().indexOf(".") + 1);
                setFormatoInforme(extension);
                param.setIstream(new ByteArrayInputStream(dto.getInforme().getBytes(StandardCharsets.UTF_8)));
                try {
                    param = reportingBusiness.obtenerParametros(param);
                    paramList = param.getFieldItem();
                    formatoSeleccionado = null;
                    visible = true;
                } catch (BusinessException e) {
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

    private void setFormatoInforme(String extension) {
        formatoInforme = new ArrayList<>();
        for (TipoReportingEnum item : TipoReportingEnum.values()) {
            if (extension.equals("xml") && !item.name().equals("PDF"))
                continue;
            formatoInforme.add(new SelectItem(item.getValue(), item.name()));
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
                    repoDto.setIstream(new ByteArrayInputStream(dto.getInforme().getBytes(StandardCharsets.UTF_8)));
                    repoDto.setTipo(tipo);

                    if (repoDto.getFieldItem() != null && !repoDto.getFieldItem().isEmpty()) {
                        InformesREDTO infoFiltro = new InformesREDTO();
                        InformesREDTO infovalue = null;
                        for (FieldItemDTO i : repoDto.getFieldItem()) {
                            if (i.isSubreport()) {
                                logger.info("###> CARGANDO SUBINFORME " + i.getValue());
                                infoFiltro.setFichero(i.getValue());
                                infovalue = informesREBusiness.findById(infoFiltro);
                                if (infovalue == null || infovalue.getInforme() == null) {
                                    logger.info("###> NO EXISTE");
                                    continue;
                                }
                                i.setIs(new ByteArrayInputStream(infovalue.getInforme().getBytes(StandardCharsets.UTF_8)));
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
                            sendByEmail(is, fileName, listMails, validador);
                        }
                        JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.TRUE);
                    } else {
                        file = null;
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERAR_INFORME_ERROR)));
                    }

                } catch (BusinessException e) {
                    logger.error(e.getMessage(), e);
                    logger.error("### < Error al generar el informe: " + dto.getFichero());
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
                } catch (RuleException re) {
                    logger.debug(re.getMessage(), re);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, re.getMessage()));
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), new BusinessException(ex.getMessage(), ex));
                    logger.error("### < Error al generar el informe: " + dto.getFichero());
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

    private void sendByEmail(InputStream is, String fileName, String[] listMails, EmailValidator validador) throws MailBusinessException {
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
    }

    public void cerrarVentana(ActionEvent evt) {
        visible = false;
    }

    public ITipoInformeREBusiness getTipoInformeREBusiness() {
        return tipoInformeREBusiness;
    }

    public void setTipoInformeREBusiness(ITipoInformeREBusiness tipoInformeREBusiness) {
        this.tipoInformeREBusiness = tipoInformeREBusiness;
    }

    public IInformesREBusiness getInformesREBusiness() {
        return informesREBusiness;
    }

    public void setInformesREBusiness(IInformesREBusiness informesREBusiness) {
        this.informesREBusiness = informesREBusiness;
    }

    public List<InformesREDTO> getList() {
        return list;
    }

    public void setList(List<InformesREDTO> list) {
        this.list = list;
    }

    public List<SelectItem> getTipos() {
        return tipos;
    }

    public void setTipos(List<SelectItem> tipos) {
        this.tipos = tipos;
    }

    public InformesREDTO getFiltro() {
        return filtro;
    }

    public void setFiltro(InformesREDTO filtro) {
        this.filtro = filtro;
    }

    public boolean isLoad() {
        return load;
    }

    public void setLoad(boolean load) {
        this.load = load;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public List<FieldItemDTO> getParamList() {
        return paramList;
    }

    public void setParamList(List<FieldItemDTO> paramList) {
        this.paramList = paramList;
    }

    public IReportingBusiness getReportingBusiness() {
        return reportingBusiness;
    }

    public void setReportingBusiness(IReportingBusiness reportingBusiness) {
        this.reportingBusiness = reportingBusiness;
    }

    public StreamedContent getFile() {
        return file;
    }

    public void setFile(StreamedContent file) {
        this.file = file;
    }

    public InformesREDTO getDto() {
        return dto;
    }

    public void setDto(InformesREDTO dto) {
        this.dto = dto;
    }

    public List<SelectItem> getFormatoInforme() {
        return formatoInforme;
    }

    public void setFormatoInforme(List<SelectItem> formatoInforme) {
        this.formatoInforme = formatoInforme;
    }

    public Integer getFormatoSeleccionado() {
        return formatoSeleccionado;
    }

    public void setFormatoSeleccionado(Integer formatoSeleccionado) {
        this.formatoSeleccionado = formatoSeleccionado;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public IMailBusiness getMailBusiness() {
        return mailBusiness;
    }

    public void setMailBusiness(IMailBusiness mailBusiness) {
        this.mailBusiness = mailBusiness;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public String getTemplateEmail() {
        return templateEmail;
    }

    public void setTemplateEmail(String templateEmail) {
        this.templateEmail = templateEmail;
    }

}
