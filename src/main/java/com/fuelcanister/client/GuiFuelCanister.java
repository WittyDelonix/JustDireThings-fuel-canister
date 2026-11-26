package com.fuelcanister.client;

import com.fuelcanister.Reference;
import com.fuelcanister.container.ContainerFuelCanister;
import com.fuelcanister.container.FuelCanisterHandler;
import com.fuelcanister.item.FuelBurnHelper;
import com.fuelcanister.item.FuelCanisterItem;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;

import java.util.List;

public class GuiFuelCanister extends GuiContainer {

    private static final ResourceLocation BACKGROUND = new ResourceLocation(Reference.MOD_ID, "textures/gui/fuelcanister.png");

    private final ContainerFuelCanister container;

    public GuiFuelCanister(InventoryPlayer playerInventory, ContainerFuelCanister container) {
        super(container);
        this.container = container;
        this.xSize = 176;
        this.ySize = 166;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        drawInvalidSlotOverlays();
        renderHoveredToolTip(mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        int fuelLevel = container.getFuelLevel();
        String itemsLine = I18n.format("fuelcanister.amount.items",
                TooltipHelper.formatNumber(fuelLevel / (double) FuelCanisterItem.MINIMUM_TICKS_CONSUMED));
        String fuelLine = I18n.format("fuelcanister.amount.ticks", TooltipHelper.formatNumber(fuelLevel));
        fontRenderer.drawString(itemsLine, xSize / 2 - fontRenderer.getStringWidth(itemsLine) / 2, 5, 4210752);
        fontRenderer.drawString(fuelLine, xSize / 2 - fontRenderer.getStringWidth(fuelLine) / 2, 15, 4210752);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getTextureManager().bindTexture(BACKGROUND);
        int left = (width - xSize) / 2;
        int top = (height - ySize) / 2;
        drawTexturedModalRect(left, top, 0, 0, xSize, ySize);
    }

    private void drawInvalidSlotOverlays() {
        for (Slot slot : inventorySlots.inventorySlots) {
            if (slot.getHasStack() && !slot.isItemValid(slot.getStack())) {
                drawRect(guiLeft + slot.xPos, guiTop + slot.yPos, guiLeft + slot.xPos + 16, guiTop + slot.yPos + 16, 0x7FFF0000);
            }
        }
    }

    @Override
    protected void renderHoveredToolTip(int mouseX, int mouseY) {
        if (mc.player.inventory.getItemStack().isEmpty()) {
            Slot hovered = getSlotUnderMouse();
            if (hovered != null && hovered.getHasStack()) {
                ItemStack stack = hovered.getStack();
                List<String> tooltip = stack.getTooltip(mc.player, mc.gameSettings.advancedItemTooltips
                        ? ITooltipFlag.TooltipFlags.ADVANCED
                        : ITooltipFlag.TooltipFlags.NORMAL);
                appendFuelTooltip(stack, tooltip);
                drawHoveringText(tooltip, mouseX, mouseY);
                return;
            }
        }
        super.renderHoveredToolTip(mouseX, mouseY);
    }

    private static void appendFuelTooltip(ItemStack stack, List<String> tooltip) {
        if (!FuelCanisterHandler.isValidFuel(stack)) {
            return;
        }

        int fuelPerPiece = FuelBurnHelper.getBurnTime(stack);
        long stackFuel = (long) fuelPerPiece * stack.getCount();
        if (GuiScreen.isShiftKeyDown()) {
            tooltip.add(TextFormatting.AQUA + I18n.format("fuelcanister.amount.ticks", TooltipHelper.formatNumber(fuelPerPiece)));
            tooltip.add(TextFormatting.AQUA + I18n.format("fuelcanister.amount.ticks.stack", TooltipHelper.formatNumber(stackFuel)));
        } else {
            tooltip.add(TextFormatting.AQUA + I18n.format("fuelcanister.amount.items",
                    TooltipHelper.formatNumber(fuelPerPiece / (double) FuelCanisterItem.MINIMUM_TICKS_CONSUMED)));
            tooltip.add(TextFormatting.AQUA + I18n.format("fuelcanister.amount.items.stack",
                    TooltipHelper.formatNumber(stackFuel / (double) FuelCanisterItem.MINIMUM_TICKS_CONSUMED)));
        }
    }
}
