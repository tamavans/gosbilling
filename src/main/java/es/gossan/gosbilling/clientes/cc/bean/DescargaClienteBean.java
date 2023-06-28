package es.gossan.gosbilling.clientes.cc.bean;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.Closeable;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import javax.faces.application.FacesMessage;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.faces.event.ComponentSystemEvent;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.business.IClienteCheckDomainBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class DescargaClienteBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -7310695509752290543L;
    private static final Logger logger = Logger.getLogger(DescargaClienteBean.class);

    private static final int DEFAULT_BUFFER_SIZE = 10240; // 10KB.

    private IClienteCheckDomainBusiness clienteCheckDomainBusiness;
    private IParamGSBusiness paramGSBusiness;

    private String urlFile;
    private String fileName;

    @Override
    public void init() {
        String urlServiciosExternos = "/gossresources/FacadeServlet?GetConn=jdbc.1";
        try {
            String id = JSFUtils.instance.getParameter(Constantes.ImpresionContratoParam.COD);
            String codSec = JSFUtils.instance.getParameter(Constantes.ImpresionContratoParam.SEC);
            String abId = JSFUtils.instance.getParameter(Constantes.ImpresionContratoParam.ABID);
            String abSec = JSFUtils.instance.getParameter(Constantes.ImpresionContratoParam.ABSEQ);

            fileName = JSFUtils.instance.getParameter(AttributeEnum.NAME.name().toLowerCase());
            if (StringUtils.isBlank(fileName)) {
                fileName = "contrato.pdf";
            }

            if (!StringUtils.isBlank(id)) {

                // lanza una excepción si el usuario está fuera del dominio
                clienteCheckDomainBusiness.comprobarDominio(new ClienteCCDTO(Long.parseLong(id)));

                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SERVICIOS_EXTERNOS);
                if (param != null) {
                    urlServiciosExternos = param.getValor();
                    if (StringUtils.isBlank(urlServiciosExternos)) {
                        urlServiciosExternos = "/gossresources/FacadeServlet?GetConn=jdbc.1";
                    }
                }

                String key = JSFUtils.instance.getParameter(AttributeEnum.KEY.name().toLowerCase());
                if (!StringUtils.isBlank(key)) {
                    param = paramGSBusiness.obtenerParametro(key);
                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                        urlFile = urlServiciosExternos + StringUtils.trim(param.getValor());
                        urlFile += "&" + Constantes.ImpresionContratoParam.COD + "=" + id + //
                                "&" + Constantes.ImpresionContratoParam.SEC + "=" + codSec;
                    }
                }

                if (!StringUtils.isBlank(abId)) {
                    urlFile += "&" + Constantes.ImpresionContratoParam.ABID + "=" + abId;
                }
                if (!StringUtils.isBlank(abSec)) {
                    urlFile += "&" + Constantes.ImpresionContratoParam.ABSEQ + "=" + abSec;
                }

                GosUser user = JSFUtils.instance.getUser();
                if (!StringUtils.isBlank(user.getPersonalName())) {
                    try {
                        urlFile += "&" + Constantes.ImpresionContratoParam.USER + "="
                                + URLEncoder.encode(user.getPersonalName(), StandardCharsets.UTF_8.name());
                    } catch (UnsupportedEncodingException e) {
                        logger.error(e.getMessage());
                    }
                }
            }
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(be.getMessage())));
        } catch (RuleException e) {
            urlFile = null;
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void onload(ComponentSystemEvent event) {
        // Prepare.
        FacesContext facesContext = FacesContext.getCurrentInstance();
        ExternalContext externalContext = facesContext.getExternalContext();
        HttpServletResponse response = (HttpServletResponse) externalContext.getResponse();

        BufferedInputStream input = null;
        BufferedOutputStream output = null;

        if (!StringUtils.isBlank(urlFile)) {
            try {
                URL url = new URL(urlFile);
                // Open file.
                input = new BufferedInputStream(url.openStream());

                // Init servlet response.
                response.reset();
                response.setHeader("Content-Type", "application/pdf");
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
            }
        }
    }

    private void close(Closeable resource) {
        if (resource != null) {
            try {
                resource.close();
            } catch (IOException e) {
                logger.error(e.getMessage(), e);
            }
        }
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

    public void setClienteCheckDomainBusiness(IClienteCheckDomainBusiness clienteCheckDomainBusiness) {
        this.clienteCheckDomainBusiness = clienteCheckDomainBusiness;
    }

}
