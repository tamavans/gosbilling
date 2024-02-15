package es.gossan.gosbilling.process.bean;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.ssh.business.ISSHBusiness;

public class ClienteRatingTarifBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -4305341736666191912L;
    private Logger logger = Logger.getLogger(ClienteRatingTarifBean.class);

    // Business
    private IParamGSBusiness paramGSBusiness;
    private ISSHBusiness sshBusiness;

    // Atributos
    private List<SelectItem> cdrs;
    private Long time;
    private Double velocidad;
    private String command = null;

    private CallBackAction cbAction;

    // flags
    private boolean visible;

    @Override
    public void init() {
        try {
            ParamGSDTO param = null;

            visible = false;

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.RA_TAMCDR);

            if (param != null && !StringUtils.isBlank(param.getValor())) {
                command = param.getValor();
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.RA_CDRTASACIONVELOCIDADHORA);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                velocidad = Double.parseDouble(param.getValor());
            }

            param = null;
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }
    }

    public void abrir() {

        int iRegsTot = 0;
        int iRegs = 0;
        String line;
        ByteArrayOutputStream baos = null;
        BufferedReader brStdIn = null;
        visible = true;
        cdrs = null;
        time = null;

        baos = new ByteArrayOutputStream();
        try {
            int error = sshBusiness.createConexionSSH(command, baos);

            if (error == 0) {
                cdrs = new ArrayList<SelectItem>();
                brStdIn = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(baos.toByteArray())));

                try {
                    while ((line = brStdIn.readLine()) != null) {
                        iRegs = Integer.parseInt(line.substring(0, line.lastIndexOf("/")).trim());

                        if (iRegs > 0) {
                            if (line.indexOf("total") == -1 || (line.indexOf("total") >= 0 && line.indexOf("/") >= 0)) {
                                cdrs.add(new SelectItem(iRegs, line.substring(line.lastIndexOf("/") + 1)));
                            } else {
                                iRegsTot = iRegs;
                            }
                        }
                    }

                    time = (long) ((iRegsTot / velocidad) * 60) + 2;
                } catch (NumberFormatException e) {
                    logger.error(e.getMessage(), e);
                } catch (IOException e) {
                    logger.error(e.getMessage(), e);
                } finally {

                    if (baos != null) {
                        try {
                            baos.close();
                        } catch (IOException e) {
                            logger.error(e.getMessage(), e);
                        }
                    }

                    if (brStdIn != null) {
                        try {
                            brStdIn.close();
                        } catch (IOException e) {
                            logger.error(e.getMessage(), e);
                        }
                    }
                }

            }
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(be.getMessage())));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));

        }
    }

    // muestra el popup y registra el listener para llamarlo cuando finalice la acción.
    public void abrir(CallBackAction cba) {
        cbAction = cba;
        abrir();
    }

    public void cerrar() {
        visible = false;
    }

    public void lanzarAccion(ActionEvent evt) {
        if (cbAction != null) {
            cbAction.action();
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

    /**
     * @return the cdrs
     */
    public List<SelectItem> getCdrs() {
        return cdrs;
    }

    /**
     * @param cdrs
     *            the cdrs to set
     */
    public void setCdrs(List<SelectItem> cdrs) {
        this.cdrs = cdrs;
    }

    /**
     * @return the time
     */
    public Long getTime() {
        return time;
    }

    /**
     * @param time
     *            the time to set
     */
    public void setTime(Long time) {
        this.time = time;
    }

    /**
     * @return the velocidad
     */
    public Double getVelocidad() {
        return velocidad;
    }

    /**
     * @param velocidad
     *            the velocidad to set
     */
    public void setVelocidad(Double velocidad) {
        this.velocidad = velocidad;
    }

    /**
     * @return the command
     */
    public String getCommand() {
        return command;
    }

    /**
     * @param command
     *            the command to set
     */
    public void setCommand(String command) {
        this.command = command;
    }

    /**
     * @return the cbAction
     */
    public CallBackAction getCbAction() {
        return cbAction;
    }

    /**
     * @param cbAction
     *            the cbAction to set
     */
    public void setCbAction(CallBackAction cbAction) {
        this.cbAction = cbAction;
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

    public ISSHBusiness getSshBusiness() {
        return sshBusiness;
    }

    public void setSshBusiness(ISSHBusiness sshBusiness) {
        this.sshBusiness = sshBusiness;
    }

}
