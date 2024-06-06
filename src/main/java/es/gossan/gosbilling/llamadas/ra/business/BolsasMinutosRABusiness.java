package es.gossan.gosbilling.llamadas.ra.business;

import java.util.List;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.llamadas.ra.dto.BolsasMinutosRADTO;
import es.gossan.gosbilling.llamadas.ra.mapper.BolsasMinutosRAMapper;

public class BolsasMinutosRABusiness extends AdapterBasicBusiness<BolsasMinutosRADTO, BolsasMinutosRAMapper> implements IBolsasMinutosRABusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -2667253069833636161L;

    @Override
    public void init() {
    }

    @Override
    public void cambiarAbonadoCliente(BolsasMinutosRADTO dto) throws BusinessException {
        if (dto == null || dto.getCodAbonado() == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            getDao().cambiarAbonadoCliente(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    protected void afterFind(List<BolsasMinutosRADTO> list, BolsasMinutosRADTO dto) throws RuleException, BusinessException {
        super.afterFind(list, dto);
        if (list != null && !list.isEmpty()) {
            for (BolsasMinutosRADTO b : list) {
                b.setIndTipo(b.getNumMinutoslibresInicial() != null && b.getNumMinutoslibresInicial().longValue() > 100000 ? 1 : 0);
                // condicion compartida en LlamadasAccion - area cliente.
            }
        }
    }
}