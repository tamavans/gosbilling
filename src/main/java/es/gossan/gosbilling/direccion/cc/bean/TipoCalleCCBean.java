package es.gossan.gosbilling.direccion.cc.bean;

import java.util.List;

import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.direccion.cc.business.ITipoCalleCCBusiness;
import es.gossan.gosbilling.direccion.cc.dto.TipoCalleCCDTO;

public class TipoCalleCCBean extends BasicBean {

    private static final long serialVersionUID = -5808772721838844383L;

    private static final Logger logger = Logger.getLogger(TipoCalleCCBean.class);

    private ITipoCalleCCBusiness tipoCalleCCBusiness;
    private TipoCalleCCDTO tipoCalle;
    private TipoCalleCCDTO tipoCalleSelected;
    private List<TipoCalleCCDTO> listTipoCalle;

    @Override
    public void init() {
        try {
            clean();
            cargarlistTipoCalle();
        } catch (Exception e) {
            setInitFacesMessageManagerException(e, logger);
        }
    }

    public void guardar() {
        try {
            if (tipoCalle.getId() == null) {
                tipoCalleCCBusiness.create(tipoCalle);
            } else {
                tipoCalleCCBusiness.modify(tipoCalle);
            }

            clean();
            cargarlistTipoCalle();

            setFacesMessageInfo(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS);
        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }
    }

    public void eliminar() {
        try {
            if (tipoCalleSelected != null) {
                tipoCalleCCBusiness.delete(tipoCalleSelected);
                tipoCalleSelected = null;

                clean();
                cargarlistTipoCalle();
            }

            setFacesMessageInfo(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS);
        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }
    }

    public void clean() {
        tipoCalle = new TipoCalleCCDTO();
    }

    private void cargarlistTipoCalle() throws BusinessException, RuleException {
        TipoCalleCCDTO tipoCalleFind = new TipoCalleCCDTO();
        listTipoCalle = tipoCalleCCBusiness.findAll(tipoCalleFind);
    }

    public void prepareModify() {
        if (tipoCalleSelected != null) {
            tipoCalle = UtilsEnum.instance.clone(tipoCalleSelected);
            tipoCalleSelected = null;
        }
    }

    public void setTipoCalleCCBusiness(ITipoCalleCCBusiness tipoCalleCCBusiness) {
        this.tipoCalleCCBusiness = tipoCalleCCBusiness;
    }

    public List<TipoCalleCCDTO> getListTipoCalle() {
        return listTipoCalle;
    }

    public void setListTipoCalle(List<TipoCalleCCDTO> listTipoCalle) {
        this.listTipoCalle = listTipoCalle;
    }

    public TipoCalleCCDTO getTipoCalle() {
        return tipoCalle;
    }

    public void setTipoCalle(TipoCalleCCDTO tipoCalle) {
        this.tipoCalle = tipoCalle;
    }

    public TipoCalleCCDTO getTipoCalleSelected() {
        return tipoCalleSelected;
    }

    public void setTipoCalleSelected(TipoCalleCCDTO tipoCalleSelected) {
        this.tipoCalleSelected = tipoCalleSelected;
    }

}