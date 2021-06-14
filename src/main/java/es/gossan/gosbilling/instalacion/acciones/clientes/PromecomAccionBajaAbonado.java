package es.gossan.gosbilling.instalacion.acciones.clientes;

import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.cobros.co.business.ICarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.CarteraCODTO;
import es.gossan.gosbilling.instalacion.acciones.TipoAccionEnum;

public class PromecomAccionBajaAbonado extends BasicAccionBajaAbonado {

    private ICarteraCOBusiness carteraCOBusiness;

    public PromecomAccionBajaAbonado() {
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void realizarAccion(AbonadosCCDTO dto) throws RuleException, BusinessException {
        super.realizarAccion(dto);
        Double d = carteraCOBusiness.deudaTotalCliente(new CarteraCODTO().setCodClienteObject(dto.getCliente().getId()));
        super.realizarAccionGenerica(dto, d != null && d.doubleValue() > 0 ? TipoAccionEnum.BAJA_CON_DEUDA : TipoAccionEnum.BAJA_SIN_DEUDA);
    }

    public ICarteraCOBusiness getCarteraCOBusiness() {
        return carteraCOBusiness;
    }

    public void setCarteraCOBusiness(ICarteraCOBusiness carteraCOBusiness) {
        this.carteraCOBusiness = carteraCOBusiness;
    }
}
