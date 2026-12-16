package cl.duoc.eftgimnasiovitale.model;

public abstract class PlanEntrenamiento implements Calculable{
    protected String codigoPlan;
    protected int duracionMeses;
    protected String estado;
    protected Socio socio;

    public PlanEntrenamiento() {
        this.estado = "Pendiente pago";
    }

    public PlanEntrenamiento(String codigoPlan, int duracionMeses, String estado,  Socio socio) {
        this.codigoPlan = codigoPlan;
        this.duracionMeses = duracionMeses;
        this.estado = (estado == null || estado.isEmpty()) ? "Pendiente pago" : estado;
        this.socio = socio;
    }

    // METODO POLIMÓRFICO OBLIGATORIO (CADA SUBCLASE CALCULA SU TARIFA)
    public abstract int calcularCostoTotal();

    //METODO AUXILIAR PARA IDENTIFICAR EL TIPO DE PLAN
    public abstract String getTipoPlan();

    //METODO AUXILIAR PARA MOSTRAR EL DETALLE
    public abstract String getDetalleEspecifico();

    public String getCodigoPlan() {
        return codigoPlan;
    }

    public void setCodigoPlan(String codigoPlan) {
        this.codigoPlan = codigoPlan;
    }

    public int getDuracionMeses() {
        return duracionMeses;
    }

    public void setDuracionMeses(int duracionMeses) {
        this.duracionMeses = duracionMeses;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Socio getSocio() {
        return socio;
    }

    public void setSocio(Socio socio) {
        this.socio = socio;
    }

    //Getters apoyo directo a columnas de TableView
    public String getRutSocio() {
        return (socio != null) ? socio.getRut() : "";
    }

    public String getNombreSocio() {
        return (socio != null) ? socio.getNombreCompleto() : "";
    }
}
