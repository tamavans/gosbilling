package es.gossan.gosbilling.param.re.bean;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;

import javax.faces.application.FacesMessage;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.faces.event.ComponentSystemEvent;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.model.StreamedContent;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.param.re.reporting.business.IReportingBusiness;

public class DescargaReciboBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = -1706679951390736679L;

    private static final Logger logger = Logger.getLogger(DescargaReciboBean.class);

    private static final int DEFAULT_BUFFER_SIZE = 10240; // 10KB.

    private IReportingBusiness reportingBusiness;

    private StreamedContent recibo;

    @Override
    public void init() {
        recibo = null;
        String paramNumFactInterno = JSFUtils.instance.getParameter(AttributeEnum.NUM_FACTINTERNO.name().toLowerCase());
        String paramNumFact = JSFUtils.instance.getParameter(AttributeEnum.NUM_FACT.name().toLowerCase());

        if (!StringUtils.isBlank(paramNumFactInterno)) {
            try {
                recibo = reportingBusiness.generarRecibo(Long.parseLong(paramNumFactInterno), paramNumFact);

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
        }
    }

    public void onload(ComponentSystemEvent event) {
        // Prepare.
        FacesContext facesContext = FacesContext.getCurrentInstance();
        ExternalContext externalContext = facesContext.getExternalContext();
        HttpServletResponse response = (HttpServletResponse) externalContext.getResponse();

        BufferedInputStream input = null;
        BufferedOutputStream output = null;

        if (recibo != null) {
            try {
                facesContext.responseComplete();

                // Init servlet response.
                response.reset();
                response.setHeader("Content-Type", recibo.getContentType());
                // response.setHeader("Content-Length", String.valueOf(file.length()));
                response.setHeader("Content-Disposition", "inline; filename=\"" + recibo.getName() + "\"");
                output = new BufferedOutputStream(response.getOutputStream(), DEFAULT_BUFFER_SIZE);

                // Write file contents to response.
                byte[] buffer = new byte[DEFAULT_BUFFER_SIZE];
                int length;
                InputStream is = recibo.getStream();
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

    public IReportingBusiness getReportingBusiness() {
        return reportingBusiness;
    }

    public void setReportingBusiness(IReportingBusiness reportingBusiness) {
        this.reportingBusiness = reportingBusiness;
    }

}
