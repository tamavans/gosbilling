package es.gossan.gosbilling.comercial.mk.dto;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.param.cc.dto.CATClienteDTO;

public class PaqueteCategoriaClienteMKDTO extends BasicDTO {
    /**
     * 
     */
    private static final long serialVersionUID = 6873231999346547518L;

    private PaquetesMKDTO paquete;
    private CATClienteDTO catCliente;

    public PaqueteCategoriaClienteMKDTO() {
    }

    public PaquetesMKDTO getPaquete() {
        return paquete;
    }

    public void setPaquete(PaquetesMKDTO paquete) {
        this.paquete = paquete;
    }

    public CATClienteDTO getCatCliente() {
        return catCliente;
    }

    public void setCatCliente(CATClienteDTO catCliente) {
        this.catCliente = catCliente;
    }

}
