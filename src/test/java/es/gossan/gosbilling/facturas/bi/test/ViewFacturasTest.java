package es.gossan.gosbilling.facturas.bi.test;

import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.facturas.bi.business.IViewFacturaBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.ViewFacturaBIDTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class ViewFacturasTest {

    @Autowired(required = true)
    private IViewFacturaBIBusiness viewFacturaBIBusiness;

    public ViewFacturasTest() {
    }

    @Test
    public void t40findFacturasByCliente() {
        List<ViewFacturaBIDTO> list = null;
        ViewFacturaBIDTO dto = new ViewFacturaBIDTO();

        dto.setCodCliente(43003009l);
        try {
            list = viewFacturaBIBusiness.findFacturasByCliente(dto);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    /**
     * @return the viewFacturaBIBusiness
     */
    public IViewFacturaBIBusiness getViewFacturaBIBusiness() {
        return viewFacturaBIBusiness;
    }

    /**
     * @param viewFacturaBIBusiness
     *            the viewFacturaBIBusiness to set
     */
    public void setViewFacturaBIBusiness(IViewFacturaBIBusiness viewFacturaBIBusiness) {
        this.viewFacturaBIBusiness = viewFacturaBIBusiness;
    }

}
