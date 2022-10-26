package es.gossan.gosbilling.integracion.tvplus.business;

import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;

public class TVUpBusiness extends TVPlusBusiness {

    @Override
    public void init() {
        super.tvPlusUsr = FinalParamGSEnum.TVUP_USR;
        super.tvPlusPwd = FinalParamGSEnum.TVUP_PWD;
        super.init();
    }
}
