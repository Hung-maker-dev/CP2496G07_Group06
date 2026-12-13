//-------------------------- MAIN ----------------------------//
//  Filename	:	AdaptiveEngine.java
//  Purpose		:	Computerized Adaptive Testing with 3PL Item Response Theory. Estimators: EAP (N(0,1) prior) or MLE (grid).
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.util;

import java.util.List;

/** Computerized Adaptive Testing with 3PL Item Response Theory. Estimators: EAP (N(0,1) prior) or MLE (grid). */
public final class AdaptiveEngine {
    private AdaptiveEngine() {}

    public record Item(int id, double a, double b, double c) {}
    public record Response(Item item, boolean correct) {}
    public record Estimate(double theta, double se) {}

    public static double prob(double th, Item i) { return i.c() + (1 - i.c()) / (1 + Math.exp(-1.7 * i.a() * (th - i.b()))); }

    public static double information(double th, Item i) {
        double p = prob(th, i), q = 1 - p, k = (p - i.c()) / (1 - i.c());
        return 2.89 * i.a() * i.a() * k * k * q / p;
    }

    public static Estimate estimate(List<Response> rs, String method) {
        boolean eap = !"MLE".equalsIgnoreCase(method);
        double sw = 0, sx = 0, sxx = 0, best = Double.NEGATIVE_INFINITY, mle = 0;
        for (int g = -40; g <= 40; g++) {
            double th = g / 10.0, ll = 0;
            for (Response r : rs) { double p = prob(th, r.item()); ll += Math.log(r.correct() ? p : 1 - p); }
            if (eap) ll -= th * th / 2;
            if (ll > best) { best = ll; mle = th; }
        }
        for (int g = -40; g <= 40; g++) {
            double th = g / 10.0, ll = 0;
            for (Response r : rs) { double p = prob(th, r.item()); ll += Math.log(r.correct() ? p : 1 - p); }
            if (eap) ll -= th * th / 2;
            double w = Math.exp(ll - best); sw += w; sx += w * th; sxx += w * th * th;
        }
        double mean = sx / sw;
        if (eap) return new Estimate(mean, Math.sqrt(Math.max(sxx / sw - mean * mean, 0)));
        double info = 0; for (Response r : rs) info += information(mle, r.item());
        return new Estimate(mle, info > 0 ? 1 / Math.sqrt(info) : 9.99);
    }

    /** Next question = highest Fisher information at the current theta (first one: closest to medium difficulty). */
    public static Item next(double theta, List<Item> pool) {
        Item best = null; double bi = -1;
        for (Item i : pool) { double v = information(theta, i); if (v > bi) { bi = v; best = i; } }
        return best;
    }

    public static boolean shouldStop(int answered, int min, int max, double se, double targetSe) {
        return answered >= max || (answered >= min && se <= targetSe);
    }

    /** Converts theta to a 0-100 score. */
    public static double score(double theta) { return Math.round(10000.0 / (1 + Math.exp(-1.7 * theta))) / 100.0; }
}
