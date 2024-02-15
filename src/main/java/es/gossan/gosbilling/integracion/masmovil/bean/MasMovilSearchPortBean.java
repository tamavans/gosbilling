package es.gossan.gosbilling.integracion.masmovil.bean;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.integracion.masmovil.IMasMovilBusiness;
import es.gossan.services.dto.telefonia.movil.ClienteTelfoniaDTO;
import es.gossan.services.dto.telefonia.movil.CodDescDTO;
import es.gossan.services.dto.telefonia.movil.LineaTelefonicaDTO;

public class MasMovilSearchPortBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = -1377679300547212155L;
    private static final Logger logger = Logger.getLogger(MasMovilSearchPortBean.class);

    private IMasMovilBusiness masMovilBusiness;

    private List<LineaTelefonicaDTO> list = null;
    private List<SelectItem> operadores = null;

    private String operadorDonante;
    private String telefono;
    private String contrato;
    private String nombreCliente;
    private Date fecDesde;
    private Date fecHasta;

    @Override
    public void init() {
        try {
            List<CodDescDTO> listaOperadores = masMovilBusiness.listadoOperadores("1");
            if (listaOperadores != null && !listaOperadores.isEmpty()) {
                operadores = new ArrayList<>();
                for (CodDescDTO oper : listaOperadores) {
                    operadores.add(new SelectItem(oper.getId(), oper.getDesc()));
                }
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void search() {
        try {
            LineaTelefonicaDTO filtro = new LineaTelefonicaDTO();
            if (!StringUtils.isBlank(telefono)) {
                filtro.setTelefono(telefono);
            }
            if (!StringUtils.isBlank(operadorDonante)) {
                filtro.setOperadorDonante(operadorDonante);
            }
            if (!StringUtils.isBlank(contrato)) {
                filtro.setCod(contrato);
            }
            if (!StringUtils.isBlank(nombreCliente)) {
                filtro.setTitular(new ClienteTelfoniaDTO());
                filtro.getTitular().setName(nombreCliente);
            }
            if (fecDesde != null) {
                filtro.setFecDesde(fecDesde);
            }
            if (fecHasta != null) {
                filtro.setFecHasta(fecHasta);
            }
            list = masMovilBusiness.consultaPortabilidades(filtro);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public IMasMovilBusiness getMasMovilBusiness() {
        return masMovilBusiness;
    }

    public void setMasMovilBusiness(IMasMovilBusiness masMovilBusiness) {
        this.masMovilBusiness = masMovilBusiness;
    }

    public List<LineaTelefonicaDTO> getList() {
        return list;
    }

    public void setList(List<LineaTelefonicaDTO> list) {
        this.list = list;
    }

    public List<SelectItem> getOperadores() {
        return operadores;
    }

    public void setOperadores(List<SelectItem> operadores) {
        this.operadores = operadores;
    }

    public String getOperadorDonante() {
        return operadorDonante;
    }

    public void setOperadorDonante(String operadorDonante) {
        this.operadorDonante = operadorDonante;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getContrato() {
        return contrato;
    }

    public void setContrato(String contrato) {
        this.contrato = contrato;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public Date getFecDesde() {
        return fecDesde;
    }

    public void setFecDesde(Date fecDesde) {
        this.fecDesde = fecDesde;
    }

    public Date getFecHasta() {
        return fecHasta;
    }

    public void setFecHasta(Date fecHasta) {
        this.fecHasta = fecHasta;
    }

}
