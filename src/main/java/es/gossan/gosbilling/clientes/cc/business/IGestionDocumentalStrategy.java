package es.gossan.gosbilling.clientes.cc.business;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.clientes.cc.dto.GestionDocumentalCCDTO;

public interface IGestionDocumentalStrategy {

    byte[] readFile(GestionDocumentalCCDTO dto) throws BusinessException;

    void persistFile(GestionDocumentalCCDTO dto) throws BusinessException;

    void deleteFile(GestionDocumentalCCDTO dto) throws BusinessException;

    boolean exists(GestionDocumentalCCDTO dto) throws BusinessException;
}
