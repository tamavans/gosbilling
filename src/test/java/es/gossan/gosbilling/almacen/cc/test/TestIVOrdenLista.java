package es.gossan.gosbilling.almacen.cc.test;

import java.util.Date;
import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.almacen.cc.business.IIVOrdenListaCCBusiness;
import es.gossan.gosbilling.almacen.cc.dto.IVOrdenListaCCDTO;

/**
 * test para probar rowmapper de mybatis
 * 
 * @author jmsanchezmartagon
 * 
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestIVOrdenLista {

    @Autowired(required = true)
    private IIVOrdenListaCCBusiness ivOrdenListaCCBusiness;

    @Test
    public void t00Create() {
        IVOrdenListaCCDTO item = null;
        try {
            item = ivOrdenListaCCBusiness.create(createItem());
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
    }

    /**
     * @return
     */
    private IVOrdenListaCCDTO createItem() {
        IVOrdenListaCCDTO item = new IVOrdenListaCCDTO(0l, 1l, 2d, new Date(), 1, 2l, 1l);
        return item;
    }

    @Test
    public void t10Update() {
        IVOrdenListaCCDTO item = null;
        try {
            item = ivOrdenListaCCBusiness.create(createItem());
            item.setCodSeq(2l);

            item = ivOrdenListaCCBusiness.modify(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getEstado());
    }

    @Test
    public void t20Delete() {
        IVOrdenListaCCDTO item = null;
        try {
            item = ivOrdenListaCCBusiness.create(createItem());
            ivOrdenListaCCBusiness.delete(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t40FindAll() {
        List<IVOrdenListaCCDTO> list = null;
        try {
            list = ivOrdenListaCCBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<IVOrdenListaCCDTO> list = null;
        try {
            IVOrdenListaCCDTO dto = createItem();
            dto.setFecFin(null);
            list = ivOrdenListaCCBusiness.find(dto);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        IVOrdenListaCCDTO item = null;
        IVOrdenListaCCDTO searchit = null;
        try {
            item = ivOrdenListaCCBusiness.create(createItem());

            searchit = ivOrdenListaCCBusiness.findById(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(searchit);
        Assert.assertNotNull(searchit.getId());
        Assert.assertNotNull(searchit.getCodSeq());
        Assert.assertNotNull(searchit.getEstado());
        Assert.assertNotNull(searchit.getEstado().getId());

        Assert.assertTrue(searchit.getId().equals(item.getId()));
        Assert.assertTrue(searchit.getCodSeq().equals(item.getCodSeq()));

    }

    /**
     * @return the ivOrdenListaCCBusiness
     */
    public IIVOrdenListaCCBusiness getIvOrdenListaCCBusiness() {
        return ivOrdenListaCCBusiness;
    }

    /**
     * @param ivOrdenListaCCBusiness
     *            the ivOrdenListaCCBusiness to set
     */
    public void setIvOrdenListaCCBusiness(IIVOrdenListaCCBusiness ivOrdenListaCCBusiness) {
        this.ivOrdenListaCCBusiness = ivOrdenListaCCBusiness;
    }

}
