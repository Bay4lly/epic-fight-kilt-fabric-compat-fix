package io.bay4lly.epicfightkiltcompat.mixin;

import net.minecraft.class_1297;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import net.minecraft.class_746;
import net.minecraft.class_757;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 3. sahista mobun onunde durunca kirmizi parlama oyuncunun sirtindan geciyodu cok cirkin duruyodu
 * parlamayi komple kapatmak yerine sadece kamera ile mob arasina bizim karakter girince gizliyoz
 * kenardayken veya 1. sahistayken parlama normal calismaya devam ediyo (not bu sınıf çalışmadı gibi ama çökmüyo çökmüyosa elleme qweqweqw)
 *
 * yazar: bay4lly
 */
@Mixin(value = class_310.class, priority = 1500)
public abstract class ParlamaDuzeltici {

    @Shadow(remap = false)
    public class_746 field_1724; // player (siktir edin not alıyom unutmiyim diye)

    @Shadow(remap = false)
    @Final
    public class_757 field_1773; // gameRenderer 

    @Inject(
        method = "method_27022(Lnet/minecraft/class_1297;)Z",
        at = @At("RETURN"),
        cancellable = true,
        remap = false
    )
    private void bay4lly$sirtParlamaGizle(class_1297 entity, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() || entity == null || this.field_1724 == null || entity == this.field_1724) {
            return;
        }
        if (this.field_1773 == null) {
            return;
        }
        class_4184 kamera = this.field_1773.method_19418(); // getMainCamera
        // sadece 3. sahistayken kontrol ediyoz 1. sahista parlama hep acik
        if (kamera == null || !kamera.method_19333()) {
            return;
        }

        class_243 kameraPos = kamera.method_19326(); // getPosition
        class_238 mobKutu = entity.method_5829();    // getBoundingBox
        class_243 mobMerkez = mobKutu.method_1005(); // getCenter
        class_238 oyuncuKutu = this.field_1724.method_5829().method_1014(0.28D); // inflate

        // kameradan moba giden isin bizim oyuncunun kutusuna carpiyosa parlamayi anlik gizle
        if (oyuncuKutu.method_992(kameraPos, mobMerkez).isPresent()) {
            cir.setReturnValue(false);
        }
    }
}
