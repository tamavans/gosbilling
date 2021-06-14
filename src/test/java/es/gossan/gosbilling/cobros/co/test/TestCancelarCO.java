package es.gossan.gosbilling.cobros.co.test;

import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.cobros.co.business.ICanceladoCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.CanceladoCODTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestCancelarCO {

    @Autowired(required = true)
    private ICanceladoCOBusiness canceladoCOBusiness;

    public TestCancelarCO() {
    }

    @Test
    public void t40Find() {
        List<CanceladoCODTO> list = null;
        try {
            CanceladoCODTO dto = new CanceladoCODTO();
            dto.setCodIntroCartera(804912l);
            list = canceladoCOBusiness.find(dto);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    /**
     * @return the canceladoCOBusiness
     */
    public ICanceladoCOBusiness getCanceladoCOBusiness() {
        return canceladoCOBusiness;
    }

    /**
     * @param canceladoCOBusiness
     *            the canceladoCOBusiness to set
     */
    public void setCanceladoCOBusiness(ICanceladoCOBusiness canceladoCOBusiness) {
        this.canceladoCOBusiness = canceladoCOBusiness;
    }

}
