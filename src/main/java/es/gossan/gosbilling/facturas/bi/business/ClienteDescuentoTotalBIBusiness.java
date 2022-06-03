package es.gossan.gosbilling.facturas.bi.business;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.facturas.bi.dto.ClienteDescuentoTotalBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.TipoClienteDescuentoTotalEnum;
import es.gossan.gosbilling.facturas.bi.mapper.ClienteDescuentoTotalBIMapper;
import es.gossan.gosbilling.log.cc.business.ILogCCBusiness;
import es.gossan.gosbilling.log.cc.business.LogCCBusiness;
import es.gossan.gosbilling.log.cc.dto.LogCCDTO;

public class ClienteDescuentoTotalBIBusiness extends AdapterBasicBusiness<ClienteDescuentoTotalBIDTO, ClienteDescuentoTotalBIMapper>
        implements IClienteDescuentoTotalBIBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -8528382453395372675L;

    private ILogCCBusiness logCCBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(ClienteDescuentoTotalBIDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        validaciones(dto);
    }

    @Override
    protected void beforeModify(ClienteDescuentoTotalBIDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        validaciones(dto);
    }

    @Override
    protected void afterCreate(ClienteDescuentoTotalBIDTO dto, ClienteDescuentoTotalBIDTO created) throws RuleException, BusinessException {
        super.afterCreate(dto, created);
        LogCCDTO log = new LogCCDTO();
        log.setClase(ClienteDescuentoTotalBIBusiness.class);
        log.setCodCliente(String.valueOf(dto.getCodCliente()));
        log.setTxtOperacion(LogCCBusiness.OPERACION.DESCUENTO_DIRECTO_CREAR.name());
        log.setDescription(dto.toString());
        logCCBusiness.create(log);
    }

    @Override
    protected void afterModify(ClienteDescuentoTotalBIDTO dto) throws RuleException, BusinessException {
        super.afterModify(dto);
        LogCCDTO log = new LogCCDTO();
        log.setClase(ClienteDescuentoTotalBIBusiness.class);
        log.setCodCliente(String.valueOf(dto.getCodCliente()));
        log.setTxtOperacion(LogCCBusiness.OPERACION.DESCUENTO_DIRECTO_MODIFICAR.name());
        log.setDescription(dto.toString());
        logCCBusiness.create(log);
    }

    @Override
    protected void afterDelete(ClienteDescuentoTotalBIDTO dto) throws RuleException, BusinessException {
        super.afterDelete(dto);
        LogCCDTO log = new LogCCDTO();
        log.setClase(ClienteDescuentoTotalBIBusiness.class);
        log.setCodCliente(String.valueOf(dto.getCodCliente()));
        log.setTxtOperacion(LogCCBusiness.OPERACION.DESCUENTO_DIRECTO_ELIMINAR.name());
        log.setDescription(dto.toString());
        logCCBusiness.create(log);
    }

    private void validaciones(ClienteDescuentoTotalBIDTO dto) {
        if (StringUtils.equalsIgnoreCase(dto.getTxtConcepto(), dto.getTxtConceptoOrig())) {
            dto.setTxtConcepto(null);
        }

        if (dto.getIndTipo() == TipoClienteDescuentoTotalEnum.PORCENTAJE.getValue()) {
            if (dto.getIncluirTrafico() == null) {
                dto.setIncluirTraficoB(false);
            }
        } else {
            dto.setIncluirTraficoB(false);
        }
    }

    public ILogCCBusiness getLogCCBusiness() {
        return logCCBusiness;
    }

    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }
}