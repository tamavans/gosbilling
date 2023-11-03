package es.gossan.gosbilling.cobros.devoluciones.co.business;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.config.AbstractFactoryBean;

import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class DevolucionAbstractFactory extends AbstractFactoryBean<IDevolucionesBancarias> {

    public DevolucionAbstractFactory() {
        this.setSingleton(false);
    }

    @Override
    public Class<?> getObjectType() {
        return IDevolucionesBancarias.class;
    }

    @Override
    protected IDevolucionesBancarias createInstance() throws Exception {
        ParamGSDTO param = null;
        DevolucionAbstractDecorator decorador = null;
        DevolucionAbstractDecorator decoTmp = null;

        IParamGSBusiness paramGSBusiness = this.getBeanFactory().getBean("paramGSBusiness", IParamGSBusiness.class);
        Devolucion devolucion = this.getBeanFactory().getBean(Devolucion.class);

        // cargo directo
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CARGO_DIRECTO_DEVOLUCION);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            decoTmp = this.getBeanFactory().getBean(CargoDirectoDevolucionDecorator.class);
            decoTmp.setComponenteDevolucion(devolucion);
            decorador = decoTmp;
        }
        // inicidencia
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_ESTADO);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            decoTmp = this.getBeanFactory().getBean(IncidenciaDevolucionDecorator.class);
            decoTmp.setComponenteDevolucion(decorador == null ? devolucion : decorador);
            decorador = decoTmp;
        }
        // cargos extra
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DEVOLUCION_CARGO_EXTRA_IMPORTE);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            decoTmp = this.getBeanFactory().getBean(CargosExtrasDevolucionDecorator.class);
            decoTmp.setComponenteDevolucion(decorador == null ? devolucion : decorador);
            decorador = decoTmp;
        }
        // factura inmediata
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DEVOLUCION_FI_CONCEPTO);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            decoTmp = this.getBeanFactory().getBean(FacturaInmediataDevolucionDecorator.class);
            decoTmp.setComponenteDevolucion(decorador == null ? devolucion : decorador);
            decorador = decoTmp;
        }
        // paymefy
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PAYMEFY_GOSBILLING);
        if (param != null && !StringUtils.isBlank(param.getValor())) {

            // Si existe la URL de la V1 del API de Paymefy, quiere decir que la versión legacy no se está usando, en ese caso la notificación de las
            // devoluciones a Paymefy se están gestionando en MQ
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PAYMEFY_V1_URL);
            if (param == null || StringUtils.isBlank(param.getValor())) {
                decoTmp = this.getBeanFactory().getBean(PaymefyDevolucionDecorator.class);
                decoTmp.setComponenteDevolucion(decorador == null ? devolucion : decorador);
                decorador = decoTmp;
            }
        }

        // MQ
        decoTmp = this.getBeanFactory().getBean(MqDevolucionDecorator.class);
        decoTmp.setComponenteDevolucion(decorador == null ? devolucion : decorador);
        decorador = decoTmp;

        return decorador;
    }

}
