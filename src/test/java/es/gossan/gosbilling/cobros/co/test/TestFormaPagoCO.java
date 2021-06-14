package es.gossan.gosbilling.cobros.co.test;

import java.util.List;
import java.util.UUID;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.co.business.IFormaPagoCOBusiness;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestFormaPagoCO {

    @Autowired(required = true)
    private IFormaPagoCOBusiness formaPagoCOBusiness;

    @Test
    public void t00Create() {
        try {
            formaPagoCOBusiness.create(crearItem());
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false);
        }
    }

    @Test
    public void t10Update() {
        FormaPagoCODTO dto = null;
        try {
            dto = formaPagoCOBusiness.create(crearItem());
            dto.setTxtDescripcionDefecto("descccUpdate");
            dto.setTxtPresentador("presentadorUpdate");
            formaPagoCOBusiness.modify(dto);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false);
        }
    }

    // @Test
    public void t40FindAll() {
        List<FormaPagoCODTO> list = null;
        try {
            list = formaPagoCOBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    // @Test
    public void t40Find() {
        List<FormaPagoCODTO> list = null;
        try {
            FormaPagoCODTO dto = new FormaPagoCODTO();
            dto.setName("%a%");
            list = formaPagoCOBusiness.find(dto);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    // @Test
    public void t40FindById() {
        FormaPagoCODTO item = null;
        try {
            item = new FormaPagoCODTO(1l);
            item = formaPagoCOBusiness.findById(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
    }

    private FormaPagoCODTO crearItem() {
        FormaPagoCODTO dto = new FormaPagoCODTO();
        dto.setCodBancoN19(1);
        dto.setCodCCCCobro("cuenta0000");
        dto.setCodN19(0);
        dto.setCodOficinaN19(0);
        dto.setIndFiscal("dni-adsf");
        dto.setIndPagoCobrado(1);
        dto.setIndSufijoEnvio("suf");
        dto.setName(UUID.randomUUID().toString().substring(0, 20));
        dto.setTxtDescripcionDefecto("desccc");
        dto.setTxtPresentador("presentador");
        return dto;
    }
}
