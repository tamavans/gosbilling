package es.gossan.gosbilling.lucene.business;

import java.util.List;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.lucene.dto.GosLuceneDataDTO;
import es.gossan.gosbilling.lucene.dto.GosLuceneQueryDTO;

public interface IGosLuceneBusiness {

    /**
     * realiza la indexación de todos los indices de la aplicación. Crea un indice por esquema.
     */
    void indexar() throws BusinessException;

    /**
     * busca un item en un indice determinado a partir del usuario logado .
     * 
     * @param query
     * @return listado de resultados.
     */
    List<GosLuceneDataDTO> search(GosLuceneQueryDTO query) throws RuleException, BusinessException;

    /**
     * busca un item en un indice determinado a partir del usuario logado .
     * 
     * @param query
     * @return listado de resultados.
     */
    List<GosLuceneDataDTO> search(GosLuceneQueryDTO query, String[] fields) throws RuleException, BusinessException;

    /**
     * Indexa un nuevo cliente.
     * 
     * @param cliente
     */
    void indexarCliente(ClienteCCDTO cliente);

    /***
     * Elimina el documento del cliente y lo crea de nuevo.
     * 
     * @param cliente
     */
    void indexarClienteModificado(ClienteCCDTO cliente);
}
