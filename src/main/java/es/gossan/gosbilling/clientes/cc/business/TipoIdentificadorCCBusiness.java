package es.gossan.gosbilling.clientes.cc.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.exception.NotYetImplemented;
import es.gossan.gosbilling.clientes.cc.dto.TipoIdentificadorCCDTO;
import es.gossan.gosbilling.clientes.cc.mapper.TipoIdentificadorCCMapper;

public class TipoIdentificadorCCBusiness extends AdapterBasicBusiness<TipoIdentificadorCCDTO, TipoIdentificadorCCMapper> implements
        ITipoIdentificadorCCBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -5198047614480939562L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(TipoIdentificadorCCDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        throw new NotYetImplemented("No se a implementado esta funcionalidad");
    }

    @Override
    protected void beforeDelete(TipoIdentificadorCCDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);
        throw new NotYetImplemented("No se a implementado esta funcionalidad");
    }

    @Override
    protected void beforeModify(TipoIdentificadorCCDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        throw new NotYetImplemented("No se a implementado esta funcionalidad");
    }

}