package es.gossan.gosbilling.clientes.cc.bean;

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
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.business.IGestionDocumentalCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.GestionDocumentalCCDTO;

public class DescargaImgBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -7310695509752290543L;
    private static final Logger logger = Logger.getLogger(DescargaImgBean.class);

    private static final int DEFAULT_BUFFER_SIZE = 10240; // 10KB.
    private IGestionDocumentalCCBusiness gestionDocumentalCCBusiness;

    private GestionDocumentalCCDTO documento;
    private String fileName;

    @Override
    public void init() {
        String idFile = JSFUtils.instance.getParameter("idFile");
        if (!StringUtils.isBlank(idFile)) {
            try {
                documento = new GestionDocumentalCCDTO(Long.parseLong(idFile));
            } catch (Exception e) {
                documento = null;
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        }
    }

    public void onload(ComponentSystemEvent event) {
        // Prepare.
        FacesContext facesContext = FacesContext.getCurrentInstance();
        ExternalContext externalContext = facesContext.getExternalContext();
        HttpServletResponse response = (HttpServletResponse) externalContext.getResponse();

        InputStream input = null;
        BufferedOutputStream output = null;

        if (documento != null) {
            try {

                StreamedContent stream = gestionDocumentalCCBusiness.getFile(documento);
                // Open file.
                input = stream.getStream();

                // Init servlet response.
                response.reset();
                response.setHeader("Content-Type", stream.getContentType());
                // response.setHeader("Content-Length", String.valueOf(file.length()));
                response.setHeader("Content-Disposition", "inline; filename=\"" + fileName + "\"");
                output = new BufferedOutputStream(response.getOutputStream(), DEFAULT_BUFFER_SIZE);

                // Write file contents to response.
                byte[] buffer = new byte[DEFAULT_BUFFER_SIZE];
                int length;
                while ((length = input.read(buffer)) > 0) {
                    output.write(buffer, 0, length);
                }

                // Finalize task.
                output.flush();

                // Inform JSF that it doesn't need to handle response.
                // This is very important, otherwise you will get the following exception in the logs:
                // java.lang.IllegalStateException: Cannot forward after response has been committed.
                facesContext.responseComplete();
            } catch (Exception ex) {
                logger.debug(ex.getMessage(), ex);
            } finally {
                // Gently close streams.
                close(output);
                close(input);
                documento = null;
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

    public IGestionDocumentalCCBusiness getGestionDocumentalCCBusiness() {
        return gestionDocumentalCCBusiness;
    }

    public void setGestionDocumentalCCBusiness(IGestionDocumentalCCBusiness gestionDocumentalCCBusiness) {
        this.gestionDocumentalCCBusiness = gestionDocumentalCCBusiness;
    }

}
