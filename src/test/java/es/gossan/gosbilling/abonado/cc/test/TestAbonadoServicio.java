package es.gossan.gosbilling.abonado.cc.test;

import java.util.Date;
import java.util.List;

import junit.framework.Assert;

import org.apache.commons.lang.math.RandomUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.abonado.cc.business.IAbonadoServicioCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoServicioCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.comercial.mk.dto.ServiciosMKDTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestAbonadoServicio {

    @Autowired(required = true)
    private IAbonadoServicioCCBusiness abonadoServicioCCBusiness;

    @Test
    public void t00Create() {
        AbonadoServicioCCDTO item = null;
        try {
            item = abonadoServicioCCBusiness.create(createItem());
        } catch (Exception e) {
            Assert.assertTrue(e.getMessage(), false);
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
    }

    @Test
    public void t10Update() {
        AbonadoServicioCCDTO item = null;
        try {
            item = abonadoServicioCCBusiness.create(createItem());
            item.setName("UPDATE_" + System.currentTimeMillis());
            item = abonadoServicioCCBusiness.modify(item);
        } catch (Exception e) {
            Assert.assertTrue(e.getMessage(), false);
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
    }

    @Test
    public void t20Delete() {
        AbonadoServicioCCDTO item = null;
        try {
            item = abonadoServicioCCBusiness.create(createItem());
            abonadoServicioCCBusiness.delete(item);
        } catch (Exception e) {
            Assert.assertTrue(e.getMessage(), false);
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t40FindAll() {
        List<AbonadoServicioCCDTO> list = null;
        try {
            list = abonadoServicioCCBusiness.findAll(null);
        } catch (Exception e) {
            Assert.assertTrue(e.getMessage(), false);
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<AbonadoServicioCCDTO> list = null;
        try {
            AbonadoServicioCCDTO dto = new AbonadoServicioCCDTO();
            dto.setName("%a%");
            list = abonadoServicioCCBusiness.find(dto);
        } catch (Exception e) {
            Assert.assertTrue(e.getMessage(), false);
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        AbonadoServicioCCDTO item = null;
        AbonadoServicioCCDTO searchit = null;
        try {
            item = abonadoServicioCCBusiness.create(createItem());
            searchit = abonadoServicioCCBusiness.findById(item);
        } catch (Exception e) {
            Assert.assertTrue(e.getMessage(), false);
            e.printStackTrace();
        }

        Assert.assertNotNull(searchit);
        Assert.assertNotNull(searchit.getId());
        Assert.assertNotNull(searchit.getName());
        Assert.assertNotNull(searchit.getAbonado());

        Assert.assertTrue(searchit.getId().equals(item.getId()));
    }

    private AbonadoServicioCCDTO createItem() {
        AbonadoServicioCCDTO item = new AbonadoServicioCCDTO();
        item.setAbonado(new AbonadosCCDTO());
        item.setServicio(new ServiciosMKDTO());

        item.getAbonado().setId(43000150l);
        item.getServicio().setId(1l);
        item.setId((long) Math.abs(RandomUtils.nextInt()));
        item.setFecDesde(new Date());
        item.setFecHasta(new Date());

        item.setImpPrecio(new Double(3.5d));
        item.setIndProrrateo(3);
        item.setIndFacturable(1);
        item.setNumCiclosAplicar(2l);
        item.setNumCiclosFact(2l);
        item.setTxtConcepto(" CONCEPTO ");
        return item;
    }

    /**
     * @return the abonadoServicioCCBusiness
     */
    public IAbonadoServicioCCBusiness getAbonadoServicioCCBusiness() {
        return abonadoServicioCCBusiness;
    }

    /**
     * @param abonadoServicioCCBusiness
     *            the abonadoServicioCCBusiness to set
     */
    public void setAbonadoServicioCCBusiness(IAbonadoServicioCCBusiness abonadoServicioCCBusiness) {
        this.abonadoServicioCCBusiness = abonadoServicioCCBusiness;
    }

}
