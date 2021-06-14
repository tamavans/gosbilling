package es.gossan.core.test.maganeruser;

import static junit.framework.Assert.assertFalse;
import static junit.framework.Assert.assertNotNull;
import static junit.framework.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.core.dto.GosUser;
import es.gossan.core.security.db.bean.GossanUserDetailsManager;
import es.gossan.core.user.bean.UserNodeData;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class ManagerUserTest {

    @Autowired(required = true)
    private GossanUserDetailsManager gossanUserDetailsManager;

    @Test
    public void createUser() {
        // intentar crear un usuario nulo
        try {
            new GosUser(null, null, false, false, false, false, "", null, null);
        } catch (IllegalArgumentException e) {
            assertTrue(true);
        }

        // intentar crear un usuario vacio
        try {
            new GosUser("", "", false, false, false, false, "", "", new ArrayList<GrantedAuthority>());
        } catch (IllegalArgumentException e) {
            assertTrue(true);
        }

        try {
            this.gossanUserDetailsManager.createUser(new GosUser("user" + String.valueOf(new Date()), String.valueOf((new Date()).getTime()), false,
                    false, false, false, "DEFAULT", "Nombre Completo " + String.valueOf((new Date()).getTime()), new ArrayList<GrantedAuthority>(0)));
            // crear sin permisos
            this.gossanUserDetailsManager
                    .createUser(new GosUser("user1_" + String.valueOf(new Date()), String.valueOf((new Date()).getTime()), false, false, false,
                            false, "DEFAULT", "Nombre Completo " + String.valueOf((new Date()).getTime()), AuthorityUtils.NO_AUTHORITIES));

            this.gossanUserDetailsManager.createUser(new GosUser("user2_" + String.valueOf(new Date()), String.valueOf((new Date()).getTime()),
                    false, false, false, false, "DEFAULT", "Nombre Completo " + String.valueOf((new Date()).getTime()), AuthorityUtils
                            .createAuthorityList("ATH_1")));
            assertTrue(true);
        } catch (DataAccessException e) {
            assertTrue(false);
            e.printStackTrace();
        }

    }

    @Test
    public void findAllUser() {
        List<UserNodeData> list = null;
        list = this.gossanUserDetailsManager.findUser(new UserNodeData());
        assertNotNull(list);
        assertFalse(list.isEmpty());
    }

    @Test
    public void findUserByFilter() {
        List<UserNodeData> list = null;
        UserNodeData filtro = new UserNodeData();
        filtro.setName("u");
        filtro.setAccess("d");

        list = this.gossanUserDetailsManager.findUser(filtro);
        assertNotNull(list);
        assertFalse(list.isEmpty());

        filtro.setName("u");
        filtro.setAccess("d");
        filtro.setEnable(false);

        list = this.gossanUserDetailsManager.findUser(filtro);
        assertNotNull(list);
        assertFalse(list.isEmpty());

    }

    /**
     * @return the gossanUserDetailsManager
     */
    public GossanUserDetailsManager getGossanUserDetailsManager() {
        return gossanUserDetailsManager;
    }

    /**
     * @param gossanUserDetailsManager
     *            the gossanUserDetailsManager to set
     */
    public void setGossanUserDetailsManager(GossanUserDetailsManager gossanUserDetailsManager) {
        this.gossanUserDetailsManager = gossanUserDetailsManager;
    }

}
