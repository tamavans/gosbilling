package es.gossan.gosbilling.clientes.cc.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.dto.StreamDTO;
import es.gossan.gosbilling.clientes.cc.dto.GestionDocumentalCCDTO;
import es.gossan.gosbilling.clientes.cc.mapper.GestionDocumentalCCMapper;

public interface IGestionDocumentalCCBusiness extends IBasicBusiness<GestionDocumentalCCDTO, GestionDocumentalCCMapper> {

    List<String> obtenerComboTipos(GestionDocumentalCCDTO dto) throws BusinessException;

    void cambioCliente(GestionDocumentalCCDTO dto) throws BusinessException;

    void modificarEstado(GestionDocumentalCCDTO dto) throws BusinessException;

    StreamDTO getFile(GestionDocumentalCCDTO dto);

    byte[] getBytesFile(GestionDocumentalCCDTO dto);

    void cambiarAbonadoCliente(GestionDocumentalCCDTO gestionDoc) throws BusinessException;
}