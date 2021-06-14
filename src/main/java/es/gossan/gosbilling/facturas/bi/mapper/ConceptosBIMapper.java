package es.gossan.gosbilling.facturas.bi.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.facturas.bi.dto.ConceptosBIDTO;

/**
 * Contiene las operaciones básicas de la capa de persistencia para el dominio ConceptosBI.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface ConceptosBIMapper extends BaseMapperInterface<ConceptosBIDTO> {

    List<ConceptosBIDTO> getComboAll() throws GossanMapperException, SQLException;

    Integer erasable(ConceptosBIDTO criteria) throws GossanMapperException, SQLException;

    List<Long> obtenerCtaContables(ConceptosBIDTO dto) throws GossanMapperException, SQLException;

    List<ConceptosBIDTO> obtenerConceptosPorTipo(ConceptosBIDTO dto) throws GossanMapperException, SQLException;

    void actualizarPorServicio(ConceptosBIDTO dto) throws GossanMapperException, SQLException;

    void actualizarProducto(ConceptosBIDTO dto) throws GossanMapperException, SQLException;

    Double obtenerImpuesto(ConceptosBIDTO dto) throws GossanMapperException, SQLException;

}
