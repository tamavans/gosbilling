package es.gossan.gosbilling.asignar.valores.cc.abonado;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.asignar.valores.cc.AsignarValoresEntidades;
import es.gossan.gosbilling.comercial.mk.business.IPaquetesMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class AsignarValoresAbonadoOnly implements AsignarValoresEntidades<AbonadosCCDTO> {

    private IParamGSBusiness paramGSBusiness;
    private IPaquetesMKBusiness paquetesMKBusiness;

    @Override
    public void asignarValores(AbonadosCCDTO dto) throws RuleException, BusinessException {
        if (dto != null) {
            autocompletarTxtTerminal(dto);
        }
    }

    private void autocompletarTxtTerminal(AbonadosCCDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isNotBlank(dto.getTxtTerminal()) || dto.getPaquete() == null) {
            return;
        }

        PaquetesMKDTO paquete = paquetesMKBusiness.findById(dto.getPaquete());
        Long codProducto = paquete.getProducto().getId();
        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TXT_TERMINAL_AUTOCOMPLETABLE_POR_COD_PRODUCTO);

        if (param == null) {
            return;
        }

        List<String> valoresParametro = getValorParametro(param);

        if (valoresParametro.contains(codProducto.toString())) {
            dto.setTxtTerminal(dto.getCliente().getCodCliente() + "_" + System.currentTimeMillis());
        }
    }

    private List<String> getValorParametro(ParamGSDTO param) {

        if (param.getValorMultiple() != null) {
            return Arrays.asList(param.getValorMultiple());
        }

        if (param.getValor() != null) {
            return Arrays.stream(param.getValor().split(",")) //
                    .map(String::trim).toList();
        }
        return Collections.emptyList();
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setPaquetesMKBusiness(IPaquetesMKBusiness paquetesMKBusiness) {
        this.paquetesMKBusiness = paquetesMKBusiness;
    }
}
