package es.gossan.gosbilling.abonado.cc.bean;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoConsumoMinimoCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoConsumoMinimoCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;

public class CMAbonadoBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 3379452133915751544L;

    private static final Logger logger = Logger.getLogger(CMAbonadoBean.class);

    private IAbonadoConsumoMinimoCCBusiness abonadoConsumoMinimoCCBusiness;

    private List<AbonadoConsumoMinimoCCDTO> list = null;
    private List<AbonadoConsumoMinimoCCDTO> listEliminar = null;
    private AbonadoConsumoMinimoCCDTO dto;
    private AbonadoConsumoMinimoCCDTO vigente;
    private boolean visibleAlta;
    private boolean visibleHistorico;
    private SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

    @Override
    public void init() {
        listEliminar = new ArrayList<AbonadoConsumoMinimoCCDTO>();
        list = new ArrayList<AbonadoConsumoMinimoCCDTO>();
    }

    public void init4Abonado(AbonadosCCDTO abonado) {
        AbonadoConsumoMinimoCCDTO filtro = new AbonadoConsumoMinimoCCDTO();
        filtro.setCodAbonado(abonado.getId());
        filtro.setCodCliente(abonado.getCliente().getId());
        try {
            list = abonadoConsumoMinimoCCBusiness.obtenerVigente(filtro);
            if (list != null && !list.isEmpty()) {
                for (AbonadoConsumoMinimoCCDTO item : list) {
                    vigente = item;
                    break;
                }
            }

            list = abonadoConsumoMinimoCCBusiness.find(filtro);

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            // Error de sistema
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void guardar(ActionEvent event) {
        if (validacionPrevia() && validarSolape()) {
            list.add(dto);
            dto = new AbonadoConsumoMinimoCCDTO();
            actualizarVigente();
            visibleAlta = false;
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_CMA_INFO_CREADO)));
        }
    }

    /**
     * 
     */
    private void actualizarVigente() {
        vigente = null;
        if (list != null && !list.isEmpty()) {
            Date hoy = new Date();
            for (AbonadoConsumoMinimoCCDTO item : list) {
                if (UtilsEnum.instance.entre(item.getFecDesde(), item.getFecHasta(), hoy)) {
                    vigente = item;
                    break;
                }
            }
        }
    }

    public void abrirCrear(ActionEvent event) {
        visibleAlta = true;
        dto = new AbonadoConsumoMinimoCCDTO();
    }

    public void abrirHistorico(ActionEvent event) {
        visibleHistorico = true;
        if (list != null && list.size() > 1) {
            Collections.sort(list, ComparaCMAbonadoEnum.instance);
        }
    }

    public void prepareDelete(ActionEvent event) {
        dto = (AbonadoConsumoMinimoCCDTO) event.getComponent().getAttributes().get("ele");

    }

    public void eliminar(ActionEvent event) {
        if (dto != null) {
            list.remove(dto);
            if (dto.getCodAbonado() != null) {
                // indicará que no es nuevo.
                listEliminar.add(dto);
            }
            actualizarVigente();
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_CMA_INFO_ELIMINADO)));
        }
    }

    public void cerrarAlta(ActionEvent event) {
        visibleAlta = false;
    }

    public void cerrarHistorico(ActionEvent event) {
        visibleHistorico = false;
    }

    private boolean validacionPrevia() {
        boolean valido = true;
        if (dto.getFecDesde() == null) {
            // La fecha desde es obligatoria
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_CMA_VALIDAR_FECHA_DESDE_OBL)));
            valido = false;
        }

        if (dto.getFecHasta() != null && UtilsEnum.instance.compararFechas(dto.getFecDesde(), dto.getFecHasta()) > 0) {
            // La fecha desde debe ser superior a la fecha Hasta
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_CMA_VALIDAR_FECHA_DESDE)));
            valido = false;
        }

        if (dto.getImpMinimo() == null || dto.getImpMinimo() <= 0) {
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_CMA_VALIDAR_IMPORTE_OBL)));
            valido = false;
        }
        return valido;
    }

    private boolean validarSolape() {
        boolean valido = true;
        Collections.sort(list, ComparaCMAbonadoEnum.instance);
        for (AbonadoConsumoMinimoCCDTO item : list) {
            // dto está contenido en item o bien el item esta contenido en dto
            if ((UtilsEnum.instance.entre(item.getFecDesde(), item.getFecHasta(), dto.getFecDesde()))
                    || (UtilsEnum.instance.compararFechas(item.getFecDesde(), dto.getFecDesde()) > 0 && (dto.getFecHasta() == null || UtilsEnum.instance
                            .compararFechas(item.getFecDesde(), dto.getFecHasta()) <= 0))) {
                // No se puede crear el consumo mínimo indicado: Exsite un soale con el consumino con fecha desde '' y hasta ''.
                FacesContext.getCurrentInstance().addMessage(
                        null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                FinalKeyPropertiesEnum.MESSAGE_CMA_VALIDAR_SOLAPE, sdf.format(item.getFecDesde()),
                                item.getFecHasta() != null ? sdf.format(item.getFecHasta()) : "...")));
                valido = false;
                break;
            }
        }

        return valido;
    }

    /**
     * @return the abonadoConsumoMinimoCCBusiness
     */
    public IAbonadoConsumoMinimoCCBusiness getAbonadoConsumoMinimoCCBusiness() {
        return abonadoConsumoMinimoCCBusiness;
    }

    /**
     * @param abonadoConsumoMinimoCCBusiness
     *            the abonadoConsumoMinimoCCBusiness to set
     */
    public void setAbonadoConsumoMinimoCCBusiness(IAbonadoConsumoMinimoCCBusiness abonadoConsumoMinimoCCBusiness) {
        this.abonadoConsumoMinimoCCBusiness = abonadoConsumoMinimoCCBusiness;
    }

    /**
     * @return the list
     */
    public List<AbonadoConsumoMinimoCCDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<AbonadoConsumoMinimoCCDTO> list) {
        this.list = list;
    }

    /**
     * @return the dto
     */
    public AbonadoConsumoMinimoCCDTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public void setDto(AbonadoConsumoMinimoCCDTO dto) {
        this.dto = dto;
    }

    /**
     * @return the listEliminar
     */
    public List<AbonadoConsumoMinimoCCDTO> getListEliminar() {
        return listEliminar;
    }

    /**
     * @param listEliminar
     *            the listEliminar to set
     */
    public void setListEliminar(List<AbonadoConsumoMinimoCCDTO> listEliminar) {
        this.listEliminar = listEliminar;
    }

    /**
     * @return the visibleAlta
     */
    public boolean isVisibleAlta() {
        return visibleAlta;
    }

    /**
     * @param visibleAlta
     *            the visibleAlta to set
     */
    public void setVisibleAlta(boolean visibleAlta) {
        this.visibleAlta = visibleAlta;
    }

    /**
     * @return the visibleHistorico
     */
    public boolean isVisibleHistorico() {
        return visibleHistorico;
    }

    /**
     * @param visibleHistorico
     *            the visibleHistorico to set
     */
    public void setVisibleHistorico(boolean visibleHistorico) {
        this.visibleHistorico = visibleHistorico;
    }

    /**
     * @return the vigente
     */
    public AbonadoConsumoMinimoCCDTO getVigente() {
        return vigente;
    }

    /**
     * @param vigente
     *            the vigente to set
     */
    public void setVigente(AbonadoConsumoMinimoCCDTO vigente) {
        this.vigente = vigente;
    }

}
