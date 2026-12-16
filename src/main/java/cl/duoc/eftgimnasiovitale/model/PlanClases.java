package cl.duoc.eftgimnasiovitale.model;

public class PlanClases extends PlanEntrenamiento{
    private String disciplina;      //"Spinning", "Crossfit", "Yoga"
    private boolean paseLibreMulticlase;

    public PlanClases() {
        super();
    }

    public PlanClases(String codigoPlan, int duracionMeses, String estado, Socio socio,
                      String disciplina, boolean paseLibreMulticlase) {
        super(codigoPlan, duracionMeses, estado, socio);
        this.disciplina = disciplina;
        this.paseLibreMulticlase = paseLibreMulticlase;
    }

    @Override
    public int calcularCostoTotal() {
        int tarifaMensual = 35000;
        if (paseLibreMulticlase) {
            tarifaMensual += 10000;
        }
        return tarifaMensual * duracionMeses;
    }

    @Override
    public String getTipoPlan() {
        return "CLASES";
    }

    @Override
    public String getDetalleEspecifico() {
        return "Disciplina: " +  disciplina + (paseLibreMulticlase ? " (Pase Libre)" : "");
    }

    public String getDisciplina() {
        return disciplina;
    }

    public void setDisciplina(String disciplina) {
        this.disciplina = disciplina;
    }

    public boolean isPaseLibreMulticlase() {
        return paseLibreMulticlase;
    }

    public void setPaseLibreMulticlase(boolean paseLibreMulticlase) {
        this.paseLibreMulticlase = paseLibreMulticlase;
    }
}
