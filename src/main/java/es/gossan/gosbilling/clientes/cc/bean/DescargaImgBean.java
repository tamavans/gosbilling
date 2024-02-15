package es.gossan.gosbilling.clientes.cc.bean;

import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.InputStream;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.core5.http.HttpHeaders;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.dto.StreamDTO;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.gosbilling.clientes.cc.business.IGestionDocumentalCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.GestionDocumentalCCDTO;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ComponentSystemEvent;
import jakarta.servlet.http.HttpServletResponse;

public class DescargaImgBean extends BasicBean {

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
            }
        }
    }

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void onload(ComponentSystemEvent event) {
        try {
            if (documento != null) {
                FacesContext facesContext = FacesContext.getCurrentInstance();
                ExternalContext externalContext = facesContext.getExternalContext();
                HttpServletResponse response = (HttpServletResponse) externalContext.getResponse();

                StreamDTO stream = gestionDocumentalCCBusiness.getFile(documento);

                response.reset();
                response.setHeader(HttpHeaders.CONTENT_TYPE, stream.getContentType());
                response.setHeader("Content-Disposition", "inline; filename=\"" + fileName + "\"");

                try (InputStream input = new ByteArrayInputStream(stream.getStream());
                        BufferedOutputStream output = new BufferedOutputStream(response.getOutputStream(), DEFAULT_BUFFER_SIZE)) {

                    // Write file contents to response.
                    byte[] buffer = new byte[DEFAULT_BUFFER_SIZE];
                    int length;
                    while ((length = input.read(buffer)) > 0) {
                        output.write(buffer, 0, length);
                    }

                    output.flush();

                    // Inform JSF that it doesn't need to handle response.
                    // This is very important, otherwise you will get the following exception in the logs:
                    // java.lang.IllegalStateException: Cannot forward after response has been committed.
                    facesContext.responseComplete();
                }
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    public void setGestionDocumentalCCBusiness(IGestionDocumentalCCBusiness gestionDocumentalCCBusiness) {
        this.gestionDocumentalCCBusiness = gestionDocumentalCCBusiness;
    }
}
