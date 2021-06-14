package es.gossan.gosbilling.lucene.dto;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;

public class GosLuceneDataDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 4530625714890520564L;

    private ClienteCCDTO cliente;

    public GosLuceneDataDTO() {
    }

    public GosLuceneDataDTO(ClienteCCDTO cliente) {
        this.cliente = cliente;
    }

    /**
     * @return the cliente
     */
    public ClienteCCDTO getCliente() {
        return cliente;
    }

    /**
     * @param cliente
     *            the cliente to set
     */
    public void setCliente(ClienteCCDTO cliente) {
        this.cliente = cliente;
    }

}
