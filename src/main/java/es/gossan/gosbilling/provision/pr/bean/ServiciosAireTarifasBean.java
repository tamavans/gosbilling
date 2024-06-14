package es.gossan.gosbilling.provision.pr.bean;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.MissingResourceException;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.file.UploadedFile;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.primefaces.util.GossanUploadedFile;
import es.gossan.core.utils.CSVLine;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.integracion.telefonia.AireUtils;
import es.gossan.gosbilling.integracion.telefonia.IAireBusiness;
import es.gossan.services.dto.telefonia.movil.CambioTarifaDTO;
import es.gossan.services.dto.telefonia.movil.ErrorDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

public class ServiciosAireTarifasBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = -4029272476912838737L;
    private static final Logger logger = Logger.getLogger(ServiciosAireTarifasBean.class);
    private static final char SEPARATOR = ';';

    private IAireBusiness aireBusiness;

    private UploadedFile file;
    private String output;

    @Override
    public void init() {
        output = "";
    }

    public String volver() {
        return StaticRed.HOME + StaticRed.JSF_STATIC_REDIRECT;
    }

    public void handleFileUpload(FileUploadEvent event) {
        try {
            if (file != null)
                file.delete();

            file = new GossanUploadedFile(event.getFile());
        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }
    }

    public List<ErrorDTO> ejecutar() {
        List<ErrorDTO> errList = new ArrayList<>();
        output = "";

        if (file == null) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_AIRE_CAMPO_OBL_FILE)));
            return errList;
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), "UTF-8"))) {

            int pos = 1;
            String line = null;

            while ((line = reader.readLine()) != null) {
                CambioTarifaDTO dto = readline(line);
                ErrorDTO err = new ErrorDTO();
                err.setError(true);

                if (dto != null) {

                    try {
                        err = aireBusiness.setTarifas(dto);
                        if (err != null && !StringUtils.isBlank(err.getMessage())) {
                            String codError = AireUtils.getCodError(err);
                            err.setMessage(
                                    String.format("Línea %d, %s, [%s: %s]", pos, dto, codError, UtilsMessagesEnum.instance.getError(codError)));
                        }
                    } catch (BusinessException | MissingResourceException e) {
                        logger.error(e.getMessage(), e);
                        err.setMessage(String.format("Línea %d, %s : %s", pos, dto, e.getMessage()));
                    }

                } else {
                    String message = String.format("Línea %d no cumple con el formato: '%s'", pos, line);
                    err.setMessage(message);
                }

                if (err != null && !StringUtils.isBlank(err.getMessage())) {
                    output = output.concat(err.getMessage()).concat("\n");
                }
                errList.add(err);
                pos++;

                if (err != null && !err.getError() && err.getError().booleanValue()) {
                    logger.error(err.getMessage());
                }
            }

            file.delete();
            file = null;

            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));

        } catch (IOException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }

        return errList;
    }

    private CambioTarifaDTO readline(String line) {
        CambioTarifaDTO dto = null;
        if (!StringUtils.isBlank(line)) {
            // 0 TERMINAL: 1 TARIFA

            String[] valores = CSVLine.reader.match(line, SEPARATOR, 2);
            if (valores.length == 2) {
                dto = new CambioTarifaDTO(AireUtils.formatoTerminal(valores[0].trim()), valores[1].trim());
            }
        }
        return dto;
    }

    public static long getSerialversionuid() {
        return serialVersionUID;
    }

    public static Logger getLogger() {
        return logger;
    }

    public UploadedFile getFile() {
        return file;
    }

    public String getOutput() {
        return output;
    }

    public void setOutput(String output) {
        this.output = output;
    }

    public void setAireBusiness(IAireBusiness aireBusiness) {
        this.aireBusiness = aireBusiness;
    }
}
