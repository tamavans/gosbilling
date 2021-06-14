package es.gossan.gosbilling.clientes.cc.dto;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;
import es.gossan.gosbilling.facturas.bi.dto.NumSerieBIDTO;

public class ClienteFacturasCCDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -4893485177754548786L;

    private ClienteCCDTO cliente;
    private Integer contador;
    /* name --> TXT_DESCRIPCION */
    private String txtNumformatopago;
    private FormaPagoCODTO formapago;
    private NumSerieBIDTO numSerie;

    public ClienteFacturasCCDTO() {
    }

    public ClienteFacturasCCDTO(Long idCliente, Integer contador, String descripcion) {
        this.setCliente(new ClienteCCDTO());
        this.getCliente().setId(idCliente);
        this.contador = contador;
        this.setName(descripcion);
    }

    /**
     * @return the cliente
     */
    public ClienteCCDTO getCliente() {
        return cliente;
    }

    /**
     * @return the contador
     */
    public Integer getContador() {
        return contador;
    }

    /**
     * @param contador
     *            the contador to set
     */
    public void setContador(Integer contador) {
        this.contador = contador;
    }

    /**
     * @param cliente
     *            the cliente to set
     */
    public void setCliente(ClienteCCDTO cliente) {
        this.cliente = cliente;
    }

    /**
     * @return the txtNumformatopago
     */
    public String getTxtNumformatopago() {
        return txtNumformatopago;
    }

    /**
     * @param txtNumformatopago
     *            the txtNumformatopago to set
     */
    public void setTxtNumformatopago(String txtNumformatopago) {
        this.txtNumformatopago = txtNumformatopago;
    }

    /**
     * @return the formapago
     */
    public FormaPagoCODTO getFormapago() {
        return formapago;
    }

    /**
     * @param formapago
     *            the formapago to set
     */
    public void setFormapago(FormaPagoCODTO formapago) {
        this.formapago = formapago;
    }

    public NumSerieBIDTO getNumSerie() {
        return numSerie;
    }

    public void setNumSerie(NumSerieBIDTO numSerie) {
        this.numSerie = numSerie;
    }

}