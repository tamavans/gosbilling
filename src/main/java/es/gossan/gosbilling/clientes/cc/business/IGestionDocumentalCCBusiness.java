package es.gossan.gosbilling.clientes.cc.business;

import java.util.List;

import org.primefaces.model.StreamedContent;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.clientes.cc.dto.GestionDocumentalCCDTO;
import es.gossan.gosbilling.clientes.cc.mapper.GestionDocumentalCCMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IGestionDocumentalCCBusiness extends IBasicBusiness<GestionDocumentalCCDTO, GestionDocumentalCCMapper> {

    List<String> obtenerComboTipos(GestionDocumentalCCDTO dto) throws BusinessException;

    void cambioCliente(GestionDocumentalCCDTO dto) throws BusinessException;

    void modificarEstado(GestionDocumentalCCDTO dto) throws BusinessException;

    StreamedContent getFile(GestionDocumentalCCDTO dto);

    StreamedContent getFile(GestionDocumentalCCDTO dto, String contentType);

    byte[] getBytesFile(GestionDocumentalCCDTO dto);

    void cambiarAbonadoCliente(GestionDocumentalCCDTO gestionDoc) throws BusinessException;
}