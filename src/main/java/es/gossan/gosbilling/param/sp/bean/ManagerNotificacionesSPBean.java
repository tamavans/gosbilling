package es.gossan.gosbilling.param.sp.bean;

import java.util.ArrayList;
import java.util.List;

import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

import org.apache.log4j.Logger;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.param.re.business.IInformesREBusiness;
import es.gossan.gosbilling.param.re.dto.InformesREDTO;
import es.gossan.gosbilling.param.sp.business.IEstadosSPBusiness;
import es.gossan.gosbilling.param.sp.business.INotificacionesSPBusiness;
import es.gossan.gosbilling.param.sp.business.ITiposSPBusiness;
import es.gossan.gosbilling.param.sp.business.ITrabajosSPBusiness;
import es.gossan.gosbilling.param.sp.dto.EstadosSPDTO;
import es.gossan.gosbilling.param.sp.dto.NotificacionesSPDTO;
import es.gossan.gosbilling.param.sp.dto.TiposSPDTO;
import es.gossan.gosbilling.param.sp.dto.TrabajosSPDTO;

/**
 * Backing bean que gestiona las operaciones de alta, baja y modificación de Notificaciones.
 * 
 * @author jmsanchezmartagon
 * 
 */
public class ManagerNotificacionesSPBean extends CRUDBean<NotificacionesSPDTO, INotificacionesSPBusiness> {

    private static final Logger logger = Logger.getLogger(ManagerNotificacionesSPBean.class);

    /**
     * serial UID
     */
    private static final long serialVersionUID = 6753074225144189299L;
    private List<SelectItem> spEstados;
    private List<SelectItem> spTipos;
    private List<SelectItem> spTrabajos;
    private List<SelectItem> spInformes; // De momento será un dummy.

    private IEstadosSPBusiness estadosSPBusiness;
    private ITiposSPBusiness tiposSPBusiness;
    private ITrabajosSPBusiness trabajosSPBusiness;
    private IInformesREBusiness informesREBusiness;

    private List<NotificacionesSPDTO> filterValue;

    // Falta la inyección de informesbusiness;

    /**
     * inicializa el backing-bean
     */
    @Override
    public void init() {
        clean(null);
        setCriteria(new NotificacionesSPDTO());
        setList(new ArrayList<NotificacionesSPDTO>());
        typeSearch = MODE_FIND.ALL;
        super.find();

    }

    public void saveOrUpdate() {
        if (getDto().getNumPag() != null && getDto().getNumPag().intValue() == 0) {
            getDto().setNumPag(null);
        }

        super.saveOrUpdate();
    }

    /**
     * success
     */
    @Override
    public void success(es.gossan.core.bean.CRUDBean.OPERATIONS ope) {
        switch (ope) {
            case SAVE:
            case UPDATE:
            case DELETE:
                clean(null);
                find();
                break;

            default:
                break;
        }
    }

    /**
     * Fail
     */
    @Override
    public void fail(es.gossan.core.bean.CRUDBean.OPERATIONS ope) {
    }

    /**
     * @return the spEstados
     */
    public List<SelectItem> getSpEstados() {
        if (spEstados == null || spEstados.isEmpty()) {
            try {
                spEstados = UtilsEnum.instance.parser2SelectItem(estadosSPBusiness.findAll(null));
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }
        }
        return spEstados;
    }

    public void clean(ActionEvent event) {
        if (event != null) {
            FormReset.instance.cleanFields(event);
        }
        setDto(new NotificacionesSPDTO());
        getDto().setEstado(new EstadosSPDTO());
        getDto().setInforme(new InformesREDTO());
        getDto().setTipo(new TiposSPDTO());
        getDto().setTrabajo(new TrabajosSPDTO());
        getDto().setNumPag(null);
    }

    /**
     * @param spEstados
     *            the spEstados to set
     */
    public void setSpEstados(List<SelectItem> spEstados) {
        this.spEstados = spEstados;
    }

    /**
     * @return the spTipos
     */
    public List<SelectItem> getSpTipos() {
        if (spTipos == null || spTipos.isEmpty()) {
            try {
                spTipos = UtilsEnum.instance.parser2SelectItem(tiposSPBusiness.findAll(null));
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }
        }
        return spTipos;
    }

    /**
     * @param spTipos
     *            the spTipos to set
     */
    public void setSpTipos(List<SelectItem> spTipos) {
        this.spTipos = spTipos;
    }

    @Override
    public Logger getLogger() {
        return logger;
    }

    /**
     * @return the spTrabajos
     */
    public List<SelectItem> getSpTrabajos() {
        if (spTrabajos == null || spTrabajos.isEmpty()) {
            try {
                spTrabajos = UtilsEnum.instance.parser2SelectItem(trabajosSPBusiness.findAll(null));
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }
        }
        return spTrabajos;
    }

    /**
     * @param spTrabajos
     *            the spTrabajos to set
     */
    public void setSpTrabajos(List<SelectItem> spTrabajos) {
        this.spTrabajos = spTrabajos;
    }

    /**
     * @return the spInformes
     */
    public List<SelectItem> getSpInformes() {
        List<InformesREDTO> list = null;
        if (spInformes == null || spInformes.isEmpty()) {
            try {
                spInformes = new ArrayList<SelectItem>();
                list = informesREBusiness.findAll(null);
                if (list != null) {
                    for (InformesREDTO item : list) {
                        spInformes.add(new SelectItem(item.getFichero(), item.getDescription() != null ? item.getDescription() : item.getFichero()));
                    }
                }
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }
        }
        return spInformes;
    }

    /**
     * @param spInformes
     *            the spInformes to set
     */
    public void setSpInformes(List<SelectItem> spInformes) {
        this.spInformes = spInformes;
    }

    /**
     * @return the estadosSPBusiness
     */
    public IEstadosSPBusiness getEstadosSPBusiness() {
        return estadosSPBusiness;
    }

    /**
     * @param estadosSPBusiness
     *            the estadosSPBusiness to set
     */
    public void setEstadosSPBusiness(IEstadosSPBusiness estadosSPBusiness) {
        this.estadosSPBusiness = estadosSPBusiness;
    }

    /**
     * @return the tiposSPBusiness
     */
    public ITiposSPBusiness getTiposSPBusiness() {
        return tiposSPBusiness;
    }

    /**
     * @param tiposSPBusiness
     *            the tiposSPBusiness to set
     */
    public void setTiposSPBusiness(ITiposSPBusiness tiposSPBusiness) {
        this.tiposSPBusiness = tiposSPBusiness;
    }

    /**
     * @return the trabajosSPBusiness
     */
    public ITrabajosSPBusiness getTrabajosSPBusiness() {
        return trabajosSPBusiness;
    }

    /**
     * @param trabajosSPBusiness
     *            the trabajosSPBusiness to set
     */
    public void setTrabajosSPBusiness(ITrabajosSPBusiness trabajosSPBusiness) {
        this.trabajosSPBusiness = trabajosSPBusiness;
    }

    /**
     * @return the informesREBusiness
     */
    public IInformesREBusiness getInformesREBusiness() {
        return informesREBusiness;
    }

    /**
     * @param informesREBusiness
     *            the informesREBusiness to set
     */
    public void setInformesREBusiness(IInformesREBusiness informesREBusiness) {
        this.informesREBusiness = informesREBusiness;
    }

    /**
     * @return the filterValue
     */
    public List<NotificacionesSPDTO> getFilterValue() {
        return filterValue;
    }

    /**
     * @param filterValue
     *            the filterValue to set
     */
    public void setFilterValue(List<NotificacionesSPDTO> filterValue) {
        this.filterValue = filterValue;
    }

}
