package es.gossan.gosbilling.process.bean;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.gosbilling.facturas.bi.business.IPeriodosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;

/**
 * Bean que controla el popup para lanzar procesos de clientes.
 * 
 * @author jmsanchezmartagon
 * 
 */
public class PasoContabilidadClienteBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6653484679099974913L;

    private Logger logger = Logger.getLogger(PasoContabilidadClienteBean.class);

    private IPeriodosBIBusiness periodosBIBusiness;

    // valores formulario
    private List<SelectItem> periodos;
    private Long codPeriodo;
    private Long cliente;
    private Long clienteDesde;
    private Long clienteHasta;
    private String fichero;
    private boolean simulacion;
    private String mail;
    private CallBackAction cbAction;
    private List<SelectItem> items;

    // flags
    private boolean visible;

    @Override
    public void init() {
        List<PeriodosBIDTO> elist = null;
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        simulacion = true;
        visible = false;

        try {

            periodos = new ArrayList<SelectItem>();
            // elist = periodosBIBusiness.findAll(null);
            PeriodosBIDTO filtro = new PeriodosBIDTO();
            filtro.setIndMostrar(1);
            filtro.setFechaLimite(periodosBIBusiness.fechaLimiteMostrarPeriodosCombo());
            elist = periodosBIBusiness.find(filtro);

            if (elist != null && !elist.isEmpty()) {
                for (PeriodosBIDTO item : elist) {
                    periodos.add(new SelectItem(item.getId(),
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CARGOS_EXTRA_CICLOS_PERIODOS,
                                    String.valueOf(item.getCodCiclo()), sdf.format(item.getFecDesde()), sdf.format(item.getFecHasta()))));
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

    public void abrir() {
        visible = true;
        simulacion = true;
        cliente = null;
        clienteHasta = null;
        clienteDesde = null;
        codPeriodo = null;
        fichero = null;
        items = null;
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
        if (this.getCodPeriodo() != null) {
            if ((this.getClienteDesde() != null && this.getClienteHasta() != null) || (this.getClienteDesde() == null && this.clienteHasta == null)) {
                if (this.getClienteDesde() == null || this.getClienteDesde().compareTo(this.getClienteHasta()) <= 0) {
                    cbAction.action();
                } else {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PASO_CONTABILIDAD_MENOR)));
                }
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PASO_CONTABILIDAD_DESDE_HASTA)));
            }
        } else {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PASO_CONTABILIDAD_PERIODO)));
        }
    }

    /**
     * @return the periodosBIBusiness
     */
    public IPeriodosBIBusiness getPeriodosBIBusiness() {
        return periodosBIBusiness;
    }

    /**
     * @param periodosBIBusiness
     *            the periodosBIBusiness to set
     */
    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }

    /**
     * @return the periodos
     */
    public List<SelectItem> getPeriodos() {
        return periodos;
    }

    /**
     * @param periodos
     *            the periodos to set
     */
    public void setPeriodos(List<SelectItem> periodos) {
        this.periodos = periodos;
    }

    /**
     * @return the codPeriodo
     */
    public Long getCodPeriodo() {
        return codPeriodo;
    }

    /**
     * @param codPeriodo
     *            the codPeriodo to set
     */
    public void setCodPeriodo(Long codPeriodo) {
        this.codPeriodo = codPeriodo;
    }

    /**
     * @return the cliente
     */
    public Long getCliente() {
        return cliente;
    }

    /**
     * @param cliente
     *            the cliente to set
     */
    public void setCliente(Long cliente) {
        this.cliente = cliente;
    }

    /**
     * @return the clienteDesde
     */
    public Long getClienteDesde() {
        return clienteDesde;
    }

    /**
     * @param clienteDesde
     *            the clienteDesde to set
     */
    public void setClienteDesde(Long clienteDesde) {
        this.clienteDesde = clienteDesde;
    }

    /**
     * @return the clienteHasta
     */
    public Long getClienteHasta() {
        return clienteHasta;
    }

    /**
     * @param clienteHasta
     *            the clienteHasta to set
     */
    public void setClienteHasta(Long clienteHasta) {
        this.clienteHasta = clienteHasta;
    }

    /**
     * @return the simulacion
     */
    public boolean isSimulacion() {
        return simulacion;
    }

    /**
     * @param simulacion
     *            the simulacion to set
     */
    public void setSimulacion(boolean simulacion) {
        this.simulacion = simulacion;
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
     * @return the fichero
     */
    public String getFichero() {
        return fichero;
    }

    /**
     * @param fichero
     *            the fichero to set
     */
    public void setFichero(String fichero) {
        this.fichero = fichero;
    }

    /**
     * @return the items
     */
    public List<SelectItem> getItems() {
        return items;
    }

    /**
     * @param items
     *            the items to set
     */
    public void setItems(List<SelectItem> items) {
        this.items = items;
    }

    /**
     * @return the mail
     */
    public String getMail() {
        return mail;
    }

    /**
     * @param mail
     *            the mail to set
     */
    public void setMail(String mail) {
        this.mail = mail;
    }

}
