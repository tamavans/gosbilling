package es.gossan.gosbilling.llamadas;

import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.llamadas.ra.business.ICarrierRABusiness;
import es.gossan.gosbilling.llamadas.ra.dto.CarrierRADTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestCarrierRA {

    @Autowired(required = true)
    private ICarrierRABusiness carrierRABusiness;

    @Test
    public void t40FindAll() {
        List<CarrierRADTO> list = null;
        try {
            list = carrierRABusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false);
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    /**
     * @return the carrierRABusiness
     */
    public ICarrierRABusiness getCarrierRABusiness() {
        return carrierRABusiness;
    }

    /**
     * @param carrierRABusiness
     *            the carrierRABusiness to set
     */
    public void setCarrierRABusiness(ICarrierRABusiness carrierRABusiness) {
        this.carrierRABusiness = carrierRABusiness;
    }

}
