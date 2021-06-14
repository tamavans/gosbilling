/**
 * 
 */
package es.gossan.gosbilling.almacen.cc.test;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.almacen.cc.business.IIVOrdenesCCBusiness;
import es.gossan.gosbilling.almacen.cc.dto.IVArticulosCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVOrdenListaCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVOrdenesCCDTO;
import es.gossan.gosbilling.param.sp.dto.EstadosSPDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestIVOrdenCC {

    @Autowired(required = true)
    private IIVOrdenesCCBusiness ivOrdenesCCBusiness;

    @Test
    public void t00Create() {
        IVOrdenesCCDTO item = null;
        try {
            item = ivOrdenesCCBusiness.create(createItem());
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
    }

    /**
     * @return
     */
    private IVOrdenesCCDTO createItem() {
        IVOrdenesCCDTO item = new IVOrdenesCCDTO();
        item.setName("_TEST_" + System.currentTimeMillis());
        item.setCodDestino(13l);
        item.setCodOrigen(7l);
        item.setIndOrden(1);
        item.setEstado(new EstadosSPDTO(1l));
        item.setFecOrden(new Date());

        return item;
    }

    @Test
    public void t10Update() {
        IVOrdenesCCDTO item = null;
        try {
            IVOrdenListaCCDTO articulo = new IVOrdenListaCCDTO(1l, null, 50d, null, null, new EstadosSPDTO(1l), new IVArticulosCCDTO(7l, null));
            item = ivOrdenesCCBusiness.create(createItem());
            item.setName("_TEST_UPDATE_" + System.currentTimeMillis());
            item.setArticulos(Arrays.asList(articulo));
            item = ivOrdenesCCBusiness.modify(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getEstado());
    }

    @Test
    public void t20Delete() {
        IVOrdenesCCDTO item = null;
        try {
            item = ivOrdenesCCBusiness.create(createItem());
            ivOrdenesCCBusiness.delete(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t40FindAll() {
        List<IVOrdenesCCDTO> list = null;
        try {
            list = ivOrdenesCCBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<IVOrdenesCCDTO> list = null;
        try {
            IVOrdenesCCDTO dto = createItem();
            dto.setName(null);
            dto.setFecFin(null);
            dto.setFecOrden(null);
            list = ivOrdenesCCBusiness.find(dto);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        IVOrdenesCCDTO item = null;
        IVOrdenesCCDTO searchit = null;
        try {
            item = ivOrdenesCCBusiness.create(createItem());
            searchit = ivOrdenesCCBusiness.findById(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(searchit);
        Assert.assertNotNull(searchit.getId());
        Assert.assertNotNull(searchit.getEstado());
        Assert.assertNotNull(searchit.getEstado().getId());

    }
}
