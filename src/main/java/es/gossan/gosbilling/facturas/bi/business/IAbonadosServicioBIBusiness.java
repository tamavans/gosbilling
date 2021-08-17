package es.gossan.gosbilling.facturas.bi.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.facturas.bi.dto.AbonadosServicioBIDTO;
import es.gossan.gosbilling.facturas.bi.mapper.AbonadosServicioBIMapper;

/** * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * * @author jmsanchezmartagon * */
public interface IAbonadosServicioBIBusiness extends IBasicBusiness<AbonadosServicioBIDTO, AbonadosServicioBIMapper> {

    void anularBajaServicio(AbonadosServicioBIDTO dto) throws BusinessException;

    void baja(AbonadosServicioBIDTO dto) throws BusinessException;

    List<AbonadosServicioBIDTO> findSinCodSec(AbonadosServicioBIDTO dto) throws BusinessException;

    void rehabilitar(AbonadosServicioBIDTO dto) throws BusinessException;

    public void anularBaja(AbonadosServicioBIDTO dto) throws BusinessException;

    void altaSuspension(AbonadosServicioBIDTO dto) throws BusinessException;

    void modificarSuspension(AbonadosServicioBIDTO dto) throws BusinessException;

    void eliminarSuspension(AbonadosServicioBIDTO dto) throws BusinessException;

    Boolean existeServicioYNoBaja(AbonadosServicioBIDTO dto) throws BusinessException;

    void eliminarPorAbonado(AbonadosServicioBIDTO dto) throws BusinessException;

    void rehaiblitarProrrateo(AbonadosServicioBIDTO dto) throws BusinessException;

    void deleteServiciosNoVinculados(AbonadosServicioBIDTO dto) throws BusinessException;

    AbonadosServicioBIDTO findCCMatch(AbonadosServicioBIDTO dto) throws BusinessException;

    void eliminarSuspensionesVigenteYFuturas(AbonadosServicioBIDTO dto) throws BusinessException;

    void cerrarSuspension(AbonadosServicioBIDTO dto) throws BusinessException;

}