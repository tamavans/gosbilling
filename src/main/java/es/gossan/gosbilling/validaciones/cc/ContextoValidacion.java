package es.gossan.gosbilling.validaciones.cc;

import java.util.Map;

import es.gossan.core.utils.GosSystemEnum;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.validaciones.cc.abonado.ValidarAbonadoImpl;

public class ContextoValidacion {
    // private final String ONLYCABLE = "OnlyCable";
    // private final String POLARIS = "Polaris";
    // private final String ALMANSA = "Almansa";
    // private final String TELECANAL = "TeleCanal";
    // private final String MAGTEL = "MagTel";
    //
    private Map<String, ValidarEntidades<ClienteCCDTO>> factoriesCliente;
    private Map<String, ValidarEntidades<AbonadosCCDTO>> factoriesAbonado;

    public ValidarEntidades<ClienteCCDTO> obtenerValidadorCliente() {
        ValidarEntidades<ClienteCCDTO> validador = null;
        String cliente = GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID);
        validador = factoriesCliente.get(cliente);
        return (validador == null) ? factoriesCliente.get("generico") : validador;
        // if (ONLYCABLE.equalsIgnoreCase(cliente)) {
        // return new ValidarClienteOnly();
        // } else {
        // if (POLARIS.equalsIgnoreCase(cliente)) {
        // return new ValidarClientePolaris();
        // } else {
        // return new ValidarClienteImpl();
        // }
        // }
    }

    public ValidarEntidades<AbonadosCCDTO> obtenerValidadorAbonado() {
        ValidarEntidades<AbonadosCCDTO> validador = null;
        String cliente = GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID);
        validador = factoriesAbonado.get(cliente);
        return (validador == null) ? new ValidarAbonadoImpl() : validador;
        //
        // if (ONLYCABLE.equalsIgnoreCase(cliente)) {
        // return new ValidarAbonadoOnly();
        // } else {
        // return new ValidarAbonadoImpl();
        // }
    }

    /**
     * @return the factoriesCliente
     */
    public Map<String, ValidarEntidades<ClienteCCDTO>> getFactoriesCliente() {
        return factoriesCliente;
    }

    /**
     * @param factoriesCliente
     *            the factoriesCliente to set
     */
    public void setFactoriesCliente(Map<String, ValidarEntidades<ClienteCCDTO>> factoriesCliente) {
        this.factoriesCliente = factoriesCliente;
    }

    /**
     * @return the factoriesAbonado
     */
    public Map<String, ValidarEntidades<AbonadosCCDTO>> getFactoriesAbonado() {
        return factoriesAbonado;
    }

    /**
     * @param factoriesAbonado
     *            the factoriesAbonado to set
     */
    public void setFactoriesAbonado(Map<String, ValidarEntidades<AbonadosCCDTO>> factoriesAbonado) {
        this.factoriesAbonado = factoriesAbonado;
    }

}
