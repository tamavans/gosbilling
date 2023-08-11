/**
 * 
 */
package es.gossan.core.jsf.utils;

/**
 * @author jmsanchezmartagon
 * 
 */
public enum JSFOutCome {
    /**
     * la operación ha finalizado con exito.s
     */
    SUCCESS,
    /**
     * indica que debemos navegar al contexto de usuario registrado. Navegaciones que usan este accion: - login - index
     */
    USER,
    /**
     * indica que debemos navegar al contexto de administración. Navegaciones que usan este accion: - login - index
     */
    ADMIN,
    /**
     * Vuelve a la pantalla de entrada.
     */
    HOME,
    /**
     * Devuelve el flujo a la gestión.
     */
    MANAGER,
    /**
     * Vista de modificación
     */
    MODIFY,
    /**
     * Vista de Alta
     */
    CREATE,
    /**
     * Vuelve a la pantalla anterior
     */
    BACK,
    /**
     * Acceso a la pantalla de asignación de permisos del usuario.
     */
    RULES,
    /**
     * Crea una orden
     */
    ADD_ORDEN,
    /**
     * Busca una orden de un proveedor o almacen
     */
    SEARCH_ORDEN,
    /**
     * Accede la gestión de proveedores
     */
    MENU_CC_VI_PROVEEDOR_MANAGER,
    /**
     * Accede a la gestión de almacenes
     */
    MENU_CC_VI_ALMACEN_MANAGER,
    /***
     * Gestión de ordenes
     */
    MENU_CC_VI_ORDENES_MANAGER,
    /**
     * GEstión de Stock
     */
    MENU_CC_VI_STOCK_MANAGER,
    /**
     * vista de gestión de stock
     */
    VIEW_CC_VI_STOCK_MANAGER,
    /**
     * vista edición situación stock
     */
    EDIT_CC_VI_STOCK_MANAGER,
    /**
     * Servicios
     */
    SERVICIOS,
    /**
     * Edición de clientes
     */
    EDITAR_CLIENTE;

}
