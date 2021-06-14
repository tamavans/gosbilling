package es.gossan.gosbilling.direccion.cc.business;

import java.io.Serializable;
import java.util.List;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.direccion.cc.bean.DireccionGranollersDTO;

public interface IDireccionGranollersBusiness extends Serializable {
    void init();

    List<String> obtenerPaises(DireccionGranollersDTO dir) throws BusinessException;

    List<String> obtenerProvincia(DireccionGranollersDTO dir) throws BusinessException;

    List<String> obtenerLocalidad(DireccionGranollersDTO dir) throws BusinessException;

    List<String> obtenerCodigoPostal(DireccionGranollersDTO dir) throws BusinessException;

    List<String> obtenerTipoCalle() throws BusinessException;

    List<String> obtenerCalle(DireccionGranollersDTO dir) throws BusinessException;

    String obtenerServiciabilidad(DireccionGranollersDTO dir) throws BusinessException;
}
