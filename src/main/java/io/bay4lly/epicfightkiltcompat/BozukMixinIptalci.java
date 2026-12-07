package io.bay4lly.epicfightkiltcompat;

import com.bawnorton.mixinsquared.adjuster.MixinAnnotationAdjusterRegistrar;
import com.bawnorton.mixinsquared.api.MixinCanceller;
import java.util.List;
import java.util.Set;

/**
 * kilt ile acilista direk coken epic fight mixinlerini burda iptal ediyoz
 * yoksa oyun daha acilmadan patliyo
 * bide diger mixin ayarlayiciyi burdan kaydediyoz
 *
 * yazar: bay4lly
 */
public class BozukMixinIptalci implements MixinCanceller {
    static {
        // diger sinifi burda kaydediyoz ki mixinler yuklenmeden devreye girsin
        MixinAnnotationAdjusterRegistrar.register(new MixinAyarlayici());
    }

    private static final Set<String> IPTAL_EDILENLER = Set.of(
        // bu arkadas forge tarafinda calisiyo ama kiltte direk cokertiyo o yuzden iptal
        "yesman.epicfight.mixin.client.MixinClientLevel"
    );

    @Override
    public boolean shouldCancel(List<String> targetClassNames, String mixinClassName) {
        if (IPTAL_EDILENLER.contains(mixinClassName)) {
            System.out.println("<bay4lly> bozuk mixin iptal edildi " + mixinClassName);
            return true;
        }
        return false;
    }
}
