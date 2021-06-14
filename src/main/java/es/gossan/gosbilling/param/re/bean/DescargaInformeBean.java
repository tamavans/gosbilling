package es.gossan.gosbilling.param.re.bean;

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
import es.gossan.gosbilling.incidencias.sp.bean.DescargaIncidenciaBean;
import es.gossan.gosbilling.param.re.business.IInformesREBusiness;
import es.gossan.gosbilling.param.re.dto.InformesREDTO;
import es.gossan.gosbilling.param.re.reporting.business.IReportingBusiness;
import es.gossan.gosbilling.param.re.reporting.dto.FieldItemDTO;
import es.gossan.gosbilling.param.re.reporting.dto.ReportingDTO;
import es.gossan.gosbilling.param.re.reporting.parser.ReportingException;
import es.gossan.gosbilling.param.re.reporting.parser.ReportingParserFacade;
import es.gossan.gosbilling.param.re.reporting.parser.TipoReportingEnum;

public class DescargaInformeBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -684866850595452852L;

    private static final Logger logger = Logger.getLogger(DescargaIncidenciaBean.class);

    private static final int DEFAULT_BUFFER_SIZE = 10240; // 10KB.

    private IInformesREBusiness informesREBusiness;
    private IReportingBusiness reportingBusiness;

    private InputStream is;
    private String fileName;

    @Override
    public void init() {
        is = null;
        String informe = JSFUtils.instance.getParameter(AttributeEnum.INFORME.name().toLowerCase());
        fileName = JSFUtils.instance.getParameter(AttributeEnum.NAME.name().toLowerCase());
        ;

        if (!StringUtils.isBlank(informe)) {
            try {
                generarInforme(informe);

                FacesContext.getCurrentInstance().responseComplete();
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            } catch (Exception e) {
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
    private void generarInforme(String informe) throws BusinessException, RuleException, ReportingException {
        InformesREDTO dto = null;
        ReportingDTO repoDto = new ReportingDTO();

        dto = new InformesREDTO();
        dto.setFichero(informe);

        dto = informesREBusiness.findById(dto);

        repoDto.setFieldItem(
                ReportingParserFacade.instance.getParser(new ByteArrayInputStream(dto.getInforme().getBytes(Charset.forName("UTF-8")))).parserData());
        if (repoDto.getFieldItem() != null && !repoDto.getFieldItem().isEmpty()) {
            InformesREDTO infoFiltro = new InformesREDTO();
            InformesREDTO infovalue = null;
            for (FieldItemDTO item : repoDto.getFieldItem()) {

                if (item.isSubreport()) {
                    logger.info("###> CARGANDO SUBINFORME " + String.valueOf(item.getValue()));
                    infoFiltro.setFichero(item.getValue());
                    infovalue = informesREBusiness.findById(infoFiltro);
                    if (infovalue == null || infovalue.getInforme() == null) {
                        logger.info("###> NO EXISTE");
                    }
                    item.setIs(new ByteArrayInputStream(infovalue.getInforme().getBytes(Charset.forName("UTF-8"))));
                } else {
                    String value = JSFUtils.instance.getParameter(item.getName());
                    if (!StringUtils.isBlank(value)) {
                        item.setValue(value);
                    }
                }
            }
        }
        repoDto.setName(dto.getFichero());
        repoDto.setIstream(new ByteArrayInputStream(dto.getInforme().getBytes(Charset.forName("UTF-8"))));
        repoDto.setTipo(TipoReportingEnum.PDF);
        is = reportingBusiness.generarInforme(repoDto);

        if (is != null) {
            if (!StringUtils.isBlank(fileName)) {
                fileName = StringUtils.substringBefore(fileName, ".") + TipoReportingEnum.PDF.getExtension();
            } else {
                fileName = StringUtils.substringBefore(dto.getFichero(), ".") + TipoReportingEnum.PDF.getExtension();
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

    public IInformesREBusiness getInformesREBusiness() {
        return informesREBusiness;
    }

    public void setInformesREBusiness(IInformesREBusiness informesREBusiness) {
        this.informesREBusiness = informesREBusiness;
    }

    public IReportingBusiness getReportingBusiness() {
        return reportingBusiness;
    }

    public void setReportingBusiness(IReportingBusiness reportingBusiness) {
        this.reportingBusiness = reportingBusiness;
    }

}
