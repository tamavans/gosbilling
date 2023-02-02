package es.gossan.gosbilling.facturas.bi.business;

import es.gossan.core.business.exception.BonoSocialException;

public interface IBonoSocialBIBusiness {

    BonoSocial getBonoSocial(Long clientId) throws BonoSocialException;

}
