package es.gossan.gosbilling.integration.alea.felix.dto;

import java.util.List;

import es.gossan.alea.felix.rest.dto.CustomerDTO;
import es.gossan.alea.felix.rest.dto.ProductPackageGroupDTO;

public class ClienteFelixDTO {

    private CustomerDTO cliente;
    private List<ProductPackageGroupDTO> paquete;

    public ClienteFelixDTO() {
    }

    /**
     * @return the cliente
     */
    public CustomerDTO getCliente() {
        return cliente;
    }

    /**
     * @param cliente
     *            the cliente to set
     */
    public void setCliente(CustomerDTO cliente) {
        this.cliente = cliente;
    }

    /**
     * @return the paquete
     */
    public List<ProductPackageGroupDTO> getPaquete() {
        return paquete;
    }

    /**
     * @param paquete
     *            the paquete to set
     */
    public void setPaquete(List<ProductPackageGroupDTO> paquete) {
        this.paquete = paquete;
    }

}
