package es.gossan.core.mail.business;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;

public interface IConfigMailBusiness {
    ConfigMailDTO ofGsParam() throws BusinessException;

    /**
     * Devuelve la configuración del cliente de correo electrónica atendiendo a la configuración de la empresa o categoría del cliente Gossan.
     * 
     * @param cliente
     *            Propiedades utilizadas:
     *            <ul>
     *            <li>id</li>
     *            <li>[numSerie.id]</li>
     *            </ul>
     * 
     * @return Configuración a aplicar en el cliente de correo electrónico o Null si no existe configuración específica para el cliente Gossan.
     */
    ConfigMailDTO ofCliente(ClienteCCDTO cliente) throws BusinessException;
}
