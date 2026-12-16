package cl.duoc.eftgimnasiovitale.model;

public class PlanSala extends PlanEntrenamiento{
    private String turnoAcceso;     // "Mañana", "Tarde", "Full"
    private boolean incluyeZonaFuncional;

    public PlanSala() {
        super();
    }

    public PlanSala(String codigoPlan, int duracionMeses, String estado, Socio socio,
                    String turnoAcceso, boolean incluyeZonaFuncional) {
        super(codigoPlan, duracionMeses, estado, socio);
        this.turnoAcceso = turnoAcceso;
        this.incluyeZonaFuncional = incluyeZonaFuncional;
    }

    @Override
    public int calcularCostoTotal() {
        int tarifaMensual = 25000;
        if (incluyeZonaFuncional) {
            tarifaMensual += 5000;
        }

        return tarifaMensual * duracionMeses;

    }

    @Override
    public String getTipoPlan() {
        return "SALA";
    }

    @Override
    public String getDetalleEspecifico() {
        return "Turno: " + turnoAcceso + (incluyeZonaFuncional ? " + Zona Funcional" : "");
    }

    public String getTurnoAcceso() {
        return turnoAcceso;
    }

    public void setTurnoAcceso(String turnoAcceso) {
        this.turnoAcceso = turnoAcceso;
    }

    public boolean isIncluyeZonaFuncional() {
        return incluyeZonaFuncional;
    }

    public void setIncluyeZonaFuncional(boolean incluyeZonaFuncional) {
        this.incluyeZonaFuncional = incluyeZonaFuncional;
    }
}
