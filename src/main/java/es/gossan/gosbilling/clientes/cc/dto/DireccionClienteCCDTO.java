package es.gossan.gosbilling.clientes.cc.dto;

import es.gossan.core.dto.BasicDTO;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;

public class DireccionClienteCCDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -4405168140872516396L;

    private DireccionCCDTO direccion;
    private ClienteCCDTO cliente;
    private boolean borrar;

    public DireccionClienteCCDTO() {
        borrar = false;
    }

    public DireccionClienteCCDTO(ClienteCCDTO cliente, DireccionCCDTO direccion) {
        this();
        this.cliente = cliente;
        this.direccion = direccion;
    }

    @Override
    public boolean equals(Object obj) {
        DireccionClienteCCDTO dircli;
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (this.getClass() != obj.getClass()) {
            return false;
        }
        dircli = this.getClass().cast(obj);

        if (cliente == dircli.getCliente()
                || (cliente != null && dircli.getCliente() != null && UtilsEnum.instance.equalsObject(cliente.getId(), dircli.getId()))) {
            if (direccion == dircli.getDireccion() || (direccion != null && dircli.getDireccion() != null && direccion.getId() != null
                    && UtilsEnum.instance.equalsObject(direccion.getId(), dircli.getDireccion().getId()))) {
                return true;
            }
        }

        return false;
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

    /**
     * @return the direccion
     */
    public DireccionCCDTO getDireccion() {
        return direccion;
    }

    /**
     * @param direccion
     *            the direccion to set
     */
    public void setDireccion(DireccionCCDTO direccion) {
        this.direccion = direccion;
    }

    /**
     * @return the borrar
     */
    public boolean isBorrar() {
        return borrar;
    }

    /**
     * @param borrar
     *            the borrar to set
     */
    public void setBorrar(boolean borrar) {
        this.borrar = borrar;
    }

}