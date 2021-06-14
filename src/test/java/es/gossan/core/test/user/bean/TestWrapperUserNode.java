package es.gossan.core.test.user.bean;

import junit.framework.Assert;

import org.junit.Test;

import es.gossan.core.user.bean.WrapperUserNode;

public class TestWrapperUserNode {

    @Test
    public void probarSumary() {
        WrapperUserNode node = new WrapperUserNode();

        for (int i = 0; i < 12; i++) {
            node.addSumary("" + i);
        }

        Assert.assertTrue(node.getSumary().length() <= 30);
    }
}
