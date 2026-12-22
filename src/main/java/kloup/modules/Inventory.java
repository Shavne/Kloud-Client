package kloup.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.Equippable;

/** Como mucho un clic de inventario por tick. El tótem tiene prioridad. */
final class Inventory {
    private static final EquipmentSlot[] ARMOR = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static int totemWait;
    private static int armorWait;

    private Inventory() {}

    static boolean totem(Minecraft mc) {
        if (totemWait > 0) totemWait--;
        if (!Runtime.on("totem") || totemWait > 0 || !ready(mc)) return false;
        if (mc.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)
                || mc.player.getHealth() > Runtime.value("totem", "health")) return false;
        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getItem(i).is(Items.TOTEM_OF_UNDYING)) {
                click(mc, menuSlot(i), 40, ClickType.SWAP); // 40 = mano secundaria
                totemWait = 3;
                return true;
            }
        }
        return false;
    }

    static void armor(Minecraft mc) {
        if (armorWait > 0) armorWait--;
        if (!Runtime.on("armor") || armorWait > 0 || !ready(mc)) return;
        for (int piece = 0; piece < 4; piece++) {
            EquipmentSlot slot = ARMOR[piece];
            ItemStack worn = mc.player.getItemBySlot(slot);
            double best = worn.isEmpty() ? 0 : score(worn, slot);
            int found = -1;
            for (int i = 0; i < 36; i++) {
                double s = score(mc.player.getInventory().getItem(i), slot);
                if (s > best + 0.001) {
                    best = s;
                    found = i;
                }
            }
            if (found < 0) continue;
            if (!worn.isEmpty()) {
                if (mc.player.getInventory().getFreeSlot() < 0) continue;
                click(mc, 5 + piece, 0, ClickType.QUICK_MOVE); // primero quita la vieja
            } else {
                click(mc, menuSlot(found), 0, ClickType.QUICK_MOVE);
            }
            armorWait = (int) Runtime.value("armor", "delay");
            return;
        }
    }

    /** Armadura + dureza; la durabilidad restante desempata. 0 si no va en ese hueco. */
    private static double score(ItemStack stack, EquipmentSlot slot) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable == null || equippable.slot() != slot) return 0;
        double total = 0;
        for (ItemAttributeModifiers.Entry e : stack.getOrDefault(
                DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY).modifiers()) {
            if (e.attribute().equals(Attributes.ARMOR)) total += e.modifier().amount() * 10;
            if (e.attribute().equals(Attributes.ARMOR_TOUGHNESS)) total += e.modifier().amount() * 3;
        }
        if (total <= 0) return 0;
        double left = stack.isDamageableItem() ? 1 - stack.getDamageValue() / (double) stack.getMaxDamage() : 1;
        return total + left;
    }

    private static boolean ready(Minecraft mc) {
        return mc.player.containerMenu == mc.player.inventoryMenu && mc.player.inventoryMenu.getCarried().isEmpty();
    }

    private static int menuSlot(int inventorySlot) { return inventorySlot < 9 ? 36 + inventorySlot : inventorySlot; }

    private static void click(Minecraft mc, int slot, int button, ClickType type) {
        mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, slot, button, type, mc.player);
    }
}
