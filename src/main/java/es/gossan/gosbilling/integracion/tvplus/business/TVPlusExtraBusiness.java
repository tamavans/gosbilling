package es.gossan.gosbilling.integracion.tvplus.business;

import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;

public class TVPlusExtraBusiness extends TVPlusBusiness {

    @Override
    public void init() {
        super.tvPlusUsr = FinalParamGSEnum.TVPLUSEXTRA_USR;
        super.tvPlusPwd = FinalParamGSEnum.TVPLUSEXTRA_PWD;
        super.init();
    }
}
