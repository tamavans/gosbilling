package es.gossan.gosbilling.integracion.aeat.bean;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.integracion.aeat.business.AEATSIIBusiness;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.provision.pr.business.ISIILogManualPRBusiness;
import es.gossan.gosbilling.provision.pr.dto.SIILogManualPRDTO;
import es.gossan.it.aeat.sii.model.EnvelopeSII;
import es.gossan.it.aeat.sii.model.EnvelopeSIIResponse;
import es.gossan.it.aeat.sii.respuestasuministro.RespuestaLRFEmitidasType;
import es.gossan.it.aeat.sii.suministrolr.SuministroLRFacturasEmitidas;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.xml.bind.JAXB;

public class VerSIIBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = 6227599350311911438L;
    private static final Logger logger = Logger.getLogger(VerSIIBean.class);

    private ISIILogManualPRBusiness siiLogManualPRBusiness;
    private IParamGSBusiness paramGSBusiness;

    private List<SIILogManualPRDTO> ficheros;
    private SuministroLRFacturasEmitidas generado;
    private RespuestaLRFEmitidasType recibido;

    // fitrar resultados
    private Date maxFecha;
    private Date minFecha;
    private Integer tipo;// 0: Generar ficheros ; 1 : subir respuesta.
    private SIILogManualPRDTO selected;
    private String siiPath = null;

    @Override
    public void init() {
        selected = null;
        siiPath = null;
        generado = null;
        recibido = null;
        ficheros = null;

        try {
            ParamGSDTO p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SII_PATH);
            if (p != null && !StringUtils.isBlank(p.getValor())) {
                siiPath = p.getValor();
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }

        String sid = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());
        if (!StringUtils.isBlank(sid)) {
            try {
                selected = siiLogManualPRBusiness.findById(new SIILogManualPRDTO(Long.parseLong(sid)));

                loadFile();
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            }
        }
    }

    private void loadFile() {
        if (selected != null) {

            if (selected.getIndTipo() != null && selected.getIndTipo().intValue() == 1) {

                Path path = Paths.get(siiPath + AEATSIIBusiness.REC_DIR + selected.getFichero());
                EnvelopeSIIResponse respuesta = JAXB.unmarshal(path.toFile(), EnvelopeSIIResponse.class);
                if (respuesta != null && respuesta.getBody() != null) {
                    recibido = respuesta.getBody().getRespuestaLRFEmitidasType();
                }
            } else {
                Path path = Paths.get(siiPath + AEATSIIBusiness.GEN_DIR + selected.getFichero());
                EnvelopeSII respuesta = JAXB.unmarshal(path.toFile(), EnvelopeSII.class);
                if (respuesta != null && respuesta.getBody() != null) {
                    generado = respuesta.getBody().getSuministroLRFacturasEmitidas();
                }
            }
        }
    }

    public void buscarRegistros() {
        try {
            SIILogManualPRDTO filtro = new SIILogManualPRDTO();
            filtro.setFecMax(UtilsEnum.instance.limpiarFecha(maxFecha));
            filtro.setFecMin(UtilsEnum.instance.limpiarFecha(minFecha));
            filtro.setIndTipo(tipo);
            ficheros = siiLogManualPRBusiness.find(filtro);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public ISIILogManualPRBusiness getSiiLogManualPRBusiness() {
        return siiLogManualPRBusiness;
    }

    public void setSiiLogManualPRBusiness(ISIILogManualPRBusiness siiLogManualPRBusiness) {
        this.siiLogManualPRBusiness = siiLogManualPRBusiness;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public List<SIILogManualPRDTO> getFicheros() {
        return ficheros;
    }

    public void setFicheros(List<SIILogManualPRDTO> ficheros) {
        this.ficheros = ficheros;
    }

    public SuministroLRFacturasEmitidas getGenerado() {
        return generado;
    }

    public void setGenerado(SuministroLRFacturasEmitidas generado) {
        this.generado = generado;
    }

    public RespuestaLRFEmitidasType getRecibido() {
        return recibido;
    }

    public void setRecibido(RespuestaLRFEmitidasType recibido) {
        this.recibido = recibido;
    }

    public Date getMaxFecha() {
        return maxFecha;
    }

    public void setMaxFecha(Date maxFecha) {
        this.maxFecha = maxFecha;
    }

    public Date getMinFecha() {
        return minFecha;
    }

    public void setMinFecha(Date minFecha) {
        this.minFecha = minFecha;
    }

    public Integer getTipo() {
        return tipo;
    }

    public void setTipo(Integer tipo) {
        this.tipo = tipo;
    }

    public SIILogManualPRDTO getSelected() {
        return selected;
    }

    public void setSelected(SIILogManualPRDTO selected) {
        this.selected = selected;
    }

    public String getSiiPath() {
        return siiPath;
    }

    public void setSiiPath(String siiPath) {
        this.siiPath = siiPath;
    }

}
