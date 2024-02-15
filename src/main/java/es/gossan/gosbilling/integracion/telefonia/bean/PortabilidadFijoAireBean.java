package es.gossan.gosbilling.integracion.telefonia.bean;

import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.integracion.telefonia.IAireFijoBusiness;
import es.gossan.services.dto.telefonia.fijo.ConsultaPortabilidadDTO;
import es.gossan.services.dto.telefonia.movil.CodDescDTO;

public class PortabilidadFijoAireBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6118315363532058371L;

    public IAireFijoBusiness aireFijoBusiness;

    private List<ConsultaPortabilidadDTO> listado = null;
    private List<CodDescDTO> estadosPortabilidad;

    private String estado;

    public PortabilidadFijoAireBean() {
    }

    @Override
    public void init() {
        estadosPortabilidad = aireFijoBusiness.obtenerEstadosPortabilidad();
    }

    public void buscar() {
        try {
            listado = aireFijoBusiness.buscarPortabilidades(estado);
        } catch (BusinessException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public List<ConsultaPortabilidadDTO> getListado() {
        return listado;
    }

    public void setListado(List<ConsultaPortabilidadDTO> listado) {
        this.listado = listado;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public IAireFijoBusiness getAireFijoBusiness() {
        return aireFijoBusiness;
    }

    public void setAireFijoBusiness(IAireFijoBusiness aireFijoBusiness) {
        this.aireFijoBusiness = aireFijoBusiness;
    }

    public List<CodDescDTO> getEstadosPortabilidad() {
        return estadosPortabilidad;
    }

    public void setEstadosPortabilidad(List<CodDescDTO> estadosPortabilidad) {
        this.estadosPortabilidad = estadosPortabilidad;
    }

}
