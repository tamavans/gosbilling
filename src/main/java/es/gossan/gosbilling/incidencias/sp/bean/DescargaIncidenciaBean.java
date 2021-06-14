package es.gossan.gosbilling.incidencias.sp.bean;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;

import javax.faces.application.FacesMessage;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.faces.event.ComponentSystemEvent;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.incidencias.sp.business.IIncidenciasPasosSPBusiness;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasPasosSPDTO;
import es.gossan.gosbilling.param.re.business.IInformesREBusiness;
import es.gossan.gosbilling.param.re.dto.InformesREDTO;
import es.gossan.gosbilling.param.re.reporting.business.IReportingBusiness;
import es.gossan.gosbilling.param.re.reporting.dto.FieldItemDTO;
import es.gossan.gosbilling.param.re.reporting.dto.ReportingDTO;
import es.gossan.gosbilling.param.re.reporting.parser.ReportingException;
import es.gossan.gosbilling.param.re.reporting.parser.ReportingParserFacade;
import es.gossan.gosbilling.param.re.reporting.parser.TipoReportingEnum;
import es.gossan.gosbilling.param.sp.business.INotificacionesSPBusiness;
import es.gossan.gosbilling.param.sp.dto.NotificacionesSPDTO;

public class DescargaIncidenciaBean extends BasicBean {

    public final INotificacionesSPBusiness getNotificacionesSPBusiness() {
        return notificacionesSPBusiness;
    }

    public final void setNotificacionesSPBusiness(INotificacionesSPBusiness notificacionesSPBusiness) {
        this.notificacionesSPBusiness = notificacionesSPBusiness;
    }

    /**
     * serial uid
     */
    private static final long serialVersionUID = -7310695509752290543L;
    private static final Logger logger = Logger.getLogger(DescargaIncidenciaBean.class);

    private static final int DEFAULT_BUFFER_SIZE = 10240; // 10KB.

    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;
    private IInformesREBusiness informesREBusiness;
    private IReportingBusiness reportingBusiness;
    private INotificacionesSPBusiness notificacionesSPBusiness;
    private ParteTrabajoBean parteTrabajoBean;

    private InputStream is;
    private String fileName;

    @Override
    public void init() {
        is = null;
        String id = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());
        String parteTrabajo = JSFUtils.instance.getParameter(AttributeEnum.PARTE_TRABAJO.name().toLowerCase()); // Indica que el parte de trabajo será
                                                                                                                // un PDF rellenable
        String codCliente = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());
        fileName = JSFUtils.instance.getParameter(AttributeEnum.NAME.name().toLowerCase());

        if (!StringUtils.isBlank(id)) {
            try {
                if (StringUtils.isBlank(parteTrabajo)) {
                    parteTrabajoDefault(id, codCliente);
                } else {
                    IncidenciasPasosSPDTO selected = incidenciasPasosSPBusiness.findById(new IncidenciasPasosSPDTO(Long.parseLong(id)));
                    if (selected != null) {
                        is = new ByteArrayInputStream(parteTrabajoBean.obtener(selected));
                        if (is == null) {
                            parteTrabajoDefault(id, String.valueOf(selected.getIncidencia().getCliente().getId()));
                        } else {
                            fileName = "";
                            if (selected.getIncidencia().getCliente() != null && selected.getIncidencia().getCliente().getId() != null) {
                                fileName += "C" + String.valueOf(selected.getIncidencia().getCliente().getId());
                            }
                            fileName += "_INC" + String.valueOf(selected.getIncidencia().getId());
                            fileName += TipoReportingEnum.PDF.getExtension();
                        }
                    }
                }
                FacesContext.getCurrentInstance().responseComplete();
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            } catch (ReportingException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
            }
        } else {
            // todo no hay elemento seleccionado.
        }
    }

    /**
     * @param id
     * @param codCliente
     * @throws BusinessException
     * @throws RuleException
     * @throws ReportingException
     */
    private void parteTrabajoDefault(String id, String codCliente) throws BusinessException, RuleException, ReportingException {
        InformesREDTO dto = null;
        ReportingDTO repoDto = new ReportingDTO();
        IncidenciasPasosSPDTO incidenciaPasosSPDTO;
        NotificacionesSPDTO notificacionDTO = new NotificacionesSPDTO();

        dto = new InformesREDTO();
        /*
         * Verifico si en las notificaciones existe algún parte para este tipo de incidencia.
         */
        incidenciaPasosSPDTO = incidenciasPasosSPBusiness.findById(new IncidenciasPasosSPDTO(Long.parseLong(id)));

        notificacionDTO.setTrabajo(incidenciaPasosSPDTO.getTrabajo());
        notificacionDTO.setTipo(incidenciaPasosSPDTO.getTipo());
        notificacionDTO.setEstado(incidenciaPasosSPDTO.getEstado());
        notificacionDTO = notificacionesSPBusiness.obtenerNotificacion(notificacionDTO);

        if (notificacionDTO != null && notificacionDTO.getInforme() != null && !StringUtils.isBlank(notificacionDTO.getInforme().getFichero())) {
            dto.setFichero(notificacionDTO.getInforme().getFichero());
        } else {
            dto.setFichero("PARTE_TRABAJO.xml");
        }

        dto = informesREBusiness.findById(dto);

        repoDto.setFieldItem(
                ReportingParserFacade.instance.getParser(new ByteArrayInputStream(dto.getInforme().getBytes(Charset.forName("UTF-8")))).parserData());
        if (repoDto.getFieldItem() != null && !repoDto.getFieldItem().isEmpty()) {
            InformesREDTO infoFiltro = new InformesREDTO();
            InformesREDTO infovalue = null;
            for (FieldItemDTO item : repoDto.getFieldItem()) {
                if (StringUtils.equalsIgnoreCase(item.getName(), "COD_INCIDENCIA")) {
                    item.setValue(id);
                }

                if (item.isSubreport()) {
                    logger.info("###> CARGANDO SUBINFORME " + String.valueOf(item.getValue()));
                    infoFiltro.setFichero(item.getValue());
                    infovalue = informesREBusiness.findById(infoFiltro);
                    if (infovalue == null || infovalue.getInforme() == null) {
                        logger.info("###> NO EXISTE");
                    }
                    item.setIs(new ByteArrayInputStream(infovalue.getInforme().getBytes(Charset.forName("UTF-8"))));
                }
            }
        }
        repoDto.setName(dto.getFichero());
        repoDto.setIstream(new ByteArrayInputStream(dto.getInforme().getBytes(Charset.forName("UTF-8"))));
        repoDto.setTipo(TipoReportingEnum.PDF);
        is = reportingBusiness.generarInforme(repoDto);

        if (is != null) {
            if (StringUtils.isBlank(fileName)) {
                fileName = "";
                if (!StringUtils.isBlank(codCliente)) {
                    fileName += "C" + String.valueOf(codCliente);
                }
                fileName += "_INC" + String.valueOf(id);
                fileName += TipoReportingEnum.PDF.getExtension();
            } else {
                fileName = StringUtils.substringBeforeLast(fileName, ".") + TipoReportingEnum.PDF.getExtension();
            }
        } else {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIAS_BUSCADOR_ERROR_PARTE_TRABAJO)));
        }
    }

    public void onload(ComponentSystemEvent event) {
        // Prepare.
        FacesContext facesContext = FacesContext.getCurrentInstance();
        ExternalContext externalContext = facesContext.getExternalContext();
        HttpServletResponse response = (HttpServletResponse) externalContext.getResponse();

        BufferedInputStream input = null;
        BufferedOutputStream output = null;

        if (is != null) {
            try {
                facesContext.responseComplete();

                // Init servlet response.
                response.reset();
                response.setHeader("Content-Type", "application/pdf");
                // response.setHeader("Content-Length", String.valueOf(file.length()));
                response.setHeader("Content-Disposition", "inline; filename=\"" + fileName + "\"");
                output = new BufferedOutputStream(response.getOutputStream(), DEFAULT_BUFFER_SIZE);

                // Write file contents to response.
                byte[] buffer = new byte[DEFAULT_BUFFER_SIZE];
                int length;
                while ((length = is.read(buffer)) > 0) {
                    output.write(buffer, 0, length);
                }

                // Finalize task.
                output.flush();

                // Inform JSF that it doesn't need to handle response.
                // This is very important, otherwise you will get the following exception in the logs:
                // java.lang.IllegalStateException: Cannot forward after response has been committed.
            } catch (Exception ex) {
                logger.debug(ex.getMessage(), ex);
            } finally {
                // Gently close streams.
                close(output);
                close(input);
            }
        }

    }

    private void close(Closeable resource) {
        if (resource != null) {
            try {
                resource.close();
            } catch (IOException e) {
                // Do your thing with the exception. Print it, log it or mail it. It may be useful to
                // know that this will generally only be thrown when the client aborted the download.
                e.printStackTrace();
            }
        }
    }

    /**
     * @return the informesREBusiness
     */
    public final IInformesREBusiness getInformesREBusiness() {
        return informesREBusiness;
    }

    /**
     * @param informesREBusiness
     *            the informesREBusiness to set
     */
    public final void setInformesREBusiness(IInformesREBusiness informesREBusiness) {
        this.informesREBusiness = informesREBusiness;
    }

    /**
     * @return the reportingBusiness
     */
    public final IReportingBusiness getReportingBusiness() {
        return reportingBusiness;
    }

    /**
     * @param reportingBusiness
     *            the reportingBusiness to set
     */
    public final void setReportingBusiness(IReportingBusiness reportingBusiness) {
        this.reportingBusiness = reportingBusiness;
    }

    /**
     * @return the incidenciasPasosSPBusiness
     */
    public final IIncidenciasPasosSPBusiness getIncidenciasPasosSPBusiness() {
        return incidenciasPasosSPBusiness;
    }

    /**
     * @param incidenciasPasosSPBusiness
     *            the incidenciasPasosSPBusiness to set
     */
    public final void setIncidenciasPasosSPBusiness(IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness) {
        this.incidenciasPasosSPBusiness = incidenciasPasosSPBusiness;
    }

    /**
     * @return the parteTrabajoBean
     */
    public final ParteTrabajoBean getParteTrabajoBean() {
        return parteTrabajoBean;
    }

    /**
     * @param parteTrabajoBean
     *            the parteTrabajoBean to set
     */
    public final void setParteTrabajoBean(ParteTrabajoBean parteTrabajoBean) {
        this.parteTrabajoBean = parteTrabajoBean;
    }

}
