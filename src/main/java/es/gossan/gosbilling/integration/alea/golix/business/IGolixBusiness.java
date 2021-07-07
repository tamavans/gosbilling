package es.gossan.gosbilling.integration.alea.golix.business;

import java.util.List;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.it.golix.client.model.CadenaId;

public interface IGolixBusiness {

    List<String> templates() throws BusinessException;

    List<String> sugiereProvincia(String provincia) throws BusinessException;

    List<String> sugierePoblacion(String provincia, String poblacion) throws BusinessException;

    List<String> sugiereTipoVia(String provincia, String poblacion) throws BusinessException;

    List<String> sugiereCalleFull(String provincia, String poblacion, String tipoVia, String calle) throws BusinessException;

    List<String> sugiereNumeros(String provincia, String poblacion, String tipoVia, String calle) throws BusinessException;

    List<CadenaId> sugiereUnidad(String provincia, String poblacion, String tipoVia, String calle, String numero) throws BusinessException;

}