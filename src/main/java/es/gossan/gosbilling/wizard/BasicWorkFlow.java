package es.gossan.gosbilling.wizard;

import java.util.Arrays;
import java.util.Stack;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.scope.FlashScope;
import es.gossan.core.scope.GosFlashConextEnum;
import es.gossan.gosbilling.comercial.mk.bean.OfertaComercialWorkFlow;
import es.gossan.gosbilling.comercial.mk.dto.NavegacionDTO;

public abstract class BasicWorkFlow extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 154699256544118956L;

    private static final String PARAM_AND = "&amp;";
    // private static final Logger logger = Logger.getLogger(OfertaComercialWorkFlow.class);

    // gestiones botones
    private boolean visibleSiguiente;
    private boolean visibleAtras;
    private boolean visibleCancelar;
    private boolean visibleFinalizar;

    // pensado para la navegación.
    private IAccionBotonMK botonSiguiente;
    private IAccionBotonMK botonFinalizar;
    private IAccionBotonMK botonAtras;

    // Ventana
    private String titulo; // titulo de la ventana.
    private String paso; // nombre del paso.
    private int numPasos;
    private int estado = 0; // contador de número de pasos;
    private int width = 900; // Ancho de la ventana

    private boolean activo; // marca como activo el wizard, intentamos evitar que alguien acceda un paso intermedio sin inicializar por url.

    // Pila navegacion
    private Stack<NavegacionDTO> pila;

    private String update; // id de la vista que queremos acutalizar al pulsar en siguiente.

    private GrafosEstadosMKEnum operacion; // operacion que vamos a realizar.

    @Override
    public void init() {
        visibleAtras = false;
        visibleSiguiente = true;
        visibleCancelar = true;
        visibleFinalizar = false;
        pila = new Stack<NavegacionDTO>();
        numPasos = 5;
        estado = 0;
        titulo = "Sin titulo ventan";
        paso = "Sin titulo paso";
        activo = false;

        String sid = JSFUtils.instance.getParameter(AttributeEnum.COD_OPERACION.name().toLowerCase());
        if (!StringUtils.isBlank(sid)) {
            try {
                operacion = GrafosEstadosMKEnum.inverse(Integer.parseInt(sid));
            } catch (Exception ex) {
                operacion = null;
            }
        }

        initwizard();
    }

    public abstract void initwizard();

    public void addPaginaActual(String paginaActual, String... param) {

        update = ""; // evitamos errores por olvido de limpiar este campo en cualquier pantalla de wizard

        if (pila != null && !pila.isEmpty()) {
            NavegacionDTO nav = pila.peek();
            if (!StringUtils.equals(nav.getPagina(), paginaActual)) {
                if (param != null && param.length > 0) {
                    pila.add(new NavegacionDTO(paginaActual, Arrays.asList(param)));
                } else {
                    pila.add(new NavegacionDTO(paginaActual));
                }
            }
        } else {
            if (pila == null) {
                pila = new Stack<NavegacionDTO>();
            }
            if (param != null && param.length > 0) {
                pila.add(new NavegacionDTO(paginaActual, Arrays.asList(param)));
            } else {
                pila.add(new NavegacionDTO(paginaActual));
            }
        }

    }

    public String siguiente() {
        String outcome = null;
        int pos = 0;
        if (botonSiguiente != null) {
            pos = botonSiguiente.action();
            if (pos >= 0) {
                NavegacionDTO nav = (NavegacionDTO) pila.peek();
                outcome = EstadosMKEnum.instance.siguienteEstado(operacion, nav.getPagina(), pos);
                outcome += StaticRed.JSF_STATIC_REDIRECT;

                if (!StringUtils.isBlank(outcome)) {
                    String conversacion = (String) JSFUtils.instance.getViewMap(FlashScope.JSF_REQUEST_PARAM);

                    if (PARAM_AND.equals(outcome.substring(outcome.length() - PARAM_AND.length()))) {
                        outcome += FlashScope.JSF_REQUEST_PARAM + "=" + conversacion;
                    } else {
                        outcome += PARAM_AND + FlashScope.JSF_REQUEST_PARAM + "=" + conversacion;
                    }
                    estado++;
                    visibleAtras = true;
                }
            } else {
                outcome = null;
            }
        }
        return outcome;
    }

    public String atras() {
        String outcome = null;

        if (botonAtras != null) {
            botonAtras.action();
        }

        if (!pila.isEmpty()) {
            NavegacionDTO navegacion = pila.pop();
            navegacion = pila.pop();
            if (navegacion != null) {
                outcome = navegacion.getPagina() + StaticRed.JSF_STATIC_REDIRECT;

                if (navegacion.getParam() != null && !navegacion.getParam().isEmpty()) {
                    for (String item : navegacion.getParam()) {
                        if (!StringUtils.isBlank(item)) {
                            outcome += item + PARAM_AND;
                        }
                    }
                }
                String conversacion = (String) JSFUtils.instance.getViewMap(FlashScope.JSF_REQUEST_PARAM);
                outcome += FlashScope.JSF_REQUEST_PARAM + "=" + conversacion;
                estado--;
                if (estado == 0) {
                    visibleAtras = false;
                }
            }
        }
        return outcome;
    }

    public String cancelar() {
        // Borrar bean
        GosFlashConextEnum.instance.getFlashMap().remove(OfertaComercialWorkFlow.KEY_BEAN);
        return StaticRed.HOME + StaticRed.JSF_STATIC_REDIRECT;
    }

    public String finalizar() {
        int pos = 0;
        String outcome = null;
        if (botonFinalizar != null) {
            pos = botonFinalizar.action();
            if (pos >= 0) {
                NavegacionDTO nav = (NavegacionDTO) pila.peek();
                outcome = EstadosMKEnum.instance.siguienteEstado(operacion, nav.getPagina(), pos);

                pila.add(new NavegacionDTO(outcome));
                outcome += StaticRed.JSF_STATIC_REDIRECT;

                String conversacion = (String) JSFUtils.instance.getViewMap(FlashScope.JSF_REQUEST_PARAM);
                if (PARAM_AND.equals(outcome.substring(outcome.length() - PARAM_AND.length()))) {
                    outcome += FlashScope.JSF_REQUEST_PARAM + "=" + conversacion;
                } else {
                    outcome += PARAM_AND + FlashScope.JSF_REQUEST_PARAM + "=" + conversacion;
                }
                estado++;
                visibleAtras = true;
            }
        }
        return outcome;
    }

    public void truncarPilaNavegacion() {
        NavegacionDTO nav = this.pila.pop();
        this.pila.clear();
        this.pila.push(nav);
        nav = null;
    }

    /**
     * @return the visibleSiguiente
     */
    public boolean isVisibleSiguiente() {
        return visibleSiguiente;
    }

    /**
     * @param visibleSiguiente
     *            the visibleSiguiente to set
     */
    public void setVisibleSiguiente(boolean visibleSiguiente) {
        this.visibleSiguiente = visibleSiguiente;
    }

    /**
     * @return the visibleAtras
     */
    public boolean isVisibleAtras() {
        return visibleAtras;
    }

    /**
     * @param visibleAtras
     *            the visibleAtras to set
     */
    public void setVisibleAtras(boolean visibleAtras) {
        this.visibleAtras = visibleAtras;
    }

    /**
     * @return the visibleCancelar
     */
    public boolean isVisibleCancelar() {
        return visibleCancelar;
    }

    /**
     * @param visibleCancelar
     *            the visibleCancelar to set
     */
    public void setVisibleCancelar(boolean visibleCancelar) {
        this.visibleCancelar = visibleCancelar;
    }

    /**
     * @return the visibleFinalizar
     */
    public boolean isVisibleFinalizar() {
        return visibleFinalizar;
    }

    /**
     * @param visibleFinalizar
     *            the visibleFinalizar to set
     */
    public void setVisibleFinalizar(boolean visibleFinalizar) {
        this.visibleFinalizar = visibleFinalizar;
    }

    /**
     * @return the botonSiguiente
     */
    public IAccionBotonMK getBotonSiguiente() {
        return botonSiguiente;
    }

    /**
     * @param botonSiguiente
     *            the botonSiguiente to set
     */
    public void setBotonSiguiente(IAccionBotonMK botonSiguiente) {
        this.botonSiguiente = botonSiguiente;
    }

    /**
     * @return the botonFinalizar
     */
    public IAccionBotonMK getBotonFinalizar() {
        return botonFinalizar;
    }

    /**
     * @param botonFinalizar
     *            the botonFinalizar to set
     */
    public void setBotonFinalizar(IAccionBotonMK botonFinalizar) {
        this.botonFinalizar = botonFinalizar;
    }

    /**
     * @return the botonAtras
     */
    public IAccionBotonMK getBotonAtras() {
        return botonAtras;
    }

    /**
     * @param botonAtras
     *            the botonAtras to set
     */
    public void setBotonAtras(IAccionBotonMK botonAtras) {
        this.botonAtras = botonAtras;
    }

    /**
     * @return the titulo
     */
    public String getTitulo() {
        return titulo;
    }

    /**
     * @param titulo
     *            the titulo to set
     */
    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    /**
     * @return the paso
     */
    public String getPaso() {
        return paso;
    }

    /**
     * @param paso
     *            the paso to set
     */
    public void setPaso(String paso) {
        this.paso = paso;
    }

    /**
     * @return the numPasos
     */
    public int getNumPasos() {
        return numPasos;
    }

    /**
     * @param numPasos
     *            the numPasos to set
     */
    public void setNumPasos(int numPasos) {
        this.numPasos = numPasos;
    }

    /**
     * @return the estado
     */
    public int getEstado() {
        return estado;
    }

    /**
     * @param estado
     *            the estado to set
     */
    public void setEstado(int estado) {
        this.estado = estado;
    }

    /**
     * @return the width
     */
    public int getWidth() {
        return width;
    }

    /**
     * @param width
     *            the width to set
     */
    public void setWidth(int width) {
        this.width = width;
    }

    /**
     * @return the activo
     */
    public boolean isActivo() {
        return activo;
    }

    /**
     * @param activo
     *            the activo to set
     */
    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    /**
     * @return the pila
     */
    public Stack<NavegacionDTO> getPila() {
        return pila;
    }

    /**
     * @param pila
     *            the pila to set
     */
    public void setPila(Stack<NavegacionDTO> pila) {
        this.pila = pila;
    }

    /**
     * @return the update
     */
    public String getUpdate() {
        return update;
    }

    /**
     * @param update
     *            the update to set
     */
    public void setUpdate(String update) {
        this.update = update;
    }

    /**
     * @return the operacion
     */
    public GrafosEstadosMKEnum getOperacion() {
        return operacion;
    }

    /**
     * @param operacion
     *            the operacion to set
     */
    public void setOperacion(GrafosEstadosMKEnum operacion) {
        this.operacion = operacion;
    }

}
