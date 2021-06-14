/**
 * 
 */
package es.gossan.gosbilling.gs.param;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.gs.dto.TipoGSEnum;

/**
 * @author jmsanchezmartagon
 * 
 */

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestParamGS {

    @Autowired(required = true)
    private IParamGSBusiness paramGSBusiness;

    @Test
    public void obtenreParametro() {
        ParamGSDTO param = null;
        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BAR_CODE_MODE);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(param);
        Assert.assertNotNull(param.getKey());
        Assert.assertNotNull(param.getToken());
        Assert.assertNotNull(param.getValor());
        Assert.assertNotNull(param.getTipo());
        if (param.getTipo().getValue() == TipoGSEnum.MULTIPLE.getValue()) {
            Assert.assertNotNull(param.getValorMultiple());
        }
    }

    /**
     * @return the paramGSBusiness
     */
    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    /**
     * @param paramGSBusiness
     *            the paramGSBusiness to set
     */
    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

}
