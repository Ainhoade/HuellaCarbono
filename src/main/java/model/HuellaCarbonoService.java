package model;

public class HuellaCarbonoService {
	
	  // Factores kg CO2/km
    public static final double FACTOR_COCHE = 0.21;
    public static final double FACTOR_AUTOBUS = 0.10;
    public static final double FACTOR_TREN = 0.04;
    public static final double FACTOR_BICI = 0.00;
    public static final double FACTOR_PIE = 0.00;

    public double calcularSemanal(String transporte, double kmDiarios, int diasSemanales) {
        double factor = getFactor(transporte);
        return kmDiarios * diasSemanales * factor;
    }

    public String clasificarImpacto(double kgSem) {
        if (kgSem <= 5.0) return "Baja";
        if (kgSem <= 15.0) return "Media";
        return "Alta";
    }

    public String proponerCompensacion(double kgSem) {
        // 1 árbol ≈ 21 kg/año → ~0.40 kg/sem (según enunciado)
        double arboles = kgSem / 0.40; // número de árboles aproximado (semana→aprox anualizado en enunciado)
        // km bici equivalentes si se sustituye coche: kgSem / 0.21
        double kmBici = kgSem / FACTOR_COCHE;
        return String.format("Para compensar %.2f kg: ~%.0f árboles (equivalente anual) o %.1f km en bici si sustituyes el coche esta semana.",
                             kgSem, Math.ceil(arboles), kmBici);
    }

    private double getFactor(String transporte) {
        if (transporte == null) return 0.0;
        switch (transporte) {
            case "COCHE": return FACTOR_COCHE;
            case "AUTOBUS": return FACTOR_AUTOBUS;
            case "TREN": return FACTOR_TREN;
            case "BICI": return FACTOR_BICI;
            case "PIE": return FACTOR_PIE;
            default: return 0.0;
        }
    }

}
