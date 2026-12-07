package io.bay4lly.epicfightkiltcompat;

import com.bawnorton.mixinsquared.adjuster.tools.AdjustableAnnotationNode;
import com.bawnorton.mixinsquared.adjuster.tools.AdjustableInjectNode;
import com.bawnorton.mixinsquared.api.MixinAnnotationAdjuster;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.mixin.injection.Inject;

import java.util.List;

/**
 * epic fight bazi metodlara biraz fazla guvenmis
 * aboo forge bunu gormezden geliyo ama fabric o kadar da saf degil
 * oynayan kisi bune amina koyim boyle modu skm demesin diye duzeltek dedim
 *
 * yazar: bay4lly (diger developerler yaziyo bende yazam ne grk var bilmiyom ama mchorse fln yaziyodu)
 */
public class MixinAyarlayici implements MixinAnnotationAdjuster {

    @Override
    public AdjustableAnnotationNode adjust(
            List<String> targetClassNames,
            String mixinClassName,
            MethodNode handlerNode,
            AdjustableAnnotationNode annotationNode) {

        if (mixinClassName == null
                || !mixinClassName.startsWith("yesman.epicfight.mixin.")
                || !annotationNode.is(Inject.class)) {
            return annotationNode;
        }

        // forge ses etmiyo diye her sey serbest sanmislar galiba
        AdjustableInjectNode inject = annotationNode.as(AdjustableInjectNode.class);

        if (!inject.getCancellable()) {
            return annotationNode;
        }

        List<String> methods = inject.getMethod();

        if (methods == null || methods.stream().noneMatch(method ->
                method != null && method.contains("<init>"))) {
            return annotationNode;
        }

        System.out.println("<bay4lly> " + handlerNode.name
                + " icindeki gecersiz cancellable ayari kaldirildi fabric yine rahat durmadi");

        return inject.withCancellable(c -> false);
    }
}
