package es.gossan.gosbilling.process.bean;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.gosbilling.facturas.bi.business.ICiclosBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IPeriodosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.CiclosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

/**
 * Bean que controla el popup para lanzar procesos de clientes.
 * 
 * @author jmsanchezmartagon
 * 
 */
public class PasoContabilidadClienteBean extends BasicBean {

    private static final long serialVersionUID = 6653484679099974913L;

    private Logger logger = Logger.getLogger(PasoContabilidadClienteBean.class);

    private IPeriodosBIBusiness periodosBIBusiness;
    private ICiclosBIBusiness ciclosBIBusiness;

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
        SimpleDateFormat sdf = new SimpleDateFormat(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CORE_GENERIC_DATE_FORMAT_SHORT));
        simulacion = true;
        visible = false;

        try {
            periodos = new ArrayList<>();

            List<CiclosBIDTO> ciclos = new ArrayList<>();
            ciclos = ciclosBIBusiness.findAll(new CiclosBIDTO());

            Optional<CiclosBIDTO> ciclo = ciclos.stream().min((c1, c2) -> Long.compare(c1.getId(), c2.getId()));

            if (ciclo.isPresent()) {
                PeriodosBIDTO filtro = new PeriodosBIDTO();
                filtro.setIndMostrar(1);
                filtro.setFechaLimite(periodosBIBusiness.fechaLimiteMostrarPeriodosCombo());
                filtro.setCodCiclo(ciclo.get().getId());

                elist = periodosBIBusiness.find(filtro);

                if (elist != null && !elist.isEmpty()) {
                    for (PeriodosBIDTO item : elist) {
                        periodos.add(new SelectItem(item.getId(),
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_CORE_GENERIC_DATE_INTERVAL,
                                        sdf.format(item.getFecDesde()), sdf.format(item.getFecHasta()))));
                    }
                } else {
                    periodos.add(new SelectItem("", ""));
                }
            } else {
                periodos.add(new SelectItem("", ""));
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

    public IPeriodosBIBusiness getPeriodosBIBusiness() {
        return periodosBIBusiness;
    }

    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }

    public ICiclosBIBusiness getCiclosBIBusiness() {
        return ciclosBIBusiness;
    }

    public void setCiclosBIBusiness(ICiclosBIBusiness ciclosBIBusiness) {
        this.ciclosBIBusiness = ciclosBIBusiness;
    }

    public List<SelectItem> getPeriodos() {
        return periodos;
    }

    public void setPeriodos(List<SelectItem> periodos) {
        this.periodos = periodos;
    }

    public Long getCodPeriodo() {
        return codPeriodo;
    }

    public void setCodPeriodo(Long codPeriodo) {
        this.codPeriodo = codPeriodo;
    }

    public Long getCliente() {
        return cliente;
    }

    public void setCliente(Long cliente) {
        this.cliente = cliente;
    }

    public Long getClienteDesde() {
        return clienteDesde;
    }

    public void setClienteDesde(Long clienteDesde) {
        this.clienteDesde = clienteDesde;
    }

    public Long getClienteHasta() {
        return clienteHasta;
    }

    public void setClienteHasta(Long clienteHasta) {
        this.clienteHasta = clienteHasta;
    }

    public boolean isSimulacion() {
        return simulacion;
    }

    public void setSimulacion(boolean simulacion) {
        this.simulacion = simulacion;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public CallBackAction getCbAction() {
        return cbAction;
    }

    public void setCbAction(CallBackAction cbAction) {
        this.cbAction = cbAction;
    }

    public String getFichero() {
        return fichero;
    }

    public void setFichero(String fichero) {
        this.fichero = fichero;
    }

    public List<SelectItem> getItems() {
        return items;
    }

    public void setItems(List<SelectItem> items) {
        this.items = items;
    }

    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }
}
