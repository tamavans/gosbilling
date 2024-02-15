package es.gossan.gosbilling.almacen.cc.bean;

import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.almacen.cc.business.IIVArticulosCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IIVOrdenListaCCBusiness;
import es.gossan.gosbilling.almacen.cc.dto.IVArticulosCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVOrdenListaCCDTO;
import es.gossan.gosbilling.param.sp.business.IEstadosSPBusiness;
import es.gossan.gosbilling.param.sp.dto.EstadosSPDTO;
import jakarta.faces.model.SelectItem;

/**
 * @author jmsanchezmartagon
 * 
 */
@Deprecated
public class ManagerIVOrdenListaCCBean extends CRUDBean<IVOrdenListaCCDTO, IIVOrdenListaCCBusiness> {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 8304815618093494135L;
    /**
     * log4classs
     */
    public static final Logger log = Logger.getLogger(ManagerIVOrdenListaCCBean.class);

    /**
     * Negocio acceso a los tipos de conceptos.
     */
    private IIVArticulosCCBusiness ivaArticulosCCBusiness;
    private IEstadosSPBusiness estadosSPBusiness;

    private List<SelectItem> ccIVArticulos;
    private List<SelectItem> spEstados;

    @Override
    public void init() {
        clean();
        setList(new ArrayList<IVOrdenListaCCDTO>());
        try {
            ccIVArticulos = UtilsEnum.instance.parser2SelectItem(ivaArticulosCCBusiness.getComboArticulosCC());
            spEstados = UtilsEnum.instance.parser2SelectItem(estadosSPBusiness.findAll(null));
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        super.find();
    }

    public void clean() {
        setDto(new IVOrdenListaCCDTO());
        getDto().setArticulo(new IVArticulosCCDTO());
        getDto().setEstado(new EstadosSPDTO());
        setCriteria(new IVOrdenListaCCDTO());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void success(OPERATIONS ope) {
        switch (ope) {
            case SAVE:
            case UPDATE:
            case DELETE:
                setDto(new IVOrdenListaCCDTO());
                find();
                break;

            default:
                break;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void fail(es.gossan.core.bean.CRUDBean.OPERATIONS ope) {
        // No hacemos redirección
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Logger getLogger() {
        return log;
    }

    /**
     * @return the ivaArticulosCCBusiness
     */
    public IIVArticulosCCBusiness getIvaArticulosCCBusiness() {
        return ivaArticulosCCBusiness;
    }

    /**
     * @param ivaArticulosCCBusiness
     *            the ivaArticulosCCBusiness to set
     */
    public void setIvaArticulosCCBusiness(IIVArticulosCCBusiness ivaArticulosCCBusiness) {
        this.ivaArticulosCCBusiness = ivaArticulosCCBusiness;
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
     * @return the ccIVArticulos
     */
    public List<SelectItem> getCcIVArticulos() {
        return ccIVArticulos;
    }

    /**
     * @param ccIVArticulos
     *            the ccIVArticulos to set
     */
    public void setCcIVArticulos(List<SelectItem> ccIVArticulos) {
        this.ccIVArticulos = ccIVArticulos;
    }

    /**
     * @return the spEstados
     */
    public List<SelectItem> getSpEstados() {
        return spEstados;
    }

    /**
     * @param spEstados
     *            the spEstados to set
     */
    public void setSpEstados(List<SelectItem> spEstados) {
        this.spEstados = spEstados;
    }

}
