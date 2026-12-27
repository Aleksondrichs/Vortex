package dev.vortex;

final class Wear {
    static double percent(int left,int max){
        return max<=0?Double.NaN:100.0*left/max;
    }
    static String label(double pct,int precision){
        if(!Double.isFinite(pct))return "N/A";
        return java.math.BigDecimal.valueOf(pct).setScale(Math.clamp(precision,0,3),
            java.math.RoundingMode.HALF_UP).toPlainString()+"%";
    }
}
