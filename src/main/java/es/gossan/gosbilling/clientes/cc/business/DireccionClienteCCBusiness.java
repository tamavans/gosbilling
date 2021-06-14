package es.gossan.gosbilling.clientes.cc.business;

import java.util.List;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.clientes.cc.dto.DireccionClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.mapper.DireccionClienteCCMapper;
import es.gossan.gosbilling.direccion.cc.business.IDireccionCCBusiness;

public class DireccionClienteCCBusiness extends AdapterBasicBusiness<DireccionClienteCCDTO, DireccionClienteCCMapper>
        implements IDireccionClienteCCBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -5198047614480939562L;

    private IDireccionCCBusiness direccionCCBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(DireccionClienteCCDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        if (dto.getDireccion() != null) {
            dto.setDireccion(direccionCCBusiness.create(dto.getDireccion()));
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(),
                    new Exception("No se ha indicado la dirección dentro de direccionesClientes"));
        }
    }

    @Override
    protected DireccionClienteCCDTO doModify(DireccionClienteCCDTO dto) throws BusinessInternalException {
        return dto; // No hacemos nada, no aplica en este caso.
    }

    @Override
    protected void beforeModify(DireccionClienteCCDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getDireccion() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el dto de entrada - dao: " + getDao().getClass().getName());
        }

        direccionCCBusiness.modify(dto.getDireccion());
    }

    @Override
    protected void beforeDelete(DireccionClienteCCDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);
        direccionCCBusiness.delete(dto.getDireccion());
    }

    /**
     * @return the direccionCCBusiness
     */
    public IDireccionCCBusiness getDireccionCCBusiness() {
        return direccionCCBusiness;
    }

    /**
     * @param direccionCCBusiness
     *            the direccionCCBusiness to set
     */
    public void setDireccionCCBusiness(IDireccionCCBusiness direccionCCBusiness) {
        this.direccionCCBusiness = direccionCCBusiness;
    }

    @Override
    public List<Long> existeDireccion(DireccionClienteCCDTO dto) throws BusinessException, RuleException {
        if (dto == null || dto.getCliente() == null || dto.getDireccion() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parámetros");
        }
        try {

            return getDao().buscarDireccionUnica(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

}