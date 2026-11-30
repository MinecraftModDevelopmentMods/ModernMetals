package zone.moddev.mc.modernmetals.recipe;

import java.util.Collections;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.fml.server.ServerLifecycleHooks;
import zone.moddev.mc.modernmetals.ModernMetals;

/** Restores discovery for inventories and advancement progress saved before a recipe update. */
@Mod.EventBusSubscriber(modid = ModernMetals.MOD_ID)
public final class RecipeDiscovery {
    private static volatile boolean pendingReload;
    private RecipeDiscovery() {}

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
        player.getServer().execute(() -> discover(player));
    }

    @SubscribeEvent
    public static void onReload(AddReloadListenerEvent event) {
        event.addListener((net.minecraft.resources.IResourceManagerReloadListener) resources -> pendingReload = true);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !pendingReload) return;
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        pendingReload = false;
        // Player advancements are reloaded after the resource listeners finish.
        server.getPlayerList().getPlayers().forEach(RecipeDiscovery::discover);
    }

    public static void discover(ServerPlayerEntity player) {
        // Single-item inventory criteria check the changed stack in 1.16.
        for (int slot = 0; slot < player.inventory.getContainerSize(); slot++) {
            ItemStack stack = player.inventory.getItem(slot);
            if (!stack.isEmpty()) CriteriaTriggers.INVENTORY_CHANGED.trigger(player, player.inventory, stack);
        }
        for (IRecipe recipe : player.getServer().getRecipeManager().getRecipes()) {
            if (!ModernMetals.MOD_ID.equals(recipe.getId().getNamespace()) || recipe.isSpecial()
                    || player.getRecipeBook().contains(recipe)) continue;
            Advancement advancement = player.getServer().getAdvancements().getAdvancement(
                    new ResourceLocation(ModernMetals.MOD_ID, "recipes/" + recipe.getId().getPath()));
            if (advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone()) {
                player.awardRecipes(Collections.singletonList(recipe));
            }
        }
    }
}
