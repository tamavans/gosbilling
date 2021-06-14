package es.gossan.gosbilling.facturas.bi.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.facturas.bi.dto.ConceptosBIDTO;
import es.gossan.gosbilling.facturas.bi.mapper.ConceptosBIMapper;

/**
 * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface IConceptosBIBusiness extends IBasicBusiness<ConceptosBIDTO, ConceptosBIMapper> {

    public List<ConceptosBIDTO> getComboConceptos() throws BusinessException, RuleException;

    List<Long> obtenerCtaContables(ConceptosBIDTO dto) throws BusinessException;

    List<ConceptosBIDTO> obtenerConceptosPorTipo(ConceptosBIDTO dto) throws BusinessException;

    void actualizarPorServicio(ConceptosBIDTO dto) throws BusinessException;

    void actualizarProducto(ConceptosBIDTO dto) throws BusinessException;

    boolean enUso(ConceptosBIDTO dto) throws BusinessException;

    Double obtenerImpuesto(ConceptosBIDTO dto, Long catCliente, Long codProvincia) throws BusinessException;
}
