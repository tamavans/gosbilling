package es.gossan.gosbilling.integracion.calix.business;

import java.util.List;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.dto.ErrorDTO;
import es.gossan.services.dto.calix.cms.GPONONTDTO;
import es.gossan.services.dto.telefonia.movil.CodDescDTO;

public interface IRESTCalixBusiness {

    // @RequestMapping(value = "/{idCalix}/", method = RequestMethod.POST)
    ErrorDTO altaGPON(String idCalix, GPONONTDTO gdto) throws BusinessException;

    ErrorDTO actualizarGPON(String idCalix, GPONONTDTO gdto) throws BusinessException;

    // @RequestMapping(value = "/{idCalix}/", method = RequestMethod.POST)
    ErrorDTO eliminarGPON(String idCalix, String idONT) throws BusinessException;

    ErrorDTO reiniciar(String serial) throws BusinessException;

    ErrorDTO infoTR069(String serial) throws BusinessException;

    // @RequestMapping(value = "/{idCalix}/ont/{cliente}", method = RequestMethod.GET)
    List<GPONONTDTO> obtenerONT(String idCalix, String cliente) throws BusinessException;

    GPONONTDTO obtenerONTSerialNumber(String idCalix, String cliente) throws BusinessException;

    // @RequestMapping(value = "/{idCalix}/ont/{cliente}/servicios", method = RequestMethod.GET)
    List<GPONONTDTO> obtenerONTServicios(String idCalix, String cliente) throws BusinessException;

    // @RequestMapping(value = "/{idCalix}/dialplan", method = RequestMethod.GET)
    List<CodDescDTO> recuperarDialPlan(String idCalix) throws BusinessException;

    List<CodDescDTO> recuperarSipProfile(String idCalix) throws BusinessException;

    // @RequestMapping(value = "/{idCalix}/bwprof", method = RequestMethod.GET)
    List<CodDescDTO> recuperarBwProf(String idCalix) throws BusinessException;

    // @RequestMapping(value = "/{idCalix}/ontprof", method = RequestMethod.GET)
    List<CodDescDTO> recuperarOntProf(String idCalix) throws BusinessException;

    // @RequestMapping(value = "/{idCalix}/svctagaction", method = RequestMethod.GET)
    List<CodDescDTO> recuperarSvcTagAction(String idCalix) throws BusinessException;

    // @RequestMapping(value = "/{idCalix}/ontrgmgmtprof", method = RequestMethod.GET)
    List<CodDescDTO> recuperarOntRgMgmtProf(String idCalix) throws BusinessException;

    // @RequestMapping(value = "/{idCalix}/dscpmap", method = RequestMethod.GET)
    List<CodDescDTO> recuperarDscpMap(String idCalix) throws BusinessException;

    // @RequestMapping(value = "/{idCalix}/ethsecprof", method = RequestMethod.GET)
    List<CodDescDTO> recuperarEthSecProf(String idCalix) throws BusinessException;

    List<CodDescDTO> recuperarSipGWProfile(String idCalix) throws BusinessException;

    List<CodDescDTO> recuperarMCastProf(String idCalix) throws BusinessException;

}
