package es.gossan.gosbilling.cobros.devoluciones.co.business;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.cobros.co.business.ICarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.business.IIntroCarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.CarteraCODTO;
import es.gossan.gosbilling.cobros.co.dto.IntroCarteraCODTO;
import es.gossan.gosbilling.cobros.devoluciones.co.dto.DevolucionDTO;
import es.gossan.gosbilling.facturas.bi.dto.ErroresRecepcionCSBDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class CargoDirectoDevolucionDecorator extends DevolucionAbstractDecorator {

    private static final Logger logger = Logger.getLogger(CargoDirectoDevolucionDecorator.class);

    private ICarteraCOBusiness carteraCOBusiness;
    private IIntroCarteraCOBusiness introCarteraCOBusiness;
    private IParamGSBusiness paramGSBusiness;

    private Double cargoPorDevolucion = null;

    public void init() {
        try {
            ParamGSDTO pdto = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CARGO_DIRECTO_DEVOLUCION);
            if (pdto != null && !StringUtils.isBlank(pdto.getValor()))
                cargoPorDevolucion = Double.parseDouble(pdto.getValor());
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @Override
    protected ErroresRecepcionCSBDTO aplicarDevolucionDecorador(DevolucionDTO dto) throws BusinessException, RuleException {
        ErroresRecepcionCSBDTO error = null;
        if (dto.getCartera() != null && dto.getCartera().getId() !=null) {
            if (cargoPorDevolucion == null) {
                error = new ErroresRecepcionCSBDTO();
                error.setNombre(dto.getNombre());
                error.setCodigo(dto.getRefInterna());
                error.setDetalleError(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_RECEPCION_CSB_SEPA_CARGO_DIRECTO_ERR_CONFIG));

            } else {
                if (dto.getCartera() != null && dto.getCartera().getId() != null) {
                    CarteraCODTO c = new CarteraCODTO().setIdObject(dto.getCartera().getId());
                    c.setImpDebe(cargoPorDevolucion);
                    carteraCOBusiness.addCargo(c);
                    IntroCarteraCODTO ic = new IntroCarteraCODTO().setCodIntroCarteraObject(dto.getCartera().getId());
                    ic.setImpImporte(cargoPorDevolucion);
                    introCarteraCOBusiness.addCargo(ic);
                }
            }
        }
        return error;
    }

    public void setCarteraCOBusiness(ICarteraCOBusiness carteraCOBusiness) {
        this.carteraCOBusiness = carteraCOBusiness;
    }

    public void setIntroCarteraCOBusiness(IIntroCarteraCOBusiness introCarteraCOBusiness) {
        this.introCarteraCOBusiness = introCarteraCOBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setCargoPorDevolucion(Double cargoPorDevolucion) {
        this.cargoPorDevolucion = cargoPorDevolucion;
    }

}
